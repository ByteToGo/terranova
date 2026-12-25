---
name: rendering
description: "Change sand, gravel or rock tinting, biome color transitions and sky consistency."
---

1. Read docs/architecture/rendering.md. Follow model tint indices to provider registration and fallback. Distinguish texture brightness from multiplier color.
2. For spatial errors compare actual neighboring materials, biome sampling height and sample resolution before changing palettes. Check negative coordinates.
3. Use bounded cached inputs and immutable render snapshots. Invalidate changed neighbors and clear on world change.
4. Compare fixed coordinates at noon, chunk borders, world switch and vanilla control. Include resource reload and check rebuild cost.
