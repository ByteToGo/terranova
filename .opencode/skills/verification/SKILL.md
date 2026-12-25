---
name: verification
description: "Run TerraNova offline resource checks, Gradle compilation and runtime test planning."
---

1. From the root inspect mise.toml, gradle.properties and the wrapper. Use mise exec -- java -version when necessary.
2. Run python3 .opencode/scripts/repo_map.py --check and python3 tests/worldgen.py -v if the suite exists.
3. For Java edits run ./gradlew compileJava compileClientJava. For integration run ./gradlew build. Check git diff --check and inspect new untracked files.
4. Report each result and distinguish dependency failures. Runtime tests require a fresh desert world, vanilla control and dedicated server for common logic. Do not start a graphical client or deploy unless requested.
