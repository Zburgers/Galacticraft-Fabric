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
Energy 5.0.0. The Wavefront OBJ reader is version 0.4.0. Mod Menu and Cloth Config are optional.
The production sources, unit tests, GameTest sources, and packaged access
widener validate with
`./gradlew --offline test jar compileGametestJava validateAccessWidener --console plain`.

## Build

```sh
export JAVA_HOME=/home/naki/.local/opt/android-studio/jbr
flock /tmp/mcmods-game.lock ./gradlew --offline clean build --console plain
ALSOFT_DRIVERS=null flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew --offline runDatagen --console plain
flock /tmp/mcmods-game.lock ./gradlew --offline runServer --console plain
flock /tmp/mcmods-game.lock ./gradlew --offline runGameTest --console plain
ALSOFT_DRIVERS=null flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew --offline runClientGameTest --console plain
```

MachineLib and DynamicDimensions must be published to Maven Local before a
build. Gradle resolves these two mods exclusively from Maven Local.

## Compatibility changes

- 26.2 uses item model definitions, submitted entity render states, custom
  block-state model codecs, and environment attributes for dimensions. The
  port moves the Galacticraft renderers and generators to those APIs.
- Atmosphere and gear use 26.2's server-side air and damage hooks. The
  Galacticraft equipment inventory still saves separately from vanilla armor.
- DynamicDimensions operations run on the server thread. If the startup
  loader rejects an individual station, Galacticraft removes its temporary
  celestial registry entry, preserves the saved record, and continues with
  the other stations.
- Upstream server tests moved to the Fabric GameTest source set. MachineLib
  recipe test IDs include the machine name so each suite registers unique IDs.

- EMI integration is removed because it has no 26.2 Fabric build. The
  1.21.1 port bundled Bad Packets, which has no direct Galacticraft callers.
  WTHIT supplies its own runtime dependencies.
- Optional integrations compile against REI 26.2.820 and Architectury
  21.0.2, JEI 30.48.0.244, WTHIT 20.0.1, AppleSkin 3.0.10 for 26.2,
  Mod Menu 20.0.3, and Cloth Config 26.2.155. Open the Galacticraft settings
  screen through Mod Menu with both Mod Menu and Cloth Config installed.

## Milestone verification

- Datagen completed all providers and regenerated the tracked recipes, loot,
  tags, advancements, world generation, blockstates, and item definitions.
- Dedicated-server startup reached `Done` and shut down normally after
  loading 2,131 recipes and 2,265 advancements. Bronze and steel ingot
  compression recipes and their advancements load when the corresponding
  item tags have entries.
