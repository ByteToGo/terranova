# OpenCode for TerraNova

Open the repository root in WSL. The kit assumes a recent OpenCode with project Markdown agents and plural permissions syntax. Check opencode --version. Keep your existing provider and model configuration. No MCP service, global install or plugin is needed by this kit.

## First use

1. Inspect git status. If extraction skipped existing files, compare and merge manually. If opencode.json already exists, merge the instructions array into the active config and avoid two competing project configs.
2. Run python3 .opencode/scripts/repo_map.py --check for a read-only inventory. It checks JSON syntax and direct biome references, not Minecraft codecs.
3. Start opencode from the root. Run /analyze Weltgenerierung for a read-only walkthrough. Run /sync-docs to update the working documentation against this checkout. Inspect the diff and new files before committing.
4. Keep AGENTS.md short. Update the feature map when ownership changes. Add skills for repeatable workflows only.

## Examples

| Input | Purpose |
| --- | --- |
| /analyze Wo wird die Erzeugung von Dörfern verhindert? | Trace the active hook |
| /feature Ergänze einen Regressionstest für die Biomzuordnung | Implement a scoped request |
| /review Prüfe den Diff auf Render-Thread-Probleme | Inspect changes |
| /verify | Run local checks |
| /sync-docs | Reconcile project documentation |

Use architect for planning and reviewer for a supplied diff. Both profiles deny shell and edits using the current agent format. Use worldgen-engineer or rendering-engineer for scoped implementation. Check the installed version's permissions before relying on restrictions. Commands are prompts and do not provide isolation. Review shell actions and remote model data handling.

## Maintenance

Keep src/main and src/client instructions outside packaged resources. Keep personal paths in local mise settings. The kit does not change Gradle, launch Minecraft or configure automatic deployment.

[Agents](https://opencode.ai/docs/agents/) · [Commands](https://opencode.ai/docs/commands/) · [Skills](https://opencode.ai/docs/skills/) · [Config](https://opencode.ai/docs/config/)
