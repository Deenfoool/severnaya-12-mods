# Severnaya-12 Mod Handoff

- GitHub repository: Deenfoool/severnaya-12-mods.
- Minecraft target: Java 1.21.1, Yarn mappings 1.21.1+build.3, Fabric 0.20.1, API 0.116.17+1.21.1, Java 21.
- Bundled asset is byte-exact `Severnaya-12-v23-interactive.bdengine` from the web-runtime repository, stored as `assets/severnaya12/levels/station.bdengine`.
- Actual scene count: 923 BlockDisplay, 4202 ItemDisplay, 18 markers, 9 text labels, 681 painted textures.
- Commands `/s12 info`, `/s12 load`, `/s12 clear` require cheats or operator permission.
- Parser: gzip -> PRJ2 offset 21 length 4 LE -> JSON -> recursive 4x4 row-major transforms; 32 MiB decompression limit; 100k node limit.
- Block preview: one native block_display per BlockDisplay, with NBT matrix and world-space position; tagged `severnaya12_preview`; clear within 192 blocks. No painting/collision. Entity approach is intentionally temporary.
- Core principle: parser and scene data separate from Minecraft renderer and gameplay code. No Minestom server; integrated singleplayer server.
- Next: verify Gradle build, validate display matrix orientation in-game, implement BDE painted-head client renderer, then collider/door/marker systems.
- No GitHub Actions. Compilation and in-game testing NOT yet verified, because direct network from the available container is disabled.
