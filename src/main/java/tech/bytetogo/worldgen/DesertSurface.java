package tech.bytetogo.worldgen;

import java.util.SplittableRandom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import tech.bytetogo.Terranova;

public final class DesertSurface {
    private DesertSurface() {}

    public static boolean isDesertWorld(ChunkGenerator generator) {
        // A single-biome selection must not change vanilla generation.
        var biomes = generator.getBiomeSource().possibleBiomes();
        return biomes.size() > 1 && biomes.stream().allMatch(biome -> biome.unwrapKey()
                .map(key -> Terranova.MOD_ID.equals(key.identifier().getNamespace())).orElse(false));
    }

    public static void decorate(WorldGenLevel level, ChunkAccess chunk) {
        var pos = chunk.getPos();
        var random = new SplittableRandom(level.getSeed() ^ pos.pack() ^ 0xD35E47B10CEL);
        // Keep every placement inside this chunk, independent of neighbor generation order.
        for (int attempt = 0; attempt < 6; attempt++) {
            int x = pos.getMinBlockX() + random.nextInt(2, 14);
            int z = pos.getMinBlockZ() + random.nextInt(2, 14);
            var p = surface(level, x, z);
            var biome = level.getBiome(x, p.getY() - 1, z).unwrapKey().orElseThrow().identifier();
            switch (biome.getPath()) {
                case "sand_sea", "great_dunes", "crimson_desert" -> {
                    int rarity = biome.getPath().equals("great_dunes") ? 60 : 16;
                    if (random.nextInt(rarity) == 0) {
                        if (random.nextBoolean()) {
                            int height = random.nextInt(1, 4);
                            for (int i = 0; i < height; i++) place(level, p.above(i), Blocks.CACTUS);
                        } else {
                            place(level, p, Blocks.DEAD_BUSH);
                        }
                    }
                }
                case "oasis" -> place(level, p, random.nextInt(3) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS);
                case "rocky_desert" -> {
                    if (random.nextInt(4) == 0) place(level, p, Blocks.ANDESITE);
                }
                case "obsidian_wastes" -> {
                    if (random.nextInt(5) == 0) place(level, p, Blocks.OBSIDIAN);
                }
                case "petrified_forest" -> {
                    if (random.nextBoolean()) {
                        int height = random.nextInt(3, 8);
                        for (int i = 0; i < height; i++) place(level, p.above(i), Blocks.BASALT);
                        var branch = p.above(height - 2).offset(random.nextBoolean() ? 1 : -1, 0, 0);
                        place(level, branch, Blocks.BASALT);
                        place(level, branch.above(), Blocks.POLISHED_BASALT);
                    }
                }
                case "fossil_fields" -> {
                    if (attempt == 0 && random.nextInt(3) == 0) {
                        ribs(level, pos.getMinBlockX() + 8, pos.getMinBlockZ() + 8);
                    }
                }
                default -> { return; }
            }
        }
    }

    private static void ribs(WorldGenLevel level, int x, int z) {
        for (int dz = -5; dz <= 5; dz++) {
            place(level, surface(level, x, z + dz), Blocks.BONE_BLOCK);
            if (dz % 2 != 0) continue;
            int height = 4 - Math.abs(dz) / 2;
            for (int side : new int[]{-1, 1}) {
                var foot = surface(level, x + side * 3, z + dz);
                for (int i = 0; i < height; i++) place(level, foot.above(i), Blocks.BONE_BLOCK);
                place(level, foot.offset(-side, height - 1, 0), Blocks.BONE_BLOCK);
            }
        }
    }

    private static BlockPos surface(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
    }

    private static void place(WorldGenLevel level, BlockPos pos, Block block) {
        var state = block.defaultBlockState();
        if (level.getBlockState(pos).isAir() && state.canSurvive(level, pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
