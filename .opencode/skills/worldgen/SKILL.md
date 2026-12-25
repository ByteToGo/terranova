---
name: worldgen
description: "Trace or change desert density functions, dunes, plateaus, water and material rules."
---

1. Read docs/architecture/worldgen.md and trace the active Overworld preset. Check the saved generator when debugging an old world.
2. Separate biome selection, height, surface material and post-generation decoration. Change only the layer responsible for the symptom.
3. For tall dunes widen the horizontal profile before increasing amplitude. Compare rise per horizontal block along identical seed transects. Check plateau clipping and build-height headroom.
4. Check dry terrain, bedrock and biome boundaries. Run verification and compare fresh worlds with the same seed.
