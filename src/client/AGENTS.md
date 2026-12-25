# Rendering
Read docs/architecture/rendering.md. Find the existing provider, model tint indices and fallback before adding a callback. Keep render reads snapshot-based. Do not load chunks from a color callback. Check cache invalidation on neighbor changes, unload and world switches. Compile compileClientJava and test the vanilla fallback.
