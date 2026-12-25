# Severnaya-12: Fabric Mod

Minecraft-side prototype for the singleplayer polar station project. **This is an experimental import preview, not the finished game.**

## Toolchain

Minecraft **1.21.1**, Fabric Loader **0.20.1**, Fabric API **0.116.17+1.21.1**, Java **21**, Gradle **8.14.3**, Fabric Loom **1.10.5**.

## Run

1. Install **JDK 21**. Clone the repo.
2. On Windows run `gradlew.bat runClient`. On Linux run `bash gradlew runClient`. The first run downloads Minecraft, Fabric and Gradle.
3. Create a **creative singleplayer** world with **cheats enabled**, preferably a flat world.
4. Type `/s12 info` to inspect the bundled V23 scene.
5. Type `/s12 load` to display the block-only preview near your position.
6. Type `/s12 clear` to remove preview block entities within 192 blocks.

To compile a distributable mod: `gradlew.bat build` on Windows, `bash gradlew build` on Linux. The JAR will appear in `build/libs/`.

## Honest status

The bundled `station.bdengine` is the **original V23** scene. It contains **923 block displays, 4,202 textured item displays (heads), 18 markers, 9 text labels and 681 embedded paint textures**. This implementation parses the PRJ2/gzip structure and transform hierarchy and spawns **only the 923 block displays**. The 4,202 painted heads that make up most walls and details are NOT rendered. There is NO collision or door interaction yet. You will not see a finished station until the client mesh/texture renderer is implemented.

The preview uses temporary block display entities rather than editing Minecraft terrain. They may be saved with the world; use `/s12 clear` to delete them. Do not treat this as a completed asset import.

No GitHub Actions. Build and in-game behavior have **not** been verified: the development environment does not have network access to Gradle/Minecraft dependencies. If `runClient` fails, save the full Gradle output.

## Structure

```
src/main/java/dev/deenfoool/severnaya12/
  Severnaya12Mod.java          Fabric bootstrap
  bde/BdeReader.java           PRJ2/gzip and scene graph parser
  bde/BdeScene.java            MC-independent scene data
  command/StationPreview.java  Temporary block display preview
src/main/resources/
  fabric.mod.json
  assets/severnaya12/levels/station.bdengine
src/test/java/                  Decoder tests for raw JSON, corrupt header and real V23
```

## Next

First compile/run verification. Then dedicated GPU-batched client renderer for 4,202 painted cubes with BDE skin UVs and embedded PNG textures, room streaming and proper collision; only after that gameplay, doors, audio and custom menus.
