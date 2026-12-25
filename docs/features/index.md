# TerraNova feature map

Working baseline. Verify against the current checkout before editing. Paths below are relative to the repository root.

| Area | Start with | Guide |
| --- | --- | --- |
| Preset and biome selection | src/main/resources/data/terranova/worldgen/world_preset/desert_world.json | [Biomes](biomes.md) |
| Elevation and ground | noise_settings/desert.json under the same worldgen directory | [Terrain](terrain.md) |
| Decoration and structure veto | DesertGeneratorMixin and DesertSurface | [Worldgen](../architecture/worldgen.md) |
| Block colors | TerranovaClient, SandBlend and StoneBlend where present | [Rendering](../architecture/rendering.md) |
| Dusthaven design | structure guard, then template pools | [Structures](../architecture/structures.md) |
| Progression goals | server-side mechanics to verify | [Survival](survival.md) |

Use [overview](../architecture/overview.md) for entry points and [workflow](../opencode.md) for checks.
