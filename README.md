# TerraNova · Wüstenwelt

Fabric-Mod für Minecraft Java 26.4.1 (JDK 25). Wähle bei der Erstellung einer **neuen Welt** den Welttyp **Wüstenwelt** (Desert World). Auf einem neuen Server gilt `level-type=terranova:desert_world`. Der normale Welttyp, Nether und Ende behalten ihre Vanilla-Generatoren.

## Biome

Die Flächenanteile sind Entwurfsziele. Die tatsächliche Verteilung hängt vom Seed und der Größe des untersuchten Gebietes ab.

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

## Survival-Regeln

- Die Wüstenoberwelt unterbindet die reguläre Strukturgenerierung auch bei eingeschalteter Option „Strukturen generieren“. Damit fehlen auch Festungen und Endportale. Der normale Weg ins Ende ist gesperrt.
- Keine Gewässer, Aquifere, Carver, Höhlen oder Vanilla-Erzadern. Die Sandregionen haben unter der Deckschicht Sandstein bis zum Grundgestein. In Felsregionen ist Stein gezielt verfügbar.
- Salz, weißer Sand und versteinertes Holz sind mit Vanilla-Blöcken dargestellt. Eigene Rohstoffe, Hitze- und Durstmechaniken sind nicht enthalten.
- Für bestehende Spielstände bleibt die alte Biom-ID great_desert registriert. Vor einem Update sichern. Die neuen Regeln ändern die Generierung neuer Chunks und können sichtbare Übergänge erzeugen.

## Entwicklung und Test

1. Im Projektordner mit Java 25 `./gradlew build` und `./gradlew runClient` ausführen.
2. Neue Wüstenwelt mit aktivierten Strukturen und Cheats anlegen. Mit `/locate biome terranova:great_dunes` ein Dünenfeld suchen. In der F3-Ansicht das Biom und im Zuschauermodus den Untergrund prüfen.
3. Mit `/locate structure minecraft:village_desert` und `/locate structure minecraft:stronghold` die Sperre prüfen. In einer zweiten Welt vom Typ Standard muss die normale Generierung erhalten bleiben.
4. `python3 tests/worldgen.py -v` prüft die Ressourcen ohne Minecraft. Die Tests ersetzen keinen Clientstart.

Die Noise-Felder geology und exposure bestimmen sowohl die Auswahl der 14 Biome als auch die Übergänge der Höhenfunktionen. Der Startbereich bevorzugt das Sandmeer. Die Materialregeln liegen unter `src/main/resources/data/terranova/worldgen/material_rule/desert/`. DesertGeneratorMixin verhindert Strukturstarts, DesertSurface platziert lokale Dekorationen. Fremdmods, die Blöcke außerhalb der regulären Strukturphase setzen, benötigen eigene Kompatibilitätstests.

## Lizenz

Siehe LICENSE.
