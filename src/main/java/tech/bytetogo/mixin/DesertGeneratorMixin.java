package tech.bytetogo.mixin;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.bytetogo.worldgen.DesertSurface;

@Mixin(ChunkGenerator.class)
abstract class DesertGeneratorMixin {
    @Inject(method = "createStructures", at = @At("HEAD"), cancellable = true)
    private void terranova$skipStructures(HolderGetter.Provider registries, ChunkGeneratorStructureState state,
            StructureManager manager, ChunkAccess chunk, StructureTemplateManager templates,
            ResourceKey<Level> dimension, CallbackInfoReturnable<CompletableFuture<ChunkAccess>> result) {
        if (Level.OVERWORLD.equals(dimension) && DesertSurface.isDesertWorld((ChunkGenerator) (Object) this)) {
            // Complete the generation stage without creating any structure starts.
            result.setReturnValue(CompletableFuture.completedFuture(chunk));
        }
    }

    @Inject(method = "applyBiomeDecoration", at = @At("TAIL"))
    private void terranova$decorate(WorldGenLevel level, ChunkAccess chunk, StructureManager manager, CallbackInfo ci) {
        if (DesertSurface.isDesertWorld((ChunkGenerator) (Object) this)) {
            DesertSurface.decorate(level, chunk);
        }
    }
}
