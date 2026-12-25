---
name: survival-mechanics
description: "Design or implement heat, thirst, scarcity and desert progression."
---

1. Read docs/features/survival.md. Establish units, update frequency, starting resources and a viable first-day path.
2. Use server-authoritative state. Bound tick work and synchronize deltas. Specify persistence, respawn, dimension changes and creative exemptions.
3. Test minimum and maximum values, death, reconnect, multiplayer and escaping the desert. Check that starting conditions remain survivable.
