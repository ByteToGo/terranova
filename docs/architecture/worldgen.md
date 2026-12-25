# Desert generation

Resolve paths under src/main/resources/data/terranova/worldgen.

1. world_preset/desert_world.json selects the Overworld generator. Follow its settings ID to noise_settings/desert.json.
2. Inspect biome_source.biomes and noise_router together. The baseline uses continents for geology and vegetation for exposure. Check continentalness and humidity ranges.
3. Follow density_function/desert/height.json into contributing fields. Compare final_density and surface_level so terrain and preliminary surface agree.
4. Trace material_rule/overworld.json into biome branches under material_rule/desert. Check order, bedrock and fallback.
5. Inspect DesertGeneratorMixin and DesertSurface for decoration after generation and structure cancellation. A namespace-based guard may match other custom presets. Test scope explicitly.

When debugging dirt with correct biome colors, verify the saved generator settings ID before changing surface rules. Test new presets in a new world.
