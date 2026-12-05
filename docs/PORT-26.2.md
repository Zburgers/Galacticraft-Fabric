# Galacticraft 5 for Fabric 26.2

This port tracks Team Galacticraft's MIT-licensed Fabric rewrite at upstream
commit `6b96e89`, a 1.21.1 pre-alpha snapshot. The mod ID and asset namespace
are `galacticraft`.

## Upstream feature inventory

| Feature | Upstream implementation | 26.2 verification |
| --- | --- | --- |
| Rocket construction | NASA workbench, data-driven parts and tier-one rocket recipes, workbench preview | Pending |
| Fuel and flight | Refinery, fuel loader, multiblock launch pad, fueled rocket and lander | Pending |
| Space travel | Celestial selection, orbital map, travel predicates, planet and satellite teleporters, space station creation and return to Earth | Pending |
| Worlds | Moon terrain, ruins, villages and pillager base, Venus noise terrain, asteroid-field chunk generator | Pending |
| Mars | Decorative celestial body, textures, blocks and biome scaffolding. The upstream snapshot has no playable Mars dimension. | Pending map check |
| Atmosphere and gear | Oxygen collection, compression, storage, sealing, bubbles, masks, tanks, suits, and parachutes. Celestial bodies supply gravity and environmental behavior. | Pending |
| Machines | MachineLib-backed coal and solar power, energy storage, electric furnaces and compressors, circuit fabrication, refinery, canning, and oxygen processing | Pending |
| Networks | Aluminum cables, fluid pipes, and platform variants | Pending |
| Entities | Moon villager, Greys, Gazer, Comet Cube, Oli Grub, Rumbler, evolved hostile mobs, skeleton boss, buggy and lander | Pending |
| Items, construction and survival | Ores, tools, moon blocks, grating, flags, cheese, canned food, cryogenic chamber, air locks and magnetic crafting table | Pending |
| Presentation and progression | Planet and sky renders, entity models, machine and gear screens, sound events, jukebox songs and advancement-driven research | Pending |
| Integrations | REI, JEI, EMI, WTHIT, AppleSkin and Mod Menu with Cloth Config | Pending |

## Target runtime

Minecraft 26.2, Java 25, Fabric Loader 0.19.3, and Fabric API
`0.156.0+26.2`. The build bundles MachineLib `0.7.1+26.2`, DynamicDimensions
`0.10.0+26.2`, and the Wavefront OBJ reader. MachineLib bundles Team Reborn
Energy 5.0.0. The mod has no hard dependency on a config screen or recipe
viewer. The production sources and jar build with `./gradlew --offline classes jar --console plain`. Runtime verification is pending.

## Build

```sh
export JAVA_HOME=/home/naki/.local/opt/android-studio/jbr
flock /tmp/mcmods-game.lock ./gradlew clean build --console plain
ALSOFT_DRIVERS=null flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew runDatagen --console plain
flock /tmp/mcmods-game.lock ./gradlew runServer --console plain
ALSOFT_DRIVERS=null flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew runClientGameTest --console plain
```

MachineLib and DynamicDimensions must be published to Maven Local before a
build. Gradle resolves these two mods exclusively from Maven Local.

## Compatibility changes

- EMI integration is removed because it has no 26.2 Fabric build. The
  1.21.1 port bundled Bad Packets, which has no direct Galacticraft callers.
  WTHIT supplies its own runtime dependencies.
