# Shared code and data
- Read docs/architecture/worldgen.md before touching terrain. Trace preset → settings → density and material rules → Java decoration.
- Check mixin targets, registration and scope. No client-only linkage on the dedicated server.
- Preserve the normal world preset, Nether and End. Additive tags must not replace unrelated entries.
- Follow registry folder names in this checkout. Look for data generation before editing JSON. Review tests/worldgen.py for invariants, then run it if present.
