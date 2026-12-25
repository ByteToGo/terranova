# Client colors

Inspect TerranovaClient registration, block models and tint indices. Search for SandBlend and StoneBlend in the local client source set. These classes depend on the revision.

Sand blending uses biome samples and interpolated corner colors with spatial noise. A chunk-center sample can miss a narrow boundary. Stone blending aims for a warm base plus local influence from basalt, blackstone and terracotta. Verify gravel and calcite paths separately.

Multiplying a texture by white preserves its original brightness. Test the untinted texture before promising white sand. Sky consistency is a separate biome setting. Compare the Great Dunes sky with all other desert biomes.
