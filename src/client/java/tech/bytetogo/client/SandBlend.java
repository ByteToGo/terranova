package tech.bytetogo.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.ToIntFunction;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import tech.bytetogo.Terranova;

final class SandBlend {

    private static final int RADIUS = 6;
    private static final int UPDATE_INTERVAL = 8;
    private static final double VARIATION = 0.03;

    private static final Map<Cell, Sample> samples = new HashMap<>();
    private static final Set<Cell> dirty = new HashSet<>();

    private static volatile Map<Cell, Tile> tiles = Map.of();

    private static int ticks;

    private record Cell(int x, int z) {
    }

    private record Sample(int color, double weight) {
    }

    private record Tile(int a, int b, int c, int d) {
    }

    private SandBlend() {
    }

    // --------------------------------------------------
    // Lifecycle
    // --------------------------------------------------

    static void init(ToIntFunction<String> tint) {

        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register(
                (client, level) -> {
                    samples.clear();
                    dirty.clear();
                    tiles = Map.of();
                    ticks = 0;
                });

        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            var pos = chunk.getPos();

            // TerraNova verwendet höhenunabhängige Biome.
            var id = chunk.getSection(0)
                    .getBiomes()
                    .get(2, 2, 2)
                    .unwrapKey()
                    .orElseThrow()
                    .identifier();

            if (Terranova.MOD_ID.equals(id.getNamespace())) {
                update(
                        pos.getMinBlockX() >> 4,
                        pos.getMinBlockZ() >> 4,
                        createSample(id.getPath(), tint));
            }
        });

        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {
            var pos = chunk.getPos();

            update(
                    pos.getMinBlockX() >> 4,
                    pos.getMinBlockZ() >> 4,
                    null);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++ticks % UPDATE_INTERVAL != 0
                    || dirty.isEmpty()
                    || client.level == null) {
                return;
            }

            var next = new HashMap<>(tiles);
            Map<Cell, Integer> corners = new HashMap<>();
            var redraw = new ArrayList<Cell>();

            for (Cell cell : dirty) {
                if (!samples.containsKey(cell)) {
                    next.remove(cell);
                    continue;
                }

                int x = cell.x();
                int z = cell.z();

                // Benachbarte Chunks teilen sich dieselben Eckfarben.
                Tile tile = new Tile(
                        corners.computeIfAbsent(
                                cell,
                                SandBlend::average),
                        corners.computeIfAbsent(
                                new Cell(x + 1, z),
                                SandBlend::average),
                        corners.computeIfAbsent(
                                new Cell(x, z + 1),
                                SandBlend::average),
                        corners.computeIfAbsent(
                                new Cell(x + 1, z + 1),
                                SandBlend::average));

                if (!tile.equals(next.put(cell, tile))) {
                    redraw.add(cell);
                }
            }

            dirty.clear();

            // Vollständigen Snapshot für Render-Threads veröffentlichen.
            tiles = next;

            for (Cell cell : redraw) {
                client.level.setSectionRangeDirty(
                        cell.x(), -4, cell.z(),
                        cell.x(), 19, cell.z());
            }
        });
    }

    // --------------------------------------------------
    // Biome weighting
    // --------------------------------------------------

    private static Sample createSample(
            String biome,
            ToIntFunction<String> tint) {
        return switch (biome) {
            case "mesa_highlands", "canyonlands" ->
                new Sample(tint.applyAsInt("crimson_desert"), 4.0);

            case "crimson_desert" ->
                new Sample(tint.applyAsInt(biome), 2.0);

            case "rocky_desert" ->
                new Sample(tint.applyAsInt(biome), 0.7);

            case "shield_mountains" ->
                new Sample(tint.applyAsInt(biome), 0.5);

            default ->
                new Sample(tint.applyAsInt(biome), 1.0);
        };
    }

    // --------------------------------------------------
    // Cache invalidation
    // --------------------------------------------------

    private static void update(int x, int z, Sample value) {
        Cell cell = new Cell(x, z);

        Sample old = value == null
                ? samples.remove(cell)
                : samples.put(cell, value);

        if (Objects.equals(old, value)) {
            return;
        }

        for (int i = x - RADIUS; i <= x + RADIUS; i++) {
            for (int j = z - RADIUS; j <= z + RADIUS; j++) {
                dirty.add(new Cell(i, j));
            }
        }
    }

    // --------------------------------------------------
    // Weighted biome blending
    // --------------------------------------------------

    private static int average(Cell cell) {
        double red = 0;
        double green = 0;
        double blue = 0;
        double sum = 0;

        for (int i = -RADIUS; i < RADIUS; i++) {
            for (int j = -RADIUS; j < RADIUS; j++) {

                double dx = i + 0.5;
                double dz = j + 0.5;

                double t = 1.0 - (dx * dx + dz * dz)
                        / (RADIUS * RADIUS);

                if (t <= 0) {
                    continue;
                }

                Sample sample = samples.get(
                        new Cell(cell.x() + i, cell.z() + j));

                if (sample == null) {
                    continue;
                }

                // Räumliche Distanz und Biomcharakteristik kombinieren.
                double weight = smooth(t) * sample.weight();

                int rgb = sample.color();

                red += weight * ((rgb >> 16) & 255);
                green += weight * ((rgb >> 8) & 255);
                blue += weight * (rgb & 255);

                sum += weight;
            }
        }

        if (sum == 0) {
            return 0xFFFFFF;
        }

        return channel(red / sum) << 16
                | channel(green / sum) << 8
                | channel(blue / sum);
    }

    // --------------------------------------------------
    // Mathematical utilities
    // --------------------------------------------------

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static int channel(double value) {
        return Math.max(
                0,
                Math.min(255, (int) (value + 0.5)));
    }

    // --------------------------------------------------
    // Local color variation
    // --------------------------------------------------

    private static double noise(int x, int z) {
        int n = x * 0x1f123bb5 ^ z * 0x5f356495;

        n = (n ^ (n >>> 16)) * 0x7feb352d;
        n = (n ^ (n >>> 15)) * 0x846ca68b;

        return (n ^ (n >>> 16)) / 2147483648.0;
    }

    // --------------------------------------------------
    // Rendering
    // --------------------------------------------------

    static int color(int x, int z) {
        int i = x >> 4;
        int j = z >> 4;

        Tile tile = tiles.get(new Cell(i, j));

        if (tile == null) {
            return 0;
        }

        double u = ((x & 15) + 0.5) / 16;
        double v = ((z & 15) + 0.5) / 16;

        double smoothU = smooth(u);
        double smoothV = smooth(v);

        // Kontinuierliche Farbvariation über Chunk-Grenzen hinweg.
        double n = mix(
                mix(
                        noise(i, j),
                        noise(i + 1, j),
                        smoothU),
                mix(
                        noise(i, j + 1),
                        noise(i + 1, j + 1),
                        smoothU),
                smoothV);

        double brightness = 1.0 + VARIATION * n;

        int rgb = 0xFF000000;

        // Bilineare Interpolation der vier Eckfarben.
        for (int shift = 0; shift <= 16; shift += 8) {
            double a = mix(
                    (tile.a() >> shift) & 255,
                    (tile.b() >> shift) & 255,
                    u);

            double b = mix(
                    (tile.c() >> shift) & 255,
                    (tile.d() >> shift) & 255,
                    u);

            rgb |= channel(
                    mix(a, b, v) * brightness) << shift;
        }

        return rgb;
    }

    static boolean isActive(int x, int z) {
        return tiles.containsKey(
                new Cell(x >> 4, z >> 4));
    }
}