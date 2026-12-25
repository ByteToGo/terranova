---
name: performance-review
description: "Review chunk generation, render callbacks, memory and tick costs."
---

1. Identify the hot path and estimate calls per block, chunk or tick. Count allocations, neighbor reads and invalidations.
2. Inspect mutable collections crossing threads, unloaded chunks, full cache copies and missing cleanup. Separate algorithmic estimates from profiled numbers.
3. Compare identical seeds, routes, render distances and warm-up. Report frame-time spikes or tick cost with a reproducible scenario and a bounded fix.
