---
name: create-biome
description: "Add or rebalance a biome exclusive to the TerraNova desert preset."
---

1. Use worldgen. Pick a stable snake_case ID and inspect the nearest existing biome, its selection parameters and material rule.
2. Add the definition, route it in desert_world and register its surface rule. Inspect geology and exposure ranges for gaps and overlaps. Avoid global biome injection.
3. Check decoration dispatch, sky settings, tint lookup, both language files, biome tags and any hard-coded test count. Preserve unrelated biome behavior.
4. Test reachability, transitions and vanilla isolation. Document target share separately from measured distribution.
