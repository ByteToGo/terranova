# TerraNova · Wüstenwelt

Fabric-Mod für Minecraft Java 26.4.1 (JDK 25). Wähle bei der Erstellung einer **neuen Welt** den Welttyp **Wüstenwelt** (`terranova:desert_world`). Auf einem neuen Server gilt `level-type=terranova:desert_world`. Der normale Welttyp, Nether und Ende behalten ihre Vanilla-Generatoren.

Die Mod-ID ist `terranova`. Die Quellen leben unter `src/main/java/tech/bytetogo` (common) und `src/client/java/tech/bytetogo/client` (Rendering und Datagen). Die vollständige Architektur ist unter `docs/architecture/overview.md` beschrieben.

## Biome

Die 14 Wüsten-Biome werden über `src/main/resources/data/terranova/worldgen/world_preset/desert_world.json` gesteuert. Die Flächenanteile sind Entwurfsziele; die tatsächliche Verteilung hängt vom Seed ab. Details zur Routing-Logik stehen in `docs/features/biomes.md` und `docs/architecture/worldgen.md`.

| Biom | ID unter terranova | Ziel | Landschaft |
|---|---|---:|---|
| Sandmeer | sand_sea | 35 % | Flache Sandwellen mit vereinzelten Kakteen und toten Büschen. |
| Große Dünen | great_dunes | 18 % | Windgeformte Kämme mit bis zu 200 Blöcken zusätzlicher Höhe und steilen Leeseiten. |
| Tiefe Wüste | deep_desert | 10 % | Unbewachsene, breite Dünen und ockerfarbener Dunst. |
| Rote Wüste | crimson_desert | 7 % | Roter Sand und roter Sandstein über sanften Hügeln. |
| Weiße Wüste | ivory_desert | 4 % | Helle Rücken aus weißem Trockenbeton und glattem Sandstein. |
| Felswüste | rocky_desert | 8 % | Kies, Andesitblöcke und freiliegender Stein. |
| Tafelberge | mesa_highlands | 5 % | Steile Terrassen mit farbigen Sedimentschichten. |
| Schluchten | canyonlands | 4 % | Tiefe Einschnitte in Terrakotta und rotem Sandstein. |
| Schildgebirge | shield_mountains | 3 % | Hohe Felsrücken mit Andesit und massivem Stein. |
| Schwarze Wüste | obsidian_wastes | 2 % | Vulkanische Hügel mit Schwarzstein, Basalt und Obsidian. |
| Salzwüste | salt_flats | 2,5 % | Flache, helle Becken mit einer Kruste aus Kalzit. |
| Fossilienfelder | fossil_fields | 1 % | Freiliegende Rippen und Wirbel aus Knochenblöcken. |
| Versteinerter Wald | petrified_forest | 0,4 % | Verzweigte Basaltstämme auf brauner Terrakotta. |
| Oase | oasis | 0,1 % | Trockene Senke mit Farnen und Gras, ohne Wasserquelle. |

## Weltgenerierung

- **Preset:** `world_preset/desert_world.json` wählt `minecraft:noise` mit `minecraft:multi_noise`-Biomquelle und den Settings `terranova:desert`.
- **Settings:** `noise_settings/desert.json` legt `material_rule` auf `terranova:overworld` sowie `noise_router` auf `height`, `final_density`, `continents` (geology) und `vegetation` (exposure) fest. `sea_level` ist `-64` (gleich `min_y`), daher trockene Generation ohne Aquifere.
- **Material-Regeln:** `material_rule/overworld.json` leitet an die 14 Biome-Regeln unter `material_rule/desert/*.json` weiter, mit `bedrock_floor` am Anfang und `sandstone` als Fallback.
- **Struktur-Veto:** `DesertGeneratorMixin` bricht `ChunkGenerator.createStructures` im Overworld ab, wenn die Welt nur `terranova`-Biome enthält. Dadurch fehlen Dörfer, Festungen und Endportale.
- **Dekoration:** `DesertSurface.decorate()` platziert nach der Biombildung lokale Objekte (Kakteen, tote Büsche, Farn, Andesit, Obsidian, Basalt-Säulen, Knochen-Rippen).

Der vollständige Ablauf ist in `docs/architecture/worldgen.md` festgelegt.

## Client-Rendering

- `TerranovaClient` registriert Blockfarben für Sand, Kies, Stein, Andesit, Tuff, Granit, Diorit und Sandstein-Varianten sowie einen `ColorResolver` mit Biom-tinting.
- `SandBlend` berechnet chunkbasierte, räumlich interpolierte Biom-Farben mit leiser lokaler Variation.
- `StoneBlend` mischt Stein-Varianten mit Nachbarschaftseinflüssen von Basalt, Schwarzstein, Obsidian und Terrakotta.
- `ModelLoadingPlugin` wickelt die betroffenen Blockmodelle in `TintedModel` (tintIndex 0).

Details stehen in `docs/architecture/rendering.md` sowie den Entscheidungen `docs/decisions/ADR-002-biome-tinting.md`.

## Survival-Regeln (Status)

- Die Wüstenoberwelt unterbindet die reguläre Strukturgenerierung auch bei eingeschalteter Option „Strukturen generieren“. Damit fehlen auch Festungen und Endportale; der normale Weg ins Ende ist gesperrt.
- Keine Gewässer, Aquifere, Carver, Höhlen oder Vanilla-Erzadern. Die Sandregionen haben unter der Deckschicht Sandstein bis zum Grundgestein. In Felsregionen ist Stein gezielt verfügbar.
- Salz, weißer Sand und versteinertes Holz sind mit Vanilla-Blöcken dargestellt. **Eigene Rohstoffe, Hitze- und Durstmechaniken sind noch nicht enthalten.** Sie sind unter `docs/features/survival.md` als Designziele festgehalten.

Für bestehende Spielstände bleibt die alte Biom-ID `great_desert` registriert. Vor einem Update sichern. Die neuen Regeln ändern die Generierung neuer Chunks und können sichtbare Übergänge erzeugen.

## Geplant (nicht implementiert)

- **Dusthaven:** Modulares Dorf für flaches Sandmeer-Gelände. Geplant unter `docs/architecture/structures.md` und `docs/roadmap.md` Punkt 3. Noch keine Template-Pools oder `has_structure`-Tags vorhanden.
- **Fortschritt:** Erneuerbare Wasserroute, erste Werkzeuge, Unterstand und ein Ersatz für den End-Routen ohne Vanilla-Strukturen. Siehe `docs/features/survival.md` und `docs/roadmap.md` Punkt 4.

## Entwicklung und Test

1. Im Projektordner mit Java 25 `./gradlew build` und `./gradlew runClient` ausführen.
2. Neue Wüstenwelt anlegen. Mit `/locate biome terranova:great_dunes` ein Dünenfeld suchen. In der F3-Ansicht das Biom und im Zuschauermodus den Untergrund prüfen.
3. Mit `/locate structure minecraft:village_desert` und `/locate structure minecraft:stronghold` die Sperre prüfen. In einer zweiten Welt vom Typ Standard muss die normale Generierung erhalten bleiben.
4. `python3 tests/worldgen.py -v` prüft die Ressourcen ohne Minecraft. Die Tests ersetzen keinen Clientstart.
5. `python3 .opencode/scripts/repo_map.py --check` führt eine read-only JSON- und Referenzprüfung durch (siehe `docs/opencode.md`).

Die Noise-Felder `geology` und `exposure` bestimmen sowohl die Auswahl der 14 Biome als auch die Übergänge der Höhenfunktionen. Der Startbereich bevorzugt das Sandmeer. Fremdmods, die Blöcke außerhalb der regulären Strukturphase setzen, benötigen eigene Kompatibilitätstests.
