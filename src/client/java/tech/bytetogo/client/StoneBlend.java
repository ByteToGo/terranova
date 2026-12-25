// src/client/java/tech/bytetogo/client/StoneBlend.java
package tech.bytetogo.client;

import java.util.Map;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

final class StoneBlend {

    // --------------------------------------------------
    // Configuration
    // --------------------------------------------------

    private static final double MAX_STRENGTH = 0.60;
    private static final double FULL_CONTACT_WEIGHT = 16.0;

    private static final int[] WEIGHTS = {0, 4, 2, 1};

    private static final Map<Block, Double> BIOME_STRENGTH = Map.of(
            Blocks.STONE, 0.30,
            Blocks.ANDESITE, 0.35,
            Blocks.TUFF, 0.25,
            Blocks.GRANITE, 0.20,
            Blocks.DIORITE, 0.20
    );

    // --------------------------------------------------
    // Geological color sources
    // --------------------------------------------------

    private static final Map<Block, Integer> COLORS = Map.ofEntries(

            // Volcanic materials
            Map.entry(Blocks.BASALT, 0x68636C),
            Map.entry(Blocks.SMOOTH_BASALT, 0x69646E),
            Map.entry(Blocks.POLISHED_BASALT, 0x77717B),
            Map.entry(Blocks.BLACKSTONE, 0x514B59),
            Map.entry(Blocks.OBSIDIAN, 0x42364F),
            Map.entry(Blocks.DEEPSLATE, 0x777780),

            // Mineral materials
            Map.entry(Blocks.CALCITE, 0xFFF9E8),

            // Terracotta
            Map.entry(Blocks.TERRACOTTA, 0xCF9075),
            Map.entry(Blocks.DYED_TERRACOTTA.white(), 0xFFEAE0),
            Map.entry(Blocks.DYED_TERRACOTTA.orange(), 0xE58A55),
            Map.entry(Blocks.DYED_TERRACOTTA.magenta(), 0xC27891),
            Map.entry(Blocks.DYED_TERRACOTTA.lightBlue(), 0x9393C2),
            Map.entry(Blocks.DYED_TERRACOTTA.yellow(), 0xE9BC55),
            Map.entry(Blocks.DYED_TERRACOTTA.lime(), 0x98B655),
            Map.entry(Blocks.DYED_TERRACOTTA.pink(), 0xD78383),
            Map.entry(Blocks.DYED_TERRACOTTA.gray(), 0x736363),
            Map.entry(Blocks.DYED_TERRACOTTA.lightGray(), 0xBC9D91),
            Map.entry(Blocks.DYED_TERRACOTTA.cyan(), 0x708881),
            Map.entry(Blocks.DYED_TERRACOTTA.purple(), 0xA56B91),
            Map.entry(Blocks.DYED_TERRACOTTA.blue(), 0x68658F),
            Map.entry(Blocks.DYED_TERRACOTTA.brown(), 0x956348),
            Map.entry(Blocks.DYED_TERRACOTTA.green(), 0x777E48),
            Map.entry(Blocks.DYED_TERRACOTTA.red(), 0xBD684E),
            Map.entry(Blocks.DYED_TERRACOTTA.black(), 0x55403D)
    );

    private StoneBlend() {
    }

    static boolean supports(Block block) {
        return BIOME_STRENGTH.containsKey(block);
    }

    // --------------------------------------------------
    // Rendering
    // --------------------------------------------------

    static int color(
            Block block,
            BlockAndTintGetter level,
            BlockPos pos
    ) {
        int biomeColor = SandBlend.color(
                pos.getX(),
                pos.getZ()
        );

        if (biomeColor == 0) {
            return 0xFFFFFFFF;
        }

        double biomeStrength = BIOME_STRENGTH.getOrDefault(
                block,
                0.0
        );

        int baseColor = mixColor(
                0xFFFFFFFF,
                biomeColor,
                biomeStrength
        );

        return blendNeighbors(level, pos, baseColor);
    }

    // --------------------------------------------------
    // Local material blending
    // --------------------------------------------------

    private static int blendNeighbors(
            BlockAndTintGetter level,
            BlockPos pos,
            int baseColor
    ) {
        var cursor = new BlockPos.MutableBlockPos();

        int red = 0;
        int green = 0;
        int blue = 0;
        int totalWeight = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {

                    int distanceSquared =
                            dx * dx + dy * dy + dz * dz;

                    if (distanceSquared == 0) {
                        continue;
                    }

                    cursor.setWithOffset(pos, dx, dy, dz);

                    Block neighbor = level
                            .getBlockState(cursor)
                            .getBlock();

                    Integer color = COLORS.get(neighbor);

                    if (color == null) {
                        continue;
                    }

                    int weight = WEIGHTS[distanceSquared];

                    red += ((color >> 16) & 255) * weight;
                    green += ((color >> 8) & 255) * weight;
                    blue += (color & 255) * weight;

                    totalWeight += weight;
                }
            }
        }

        // Ohne geologische Nachbarn bleibt der Biom-Tint erhalten.
        if (totalWeight == 0) {
            return baseColor;
        }

        double strength = MAX_STRENGTH * Math.min(
                1.0,
                totalWeight / FULL_CONTACT_WEIGHT
        );

        int neighborColor = 0xFF000000
                | Math.round((float) red / totalWeight) << 16
                | Math.round((float) green / totalWeight) << 8
                | Math.round((float) blue / totalWeight);

        return mixColor(baseColor, neighborColor, strength);
    }

    // --------------------------------------------------
    // Color interpolation
    // --------------------------------------------------

    private static int mixColor(
            int from,
            int to,
            double strength
    ) {
        int rgb = 0xFF000000;

        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (from >> shift) & 255;
            int b = (to >> shift) & 255;

            int value = (int) Math.round(
                    a + (b - a) * strength
            );

            rgb |= value << shift;
        }

        return rgb;
    }
}