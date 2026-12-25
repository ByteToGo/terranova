---
name: release
description: "Prepare a TerraNova build for manual Modrinth testing on Windows from WSL."
---

1. Read mise.toml and build.gradle. Run verification and inspect build/libs for the distributable jar. Verify fabric.mod.json, mixins, assets and data paths inside it.
2. Check Minecraft, Java, Fabric Loader and API compatibility. Document migration risks and whether new chunks or a new world are required.
3. Stop at the artifact unless deployment was explicitly requested. For authorized deploy use the existing mise run deploy task after checking its target and replacement behavior. Never publish or commit automatically.
