# Dusthaven design

Planned modular village for flat Sand Sea terrain. Check the existing createStructures cancellation before implementation. Preserve the exclusion of vanilla villages and strongholds in desert worlds.

Build two small houses in a Windows superflat workspace. Proposed IDs are terranova:village/dusthaven/houses/small_house_01 and small_house_02. Verify the saved NBT bounding box and entrance relative to the road. Use structure void for cells that must preserve terrain and air for intentional clearing.

Place templates under data/terranova/structure/village/dusthaven/houses. Check worldgen/template_pool, processor_list, structure and structure_set plus tags/worldgen/biome/has_structure. Validate names against the installed version. A biome filter alone does not guarantee a flat site. Test rotated roads, buried floors and unsupported corners.
