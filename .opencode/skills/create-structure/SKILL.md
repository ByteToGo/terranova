---
name: create-structure
description: "Integrate a Dusthaven Jigsaw village or an exported structure template."
---

1. Read docs/architecture/structures.md. Locate the structure suppression hook. Design a narrow exception before adding a structure set.
2. Inspect NBT bounds, connector name, target, pool, orientation and final state. Check floor and support offsets under rotation.
3. Trace structure set → structure → start pool → child pools → template IDs. Validate biome tags, placement spacing, separation and salt against local examples.
4. Test forced placement separately from natural generation. Inspect foundations, road joins, nearby steep slopes and forbidden biomes on fresh seeds.
