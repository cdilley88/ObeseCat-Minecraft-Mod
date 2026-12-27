# ObeseCat

A Minecraft 1.21.1 mod for NeoForge 21.1.228. Evolve companions, combine ingredients in the Transmutation Cube, explore the Cow Level and power equipment with Tabbyrium.

## Build on Windows

Use a Java 21 JDK and the included Gradle wrapper. Run these commands from the repository root.

| Goal | Command |
| --- | --- |
| Check Java changes | `.\gradlew.bat compileJava` |
| Package a playtest JAR | `.\build-jar.cmd -SkipTests` |
| Build with unit tests | `.\build-jar.cmd` or `.\build-jar.ps1` |
| Launch the development client | `.\gradlew.bat runClient` |

Find packaged mods in `build/libs`. Use the filename reported by the helper. See the [Gradle commands](docs/gradle-command-cheat-sheet.md) for clean builds, version overrides and gameplay tests.

## Development references

Read the [Transmutation Cube reference](docs/transmutation-system-reference.md) before changing its 12-slot inventory or exact, unordered recipes. See also [Tabbyrium energy](docs/tabbyrium-energy-system.md) and [developer notes](docs/developer-notes.md).

The June [item report](docs/item-obtainment-report.md) and plans in `docs/superpowers` are historical snapshots.

## Resources

- [NeoForge documentation](https://docs.neoforged.net/)
- [Mojang mappings license](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md)
