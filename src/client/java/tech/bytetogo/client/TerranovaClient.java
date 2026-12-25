package tech.bytetogo.client;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorResolverRegistry;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import tech.bytetogo.Terranova;

public class TerranovaClient implements ClientModInitializer {

	private static final float GRAVEL_TINT_STRENGTH = 0.60F;

	private static final Set<Block> BLOCKS = Set.of(
			// Sand
			Blocks.SAND,
			Blocks.GRAVEL,

			// Stone
			Blocks.STONE,
			Blocks.ANDESITE,
			Blocks.TUFF,
			Blocks.GRANITE,
			Blocks.DIORITE,

			// Sandstone
			Blocks.SANDSTONE,
			Blocks.SMOOTH_SANDSTONE,
			Blocks.CUT_SANDSTONE,
			Blocks.CHISELED_SANDSTONE,
			Blocks.SANDSTONE_STAIRS,
			Blocks.SMOOTH_SANDSTONE_STAIRS,
			Blocks.SANDSTONE_SLAB,
			Blocks.SMOOTH_SANDSTONE_SLAB,
			Blocks.CUT_SANDSTONE_SLAB,
			Blocks.SANDSTONE_WALL);

	private static volatile Map<Biome, Integer> colors = Map.of();

	private static final ColorResolver RESOLVER = (biome, x, z) -> colors.getOrDefault(biome, 0xFFFFFF);

	private static int tint(String biome) {
		return switch (biome) {
			case "sand_sea" -> 0xFFF2D6;
			case "great_dunes" -> 0xFFE2B0;
			case "deep_desert" -> 0xFFCA83;
			case "crimson_desert" -> 0xE18440;
			case "ivory_desert" -> 0xFFFFFF;
			case "rocky_desert" -> 0xEDBC89;
			case "mesa_highlands" -> 0xDF854D;
			case "canyonlands" -> 0xE99B62;
			case "shield_mountains" -> 0xE2C7A5;
			case "obsidian_wastes" -> 0x807975;
			case "salt_flats" -> 0xFFFFFF;
			case "fossil_fields" -> 0xF5D8AC;
			case "petrified_forest" -> 0xCF9C71;
			case "oasis" -> 0xE5E5C8;
			default -> 0xFFFFFF;
		};
	}

	@Override
	public void onInitializeClient() {

		SandBlend.init(TerranovaClient::tint);

		// Registry-Zugriffe aus dem Rendering-Hotpath heraushalten.
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register(
				(client, level) -> {
					var next = new IdentityHashMap<Biome, Integer>();

					var registry = level.registryAccess()
							.lookupOrThrow(Registries.BIOME);

					registry.entrySet().forEach(entry -> {
						var id = entry.getKey().identifier();

						if (Terranova.MOD_ID.equals(id.getNamespace())) {
							next.put(
									entry.getValue(),
									tint(id.getPath()));
						}
					});

					colors = next;
				});

		ColorResolverRegistry.register(RESOLVER);

		BlockColorRegistry.register(
				List.of(new BlockTintSource() {

					@Override
					public int color(BlockState state) {
						return 0xFFFFFFFF;
					}

					@Override
					public int colorInWorld(
							BlockState state,
							BlockAndTintGetter level,
							BlockPos pos) {
						Block block = state.getBlock();

						if (StoneBlend.supports(block)) {
							return StoneBlend.color(block, level, pos);
						}

						int color = SandBlend.color(
								pos.getX(),
								pos.getZ());

						if (color == 0) {
							color = 0xFF000000 | level.getBlockTint(pos, RESOLVER);
						}

						if (block == Blocks.GRAVEL) {
							return applyTintStrength(
									color,
									GRAVEL_TINT_STRENGTH);
						}

						return color;
					}
				}),
				BLOCKS.toArray(Block[]::new));

		ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register(
				(model, modelContext) -> BLOCKS.contains(
						modelContext.state().getBlock())
								? new TintedModel(model)
								: model));
	}

	private static final class TintedModel
			extends WrapperBlockStateModel {

		TintedModel(BlockStateModel model) {
			super(model);
		}

		@Override
		public void emitQuads(
				QuadEmitter emitter,
				BlockAndTintGetter level,
				BlockPos pos,
				BlockState state,
				RandomSource random,
				Predicate<Direction> cullTest) {
			emitter.pushTransform(quad -> {
				quad.tintIndex(0);
				return true;
			});

			try {
				super.emitQuads(
						emitter,
						level,
						pos,
						state,
						random,
						cullTest);
			} finally {
				emitter.popTransform();
			}
		}

		@Override
		public Object createGeometryKey(
				BlockAndTintGetter level,
				BlockPos pos,
				BlockState state,
				RandomSource random) {
			return null;
		}
	}

	private static int applyTintStrength(int color, float strength) {
		int red = (color >> 16) & 0xFF;
		int green = (color >> 8) & 0xFF;
		int blue = color & 0xFF;

		red = Math.round(255 + (red - 255) * strength);
		green = Math.round(255 + (green - 255) * strength);
		blue = Math.round(255 + (blue - 255) * strength);

		return 0xFF000000
				| (red << 16)
				| (green << 8)
				| blue;
	}

}