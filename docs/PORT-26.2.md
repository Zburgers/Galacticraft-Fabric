# Galacticraft 5 for Fabric 26.2

This port tracks Team Galacticraft's MIT-licensed Fabric rewrite at upstream
commit `6b96e89`, a 1.21.1 pre-alpha snapshot. The mod ID and asset namespace
are `galacticraft`.

## Upstream feature inventory

| Feature | Upstream implementation | 26.2 verification |
| --- | --- | --- |
| Rocket construction | NASA workbench, data-driven parts and tier-one rocket recipes, workbench preview | Client GameTest crafts and places the workbench and assembles a tier-one rocket. |
| Fuel and flight | Refinery, fuel loader, multiblock launch pad, fueled rocket and lander | Client GameTest assembles the pad, transfers fuel from a bucket through the loader, and launches with real flight physics. The test tops up the rocket after proving the loader transfer. |
| Space travel | Celestial selection, orbital map, travel predicates, planet and satellite teleporters, space station creation and return to Earth | Rocket-to-Moon selection and landing, return with `/gchouston`, station construction with the survival ingredients, and station and player state after reopening. |
| Worlds | Moon terrain, ruins, villages and pillager base, Venus noise terrain, asteroid-field chunk generator | The client renders Moon and Venus terrain and skies. It enters the asteroid field and asserts that the located asteroid generated. The dedicated server also generates and saves asteroid chunks. |
| Mars | Catalog entry, textures, blocks and biome scaffolding in this upstream snapshot | Mars appears in the celestial catalog. |
| Atmosphere and gear | Oxygen collection, compression, storage, sealing, bubbles, masks, tanks, suits, and parachutes. Celestial bodies supply gravity and environmental behavior. | The Moon client test detects health loss without oxygen and confirms protection after equipping an oxygen mask, gear, tank, and thermal pads. |
| Machines | MachineLib-backed coal and solar power, energy storage, electric furnaces and compressors, circuit fabrication, refinery, canning, and oxygen processing | Client GameTest crafts and places the coal generator and electric furnace, burns coal, and smelts porkchop. |
| Networks | Aluminum cables, fluid pipes, and platform variants | Server GameTests exercise aluminum wire and pipe transfer. |
| Entities | Moon villager, Greys, Gazer, Comet Cube, Oli Grub, Rumbler, evolved hostile mobs, skeleton boss, buggy and lander | Client GameTest lands with the lander and spawns a Moon villager and Gazer. |
| Items, construction and survival | Ores, tools, moon blocks, grating, flags, cheese, canned food, cryogenic chamber, air locks and magnetic crafting table | Server GameTests exercise gratings, dispensers, and magnetic crafting. |
| Presentation and progression | Planet and sky renders, entity models, machine and gear screens, sound events, jukebox songs and advancement-driven research | The client shows achievements for machine crafting, rocket launch, and Moon landing. Screenshots verify the workbench, machine screens, and celestial map. |
| Integrations | REI, JEI, EMI, WTHIT, AppleSkin and Mod Menu with Cloth Config | REI, JEI, WTHIT, AppleSkin, Mod Menu and Cloth Config compile. Runtime integration checks are pending. |

## Target runtime

Minecraft 26.2, Java 25, Fabric Loader 0.19.3, and Fabric API
`0.156.0+26.2`. The build bundles MachineLib `0.7.1+26.2`, DynamicDimensions
`0.10.0+26.2`, and the Wavefront OBJ reader. MachineLib bundles Team Reborn Energy 5.0.0. The Wavefront OBJ reader is
version 0.4.0. Its MIT license is included at `META-INF/licenses/obj-LICENSE`
in the Galacticraft jar. Mod Menu and Cloth Config are optional.
The production sources, unit tests, GameTest sources, and packaged access
widener validate with
`./gradlew --offline test jar compileGametestJava validateAccessWidener --console plain`.

## Build

```sh
export JAVA_HOME=/home/naki/.local/opt/android-studio/jbr
flock /tmp/mcmods-game.lock ./gradlew --offline clean build validateAccessWidener --console plain
ALSOFT_DRIVERS=null flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew --offline runDatagen --console plain
flock /tmp/mcmods-game.lock ./gradlew --offline runServer --console plain
flock /tmp/mcmods-game.lock ./gradlew --offline runGameTest --console plain
ALSOFT_DRIVERS=null LP_NUM_THREADS=2 flock /tmp/mcmods-game.lock xvfb-run -a ./gradlew --offline runClientGameTest --console plain
```

MachineLib and DynamicDimensions must be published to Maven Local before a
build. Gradle resolves these two mods exclusively from Maven Local.

## Compatibility changes

- 26.2 uses item model definitions, submitted entity render states, custom
  block-state model codecs, and environment attributes for dimensions. The
  port moves the Galacticraft renderers and generators to those APIs.
- Galacticraft timelines sample the shared Overworld clock. They repeat
  every 192,000 ticks on the Moon, 720,000 on Venus, 99,999,999 in the
  asteroid field, and 24,000 on stations. The Moon, Venus, and stations use
  the scaled vanilla twilight windows for sky light and terrain shading.
  The asteroid field keeps its upstream absence of skylight. The same sun
  angle controls the custom sky and solar panel output. The Moon keeps its
  custom star field visible in daylight. Sleeping on the Moon or Venus
  advances the shared clock to that world's dawn. Datapacks changing a
  planet's day length should update its celestial body and timeline together.
- The client suppresses lightning flashes while a player rides a rocket
  above the cloud limit. Shoulder parrots consume oxygen in batches of 20
  vacuum ticks at the configured per-tick rate. A malformed saved NASA
  workbench slot becomes empty and the surrounding ingredients keep their
  saved indices.
- The Java source tree retains the upstream layout. Fabric's client
  entrypoints and mixin configuration select the client render code.
- Cape role requests run on Minecraft's download pool with five-second
  connection and read timeouts. World-generation workers stay available
  during slow requests.
- Asteroid terrain runs on the server's chunk-generation workers, with
  serialized access to the generator's mutable noise state. The asteroid
  locator uses the same placement criterion as the terrain generator.
- Custom fluids register before fluidlogged blocks cache state. The
  grating tests check contained fuel, the dispenser's returned bucket,
  and the blindness effect from the oil.
- Atmosphere and gear use 26.2's server-side air and damage hooks. The
  Galacticraft equipment inventory still saves separately from vanilla armor.
- DynamicDimensions operations run on the server thread. If the startup
  loader rejects an individual station, Galacticraft removes its temporary
  celestial registry entry, preserves the saved record, and continues with
  the other stations. Older 26.2 station saves acquire the station day
  timeline on load. Station packets resolve timeline and clock references
  against the connection's registries. Station metadata is written on
  autosave, manual save, and shutdown. A completed temporary file replaces
  the previous metadata.
- Upstream server tests moved to the Fabric GameTest source set. MachineLib
  recipe test IDs include the machine name so each suite registers unique IDs.
  The sealing tests use a test environment that sets and restores the
  unbreathable atmosphere for that batch.
- EMI integration is removed because it has no 26.2 Fabric build. The
  1.21.1 port bundled Bad Packets, which has no direct Galacticraft callers.
  WTHIT supplies its own runtime dependencies.
- Optional integrations compile against REI 26.2.820 and Architectury
  21.0.2, JEI 30.48.0.244, WTHIT 20.0.1, AppleSkin 3.0.10 for 26.2,
  Mod Menu 20.0.3, and Cloth Config 26.2.155. Open the Galacticraft settings
  screen through Mod Menu with both Mod Menu and Cloth Config installed.
  Architectury 21.0.2 accepts the target loader and Fabric API versions.

## Milestone verification

- Datagen completed all providers and regenerated the tracked recipes, loot,
  tags, advancements, world generation, blockstates, and item definitions.
- Dedicated-server startup reached `Done` and shut down normally after
  loading 2,131 recipes and 2,265 advancements. The log has zero
  Galacticraft-related errors or warnings. The launch forced asteroid chunks,
  checked that a chunk loaded, and removed the temporary force-load tickets.
  Bronze and steel ingot compression recipes and their advancements load
  when the corresponding item tags have entries.
- The server suite passed all 143 required GameTests. The 141 existing tests
  cover the rocket, fluid and energy transfer, grating, sealer, and MachineLib
  machines. The two new tests check midnight and noon with the Moon
  dimension type and preserve the NASA workbench slots around a corrupt
  ingredient. The four configuration JUnit tests passed.
- The jar audit checked every entrypoint and mixin class, 2,514 asset paths,
  2,096 data paths, and the bundled library versions and checksums.

## Client play-through

`GalacticraftClientTests` passed under Xvfb. It creates a survival singleplayer
world with a fixed test setup and crafts and places the generator, furnace,
and NASA workbench.
It burns coal in the generator and uses a test battery to process porkchop
in the furnace. The test supplies parts in the workbench recipe slots and
takes the rocket through the menu. It builds the launch pad, transfers a
bucket of fuel through the loader, then tops up the tank for the full ascent.

The test launches and uses the celestial screen to choose the Moon. It holds
the brake until the lander touches down, checks damage in the vacuum, and
checks health and the oxygen HUD after equipping gear and thermal padding.
It spawns the Moon villager and Gazer, checks that the client receives
midnight lighting, and returns using `/gchouston`. During ascent it also
checks that lightning flashes below the cloud limit and disappear above it.

The test spends the station construction ingredients and uses Galacticraft's
`/dimensiontp` command to enter the generated station. It places a marker,
closes the world normally, and adds a rejected legacy dimension ID to the
saved station list. Reopening restores the player inside the valid station,
the marker, the oxygen tank, and the furnace output. The test removes the
valid station's timeline from the saved data before reopening to verify the
upgrade from older 26.2 station saves. The rejected station record remains
in the save. The additional planet checks use `/dimensiontp` in spectator mode.

Screenshots are retained locally under `run/screenshots/`.

| Files | What was inspected |
| --- | --- |
| `0000_coal-generator-powered.png`, `0001_electric-furnace-output.png` | Machine models and screens, coal burning, energy, and cooked porkchop. |
| `0002_nasa-workbench-tier-one-rocket.png`, `0003_rocket-fueling.png`, `0004_rocket-launch.png` | Workbench recipe and preview, fuel loader, launch exhaust and rocket model. |
| `0005_celestial-selection.png`, `0006_moon-selected.png` | Planet catalog, grid and orbit rings, Moon tier and destination button. |
| `0007_moon-lander.png`, `0008_moon-without-oxygen.png`, `0009_moon-terrain-sky-and-entities.png`, `0010_moon-oxygen-gear.png` | Lander touchdown, damaged health, lunar terrain and stars, both creature models, and equipped oxygen gear. |
| `0011_moon-midnight.png` | Moon terrain and creatures under midnight light, with the star field visible. |
| `0011_returned-to-overworld.png`, `0012_space-station.png`, `0013_world-restored.png` | Overworld rescue, generated station interior and sky, and rejoining after shutdown. |
| `0014_venus-terrain-and-sky.png` | Generated Venus rock and orange sky. |
| `0015_asteroid-field-terrain-and-sky.png` | Star field and the dark outline of the generated asteroid. The test asserts terrain in the chunk. The shot has insufficient light to inspect the rock textures. |

## Verification limits

- Runtime coverage used the Loom environment and an offline client. An
  upgrade of an existing 1.21.1 save and the Prism installation remain
  unverified. Audio output was disabled for headless testing.
- The offline client logged profile-certificate errors. One run timed out
  fetching the optional cape role list. The client continued through world
  startup and the gameplay assertions.
- The play-through covers representative machines, gear, and creatures.
  Full gameplay checks for every recipe, entity, structure, machine screen,
  station permission flow, and optional integration remain open.
- The upstream GitHub Actions files still target the original build. The
  26.2 build commands above use libraries published to Maven Local.

## Asset substitutions

- The assets use existing textures where the upstream source lacked the
  expected files. The meteoric iron door block uses the vanilla iron door
  texture. Raw desh, aluminum, tin, titanium, and lead blocks use vanilla
  raw-metal textures. The basic rocket-part schematics reuse the tier-two
  schematic art, the titanium upgrade reuses the vanilla smithing-template
  art, and eggs use vanilla 26.2 egg models. Vacuum glass items use existing
  Galacticraft textures, and the boss spawner uses the vanilla spawner model.
- Minecraft reduces block atlas mipmapping because the upstream Moon glass
  pane edge sprite is two pixels wide.
