/*
 * Copyright (c) 2019-2026 Team Galacticraft
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.galacticraft.mod.gametest;

import dev.galacticraft.api.registry.AddonRegistries;
import dev.galacticraft.api.accessor.SatelliteAccessor;
import dev.galacticraft.api.rocket.LaunchStage;
import dev.galacticraft.machinelib.api.menu.MachineMenu;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.gui.screen.ingame.CelestialSelectionScreen;
import dev.galacticraft.mod.client.gui.screen.ingame.CoalGeneratorScreen;
import dev.galacticraft.mod.client.gui.screen.ingame.ElectricFurnaceScreen;
import dev.galacticraft.mod.client.gui.screen.ingame.FuelLoaderScreen;
import dev.galacticraft.mod.client.gui.screen.ingame.RocketWorkbenchScreen;
import dev.galacticraft.mod.content.GCAccessorySlots;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.GCCelestialBodies;
import dev.galacticraft.mod.content.block.entity.machine.ElectricFurnaceBlockEntity;
import dev.galacticraft.mod.content.entity.vehicle.LanderEntity;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.network.c2s.SatelliteCreationPayload;
import dev.galacticraft.mod.screen.RocketWorkbenchMenu;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.dimension.GCTimelines;
import dev.galacticraft.mod.world.gen.custom.AsteroidChunkGenerator;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

public class GalacticraftClientTests implements FabricClientGameTest {
    private static final BlockPos TABLE = new BlockPos(0, 100, 0);
    private static final BlockPos FURNACE = new BlockPos(-2, 100, 0);
    private static final BlockPos GENERATOR = new BlockPos(2, 100, 0);
    private static final BlockPos WORKBENCH = new BlockPos(0, 100, 2);
    private static final BlockPos PAD = new BlockPos(0, 100, -6);
    private static final BlockPos LOADER = PAD.east(2);
    private static final BlockPos STATION_MARKER = new BlockPos(10, 63, 2);
    private static final Identifier REJECTED_STATION = Identifier.fromNamespaceAndPath("galacticraft", "../legacy_station");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1100, 640);
        context.runOnClient(client -> {
            client.options.guiScale().set(2);
            client.resizeGui();
        });
        TestWorldSave save;
        ResourceKey<Level> station;
        try (var world = context.worldBuilder().setUseConsistentSettings(true).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            server.runCommand("fill -8 99 -12 8 99 8 minecraft:stone");
            server.runCommand("setblock 0 100 0 minecraft:crafting_table");
            server.runCommand("tp @a 0.5 100 -2.5 0 20");
            server.runCommand("gamemode survival @a");
            server.runCommand("gamerule minecraft:natural_health_regeneration false");
            server.runCommand("gamerule minecraft:spawn_mobs false");
            context.waitFor(client -> client.player != null && client.level.getBlockState(TABLE).is(Blocks.CRAFTING_TABLE));
            world.getConnection().waitForChunksRender();

            craft(context, world, GCBlocks.COAL_GENERATOR,
                    Items.COPPER_INGOT, Items.COPPER_INGOT, Items.COPPER_INGOT,
                    GCItems.ALUMINUM_INGOT, Blocks.FURNACE, GCItems.ALUMINUM_INGOT,
                    GCItems.ALUMINUM_INGOT, GCBlocks.ALUMINUM_WIRE, GCItems.ALUMINUM_INGOT);
            craft(context, world, GCBlocks.ELECTRIC_FURNACE,
                    GCItems.COMPRESSED_STEEL, GCItems.COMPRESSED_STEEL, GCItems.COMPRESSED_STEEL,
                    GCItems.COMPRESSED_STEEL, Blocks.FURNACE, GCItems.COMPRESSED_STEEL,
                    GCItems.COMPRESSED_ALUMINUM, GCItems.BASIC_WAFER, GCItems.COMPRESSED_ALUMINUM);
            craft(context, world, GCBlocks.ROCKET_WORKBENCH,
                    GCItems.COMPRESSED_STEEL, Blocks.CRAFTING_TABLE, GCItems.COMPRESSED_STEEL,
                    Blocks.LEVER, GCItems.ADVANCED_WAFER, Blocks.LEVER,
                    GCItems.COMPRESSED_STEEL, Blocks.REDSTONE_TORCH, GCItems.COMPRESSED_STEEL);

            placeCrafted(context, world, GENERATOR, GCBlocks.COAL_GENERATOR);
            placeCrafted(context, world, FURNACE, GCBlocks.ELECTRIC_FURNACE);
            open(context, world, GENERATOR, CoalGeneratorScreen.class);
            transfer(context, world, 9, new ItemStack(Items.COAL, 2));
            context.waitFor(client -> ((MachineMenu<?>) client.player.containerMenu).energyStorage.getAmount() > 0, 300);
            context.takeScreenshot("coal-generator-powered");
            close(context, world);

            open(context, world, FURNACE, ElectricFurnaceScreen.class);
            transfer(context, world, 9, new ItemStack(GCItems.INFINITE_BATTERY));
            transfer(context, world, 10, new ItemStack(Items.PORKCHOP));
            server.waitFor(s -> s.overworld().getBlockEntity(FURNACE) instanceof ElectricFurnaceBlockEntity furnace
                    && furnace.itemStorage().getItem(ElectricFurnaceBlockEntity.OUTPUT_SLOT).is(Items.COOKED_PORKCHOP), 480);
            context.waitFor(client -> client.player.containerMenu.slots.stream()
                    .anyMatch(slot -> slot.getItem().is(Items.COOKED_PORKCHOP)));
            context.takeScreenshot("electric-furnace-output");
            close(context, world);

            server.runCommand("tp @a 0.5 100 4.5 180 20");
            placeCrafted(context, world, WORKBENCH, GCBlocks.ROCKET_WORKBENCH);
            open(context, world, WORKBENCH, RocketWorkbenchScreen.class);
            server.runOnServer(s -> {
                var menu = (RocketWorkbenchMenu) player(s).containerMenu;
                for (int i = 0; i < menu.getRecipeSize(); i++) {
                    var firstItem = menu.recipe.getIngredients().get(i).items().findFirst().orElseThrow();
                    menu.getSlot(i).set(new ItemStack(firstItem));
                }
                menu.broadcastChanges();
            });
            context.waitFor(client -> client.player.containerMenu.slots.stream().anyMatch(slot -> slot.getItem().is(GCItems.ROCKET)));
            context.waitTicks(5);
            context.takeScreenshot("nasa-workbench-tier-one-rocket");
            context.runOnClient(client -> {
                var menu = (RocketWorkbenchMenu) client.player.containerMenu;
                int output = java.util.stream.IntStream.range(0, menu.slots.size())
                        .filter(i -> menu.getSlot(i).getItem().is(GCItems.ROCKET)).findFirst().orElseThrow();
                client.gameMode.handleContainerInput(menu.containerId, output, 0, ContainerInput.QUICK_MOVE, client.player);
            });
            server.waitFor(s -> player(s).getInventory().contains(stack -> stack.is(GCItems.ROCKET)));
            close(context, world);

            server.runCommand("tp @a 0.5 100 -3.5 180 35");
            for (BlockPos pos : BlockPos.betweenClosed(PAD.offset(-1, 0, -1), PAD.offset(1, 0, 1))) {
                give(world, 0, new ItemStack(GCBlocks.ROCKET_LAUNCH_PAD));
                place(context, world, pos.immutable(), GCBlocks.ROCKET_LAUNCH_PAD);
            }
            give(world, 0, new ItemStack(GCBlocks.FUEL_LOADER));
            place(context, world, LOADER, GCBlocks.FUEL_LOADER);
            select(world, GCItems.ROCKET);
            context.waitFor(client -> client.player.getMainHandItem().is(GCItems.ROCKET));
            useBlock(context, PAD, Direction.UP);
            server.waitFor(s -> rocket(s) != null);
            open(context, world, LOADER, FuelLoaderScreen.class);
            transfer(context, world, 9, new ItemStack(GCItems.INFINITE_BATTERY));
            transfer(context, world, 10, new ItemStack(GCItems.FUEL_BUCKET));
            server.waitFor(s -> rocket(s).getFuel() > 50_000, 550);
            context.takeScreenshot("rocket-fueling");
            // The loader transferred a real bucket. Top the tank up for the full-height ascent.
            server.runOnServer(s -> rocket(s).setFuel(40 * FluidConstants.BUCKET));
            close(context, world);

            context.runOnClient(client -> {
                var rocket = client.level.getEntitiesOfClass(RocketEntity.class, client.player.getBoundingBox().inflate(8)).getFirst();
                client.gameMode.interact(client.player, rocket, new EntityHitResult(rocket), InteractionHand.MAIN_HAND);
            });
            context.waitFor(client -> client.player.getVehicle() instanceof RocketEntity);
            require(lightningChangesSkyColor(context), "Lightning should flash below the clouds");
            context.getInput().holdKeyFor(options -> options.keyJump, 3);
            server.waitFor(s -> rocket(s).getLaunchStage() == LaunchStage.WARNING);
            context.waitTicks(5);
            context.getInput().holdKeyFor(options -> options.keyJump, 3);
            server.waitFor(s -> rocket(s).getLaunchStage() == LaunchStage.LAUNCHED, 600);
            context.waitFor(client -> client.player.getVehicle() instanceof RocketEntity rocket && rocket.getLaunchStage() == LaunchStage.LAUNCHED);
            context.takeScreenshot("rocket-launch");
            context.waitFor(client -> client.player.getVehicle() instanceof RocketEntity rocket && rocket.getY() > Constant.CLOUD_LIMIT, 1200);
            require(!lightningChangesSkyColor(context), "Lightning should not flash while the rocket is above the clouds");
            context.waitFor(client -> client.gui.screen() instanceof CelestialSelectionScreen, 2400);
            context.waitTicks(40);
            context.takeScreenshot("celestial-selection");

            selectMoon(context);
            context.waitFor(client -> client.player != null && client.player.level().dimension().equals(GCDimensions.MOON), 1200);
            context.waitFor(client -> client.player.getVehicle() instanceof LanderEntity);
            context.getInput().holdKey(options -> options.keyJump);
            try {
                server.waitFor(s -> player(s).getVehicle() instanceof LanderEntity lander && lander.onGround(), 2400);
            } finally {
                context.getInput().releaseKey(options -> options.keyJump);
            }
            context.waitFor(client -> client.player.getVehicle() instanceof LanderEntity lander && lander.onGround());
            world.getConnection().waitForChunksRender();
            context.takeScreenshot("moon-lander");
            context.runOnClient(client -> {
                var lander = (LanderEntity) client.player.getVehicle();
                client.gameMode.interact(client.player, lander, new EntityHitResult(lander), InteractionHand.MAIN_HAND);
            });
            server.waitFor(s -> player(s).getVehicle() == null);
            server.runCommand("execute as @a at @s positioned ~ ~ ~8 positioned over motion_blocking_no_leaves run tp @s ~ ~ ~ 0 0");
            context.waitTicks(10);
            server.waitFor(s -> player(s).getHealth() < 20, 120);
            context.waitFor(client -> client.player.getHealth() < 20.0F);
            context.takeScreenshot("moon-without-oxygen");
            server.runOnServer(s -> {
                var player = player(s);
                var gear = player.galacticraft$getGearInv();
                gear.setItem(GCAccessorySlots.OXYGEN_MASK_SLOT, new ItemStack(GCItems.OXYGEN_MASK));
                gear.setItem(GCAccessorySlots.OXYGEN_GEAR_SLOT, new ItemStack(GCItems.OXYGEN_GEAR));
                gear.setItem(GCAccessorySlots.OXYGEN_TANK_1_SLOT, new ItemStack(GCItems.INFINITE_OXYGEN_TANK));
                var suit = java.util.List.of(GCItems.THERMAL_PADDING_HELMET, GCItems.THERMAL_PADDING_CHESTPIECE,
                        GCItems.THERMAL_PADDING_LEGGINGS, GCItems.THERMAL_PADDING_BOOTS);
                for (int slot = 0; slot < suit.size(); slot++) {
                    player.galacticraft$getThermalArmor().setItem(slot, new ItemStack(suit.get(slot)));
                }
                player.setHealth(20);
            });
            context.waitTicks(70);
            server.runOnServer(s -> require(player(s).getHealth() == 20, "Oxygen gear did not prevent damage"));
            server.runCommand("execute at @a positioned ^1 ^ ^5 positioned over motion_blocking_no_leaves run summon galacticraft:moon_villager ~ ~ ~ {NoAI:1b,Rotation:[180f,0f]}");
            server.runCommand("execute at @a positioned ^-2 ^ ^5 positioned over motion_blocking_no_leaves run summon galacticraft:gazer ~ ~ ~ {NoAI:1b,Rotation:[180f,0f]}");
            context.waitFor(client -> {
                var nearby = client.player.getBoundingBox().inflate(12);
                return !client.level.getEntities(GCEntityTypes.MOON_VILLAGER, nearby, entity -> true).isEmpty()
                        && !client.level.getEntities(GCEntityTypes.GAZER, nearby, entity -> true).isEmpty();
            });
            world.getConnection().waitForChunksRender();
            server.runOnServer(s -> {
                var moon = player(s).level();
                moon.clockManager().setTotalTicks(moon.dimensionType().defaultClock().orElseThrow(), 48_000);
            });
            context.waitFor(client -> client.level.environmentAttributes().getDimensionValue(EnvironmentAttributes.SKY_LIGHT_FACTOR) > 0.99F);
            context.takeScreenshot("moon-terrain-sky-and-entities");
            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.takeScreenshot("moon-oxygen-gear");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));

            server.runOnServer(s -> {
                var moon = player(s).level();
                moon.clockManager().setTotalTicks(moon.dimensionType().defaultClock().orElseThrow(), 144_000);
            });
            context.waitFor(client -> client.level.getSkyDarken() >= 11
                    && client.level.environmentAttributes().getDimensionValue(EnvironmentAttributes.SKY_LIGHT_FACTOR) < 0.25F);
            context.waitTicks(5);
            context.takeScreenshot("moon-midnight");

            context.runOnClient(client -> client.player.connection.sendCommand("gchouston"));
            context.waitTicks(5);
            context.runOnClient(client -> client.player.connection.sendCommand("gchouston"));
            context.waitFor(client -> client.player.level().dimension().equals(Level.OVERWORLD));
            context.waitForScreen(null);
            world.getConnection().waitForChunksRender();
            context.takeScreenshot("returned-to-overworld");

            give(world, 9, new ItemStack(GCItems.ALUMINUM_INGOT, 16));
            give(world, 10, new ItemStack(GCItems.TIN_INGOT, 32));
            give(world, 11, new ItemStack(Items.COPPER_INGOT, 8));
            give(world, 12, new ItemStack(GCItems.ADVANCED_WAFER));
            context.runOnClient(client -> ClientPlayNetworking.send(new SatelliteCreationPayload(GCCelestialBodies.EARTH)));
            server.waitFor(s -> !((SatelliteAccessor) s).galacticraft$getSatellites().isEmpty());
            Identifier stationId = server.computeOnServer(s -> ((SatelliteAccessor) s).galacticraft$getSatellites().keySet().iterator().next());
            station = ResourceKey.create(Registries.DIMENSION, stationId);
            context.waitFor(client -> ((SatelliteAccessor) client.player.connection).galacticraft$getSatellites().containsKey(stationId));
            server.runOnServer(s -> {
                for (int slot = 9; slot <= 12; slot++) {
                    require(player(s).getInventory().getItem(slot).isEmpty(), "Station construction did not consume its ingredients");
                }
            });
            server.runCommand("dimensiontp " + stationId + " @a");
            context.waitFor(client -> client.player.level().dimension().equals(station), 1200);
            world.getConnection().waitForChunksRender();
            server.runOnServer(s -> require(!s.getLevel(station).getBlockState(new BlockPos(10, 61, 3)).isAir(),
                    "The station generator did not place a floor at the arrival point"));
            context.takeScreenshot("space-station");
            server.runCommand("execute in " + stationId + " run setblock 10 63 2 minecraft:glowstone");
            context.waitFor(client -> client.level.getBlockState(STATION_MARKER).is(Blocks.GLOWSTONE));
            context.waitTicks(20);
        }

        Path satellitesFile = save.getSaveDirectory().resolve("satellites.dat");
        prepareLegacyStationSave(satellitesFile);
        try (var world = save.open()) {
            var server = world.getServer();
            context.waitFor(client -> client.player != null && client.player.level().dimension().equals(station), 1200);
            world.getConnection().waitForChunksRender();
            server.runOnServer(s -> {
                require(s.overworld().getBlockEntity(FURNACE) instanceof ElectricFurnaceBlockEntity furnace
                        && furnace.itemStorage().getItem(ElectricFurnaceBlockEntity.OUTPUT_SLOT).is(Items.COOKED_PORKCHOP),
                        "Furnace output did not survive reloading");
                require(player(s).galacticraft$getOxygenTanks().getItem(0).is(GCItems.INFINITE_OXYGEN_TANK),
                        "Player oxygen gear did not survive reloading");
                var satellites = ((SatelliteAccessor) s).galacticraft$getSatellites();
                require(satellites.size() == 1 && !satellites.containsKey(REJECTED_STATION) && satellites.keySet().stream()
                        .allMatch(id -> s.getLevel(ResourceKey.create(Registries.DIMENSION, id)) != null),
                        "Space station did not survive reloading");
                require(s.getLevel(station).dimensionType().timelines().stream().anyMatch(timeline -> timeline.is(GCTimelines.STATION)),
                        "The legacy station did not acquire a day timeline");
                require(s.getLevel(station).getBlockState(STATION_MARKER).is(Blocks.GLOWSTONE),
                        "A block placed in the station did not survive reloading");
            });
            context.takeScreenshot("world-restored");
            visitOtherWorlds(context, world);
        }

        require(readSatellites(satellitesFile).getListOrEmpty("satellites").stream()
                .filter(CompoundTag.class::isInstance).map(CompoundTag.class::cast)
                .anyMatch(saved -> saved.getStringOr("id", "").equals(REJECTED_STATION.toString())),
                "Rejected station data was lost after saving");
    }

    private static boolean lightningChangesSkyColor(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            var level = client.level;
            var attributes = level.environmentAttributes();
            var pos = client.player.blockPosition();
            level.setSkyFlashTime(0);
            attributes.invalidateTickCache();
            int baseline = attributes.getValue(EnvironmentAttributes.SKY_COLOR, pos);
            try {
                level.setSkyFlashTime(2);
                attributes.invalidateTickCache();
                return attributes.getValue(EnvironmentAttributes.SKY_COLOR, pos) != baseline;
            } finally {
                level.setSkyFlashTime(0);
                attributes.invalidateTickCache();
            }
        });
    }

    private static void visitOtherWorlds(ClientGameTestContext context, TestSingleplayerContext world) {
        var server = world.getServer();
        server.runCommand("gamemode spectator @a");
        server.runCommand("dimensiontp galacticraft:venus @a");
        context.waitFor(client -> client.player.level().dimension().equals(GCDimensions.VENUS), 1200);
        world.getConnection().waitForChunksRender();
        server.runOnServer(s -> {
            var venus = player(s).level();
            var surface = player(s).blockPosition().below();
            require(venus.getBlockState(surface.below(8)).is(GCBlocks.HARD_VENUS_ROCK),
                    "Venus did not generate its rock terrain under the arrival point");
        });
        server.runCommand("execute as @a at @s run tp @s ~ ~5 ~ 0 20");
        context.waitTicks(10);
        context.takeScreenshot("venus-terrain-and-sky");

        BlockPos asteroidChunk = server.computeOnServer(s -> {
            var field = s.getLevel(GCDimensions.ASTEROID);
            var generator = (AsteroidChunkGenerator) field.getChunkSource().getGenerator();
            var candidate = generator.isLargeAsteroidAt(0, 0);
            require(candidate != null, "The asteroid generator could not locate an asteroid");
            return new BlockPos(candidate.x, 0, candidate.z);
        });
        server.runCommand("dimensiontp galacticraft:asteroid @a " + (asteroidChunk.getX() + 8) + " 240 " + (asteroidChunk.getZ() + 8));
        context.waitFor(client -> client.player.level().dimension().equals(GCDimensions.ASTEROID), 1200);
        world.getConnection().waitForChunksRender();
        BlockPos asteroid = server.computeOnServer(s -> {
            var field = s.getLevel(GCDimensions.ASTEROID);
            var chunk = field.getChunkSource().getChunkNow(asteroidChunk.getX() >> 4, asteroidChunk.getZ() >> 4);
            require(chunk != null, "The asteroid chunk was not sent to the player");
            BlockPos highest = asteroidChunk.atY(field.getMinY());
            for (int x = asteroidChunk.getX(); x < asteroidChunk.getX() + 16; x++) {
                for (int z = asteroidChunk.getZ(); z < asteroidChunk.getZ() + 16; z++) {
                    int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
                    if (y > highest.getY()) highest = new BlockPos(x, y, z);
                }
            }
            require(!chunk.getBlockState(highest).isAir(), "The generator did not place the located asteroid");
            return highest;
        });
        server.runCommand("dimensiontp galacticraft:asteroid @a " + (asteroid.getX() + 0.5) + " "
                + (asteroid.getY() + 14) + " " + (asteroid.getZ() - 14));
        server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 40");
        world.getConnection().waitForChunksRender();
        context.waitTicks(10);
        context.takeScreenshot("asteroid-field-terrain-and-sky");
        context.waitTicks(20);
    }

    private static void prepareLegacyStationSave(Path file) {
        CompoundTag data = readSatellites(file);
        var satellites = data.getListOrEmpty("satellites");
        require(satellites.size() == 1, "The newly built station was not saved on shutdown");
        var savedStation = satellites.getCompoundOrEmpty(0);
        var dimensionType = savedStation.getCompoundOrEmpty("options").getCompoundOrEmpty("type");
        require(dimensionType.contains("timelines"), "New station did not save a day timeline");
        dimensionType.remove("timelines");
        dimensionType.remove("default_clock");
        var invalid = savedStation.copy();
        invalid.putString("id", REJECTED_STATION.toString());
        invalid.putString("world", REJECTED_STATION.toString());
        satellites.add(0, invalid);
        try {
            NbtIo.writeCompressed(data, file);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static CompoundTag readSatellites(Path file) {
        try {
            return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void craft(ClientGameTestContext context, TestSingleplayerContext world, ItemLike output, ItemLike... inputs) {
        open(context, world, TABLE, CraftingScreen.class);
        world.getServer().runOnServer(s -> {
            var player = player(s);
            var menu = (CraftingMenu) player.containerMenu;
            for (int i = 0; i < inputs.length; i++) {
                menu.getSlot(i + 1).set(new ItemStack(inputs[i]));
            }
            menu.broadcastChanges();
        });
        context.waitFor(client -> client.player.containerMenu.getSlot(0).getItem().is(output.asItem()));
        context.runOnClient(client -> client.gameMode.handleContainerInput(client.player.containerMenu.containerId,
                0, 0, ContainerInput.QUICK_MOVE, client.player));
        world.getServer().waitFor(s -> player(s).getInventory().contains(new ItemStack(output)));
        close(context, world);
    }

    private static void placeCrafted(ClientGameTestContext context, TestSingleplayerContext world, BlockPos pos, Block block) {
        select(world, block);
        place(context, world, pos, block);
    }

    private static void place(ClientGameTestContext context, TestSingleplayerContext world, BlockPos pos, Block block) {
        context.waitFor(client -> client.player.getMainHandItem().is(block.asItem()));
        useBlock(context, pos.below(), Direction.UP);
        world.getServer().waitFor(s -> s.overworld().getBlockState(pos).is(block));
        context.waitFor(client -> client.level.getBlockState(pos).is(block));
    }

    private static void open(ClientGameTestContext context, TestSingleplayerContext world, BlockPos pos, Class<? extends Screen> screen) {
        give(world, 0, ItemStack.EMPTY);
        context.waitFor(client -> client.player.getMainHandItem().isEmpty());
        useBlock(context, pos, Direction.UP);
        context.waitForScreen(screen);
    }

    private static void useBlock(ClientGameTestContext context, BlockPos pos, Direction face) {
        context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5),
                        face, pos, false)));
    }

    private static void select(TestSingleplayerContext world, ItemLike item) {
        world.getServer().runOnServer(s -> {
            var player = player(s);
            var inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                if (inventory.getItem(slot).is(item.asItem())) {
                    var found = inventory.getItem(slot);
                    inventory.setItem(slot, inventory.getItem(0));
                    inventory.setItem(0, found);
                    player.containerMenu.broadcastChanges();
                    return;
                }
            }
            throw new AssertionError("Crafted item is absent from the player's inventory: " + item);
        });
    }

    private static void give(TestSingleplayerContext world, int index, ItemStack stack) {
        world.getServer().runOnServer(s -> {
            var player = player(s);
            player.getInventory().setItem(index, stack);
            player.containerMenu.broadcastChanges();
        });
    }

    private static void transfer(ClientGameTestContext context, TestSingleplayerContext world, int index, ItemStack stack) {
        give(world, index, stack);
        context.waitFor(client -> ItemStack.matches(client.player.getInventory().getItem(index), stack));
        context.runOnClient(client -> {
            var player = client.player;
            var menu = player.containerMenu;
            int slot = menu.findSlot(player.getInventory(), index).orElseThrow();
            client.gameMode.handleContainerInput(menu.containerId, slot, 0, ContainerInput.QUICK_MOVE, player);
        });
        world.getConnection().waitForServerboundPackets();
    }

    private static void selectMoon(ClientGameTestContext context) {
        context.runOnClient(client -> {
            var screen = (CelestialSelectionScreen) client.gui.screen();
            var bodies = client.level.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY);
            var earth = bodies.getValueOrThrow(GCCelestialBodies.EARTH);
            var planets = bodies.stream().filter(body -> GCCelestialBodies.SOL.equals(body.parent().orElse(null)))
                    .sorted(java.util.Comparator.comparingDouble(body -> body.position().lineScale())).toList();
            int earthRow = planets.indexOf(earth);
            require(earthRow >= 0, "Earth is absent from the list of planets");
            int border = screen.width / 65 + (screen.width / 65) / 4;
            click(screen, border + 25, border + 55 + 14 * earthRow);
        });
        context.waitTicks(40);
        context.runOnClient(client -> {
            var screen = (CelestialSelectionScreen) client.gui.screen();
            int border = screen.width / 65 + (screen.width / 65) / 4;
            var bodies = client.level.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY);
            int earthRow = bodies.stream().filter(body -> GCCelestialBodies.SOL.equals(body.parent().orElse(null)))
                    .sorted(java.util.Comparator.comparingDouble(body -> body.position().lineScale())).toList()
                    .indexOf(bodies.getValueOrThrow(GCCelestialBodies.EARTH));
            click(screen, border + 25, border + 55 + 14 * (earthRow + 1));
        });
        context.waitTicks(20);
        context.takeScreenshot("moon-selected");
        context.runOnClient(client -> {
            var screen = (CelestialSelectionScreen) client.gui.screen();
            int border = screen.width / 65 + (screen.width / 65) / 4;
            click(screen, screen.width - border - 40, border + 6);
        });
    }

    private static void click(Screen screen, int x, int y) {
        require(screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(GLFW.GLFW_MOUSE_BUTTON_LEFT, 0)), false),
                "Celestial screen did not handle click at " + x + ", " + y);
    }

    private static RocketEntity rocket(MinecraftServer server) {
        return server.overworld().getEntitiesOfClass(RocketEntity.class,
                player(server).getBoundingBox().inflate(128)).stream().findFirst().orElse(null);
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static void close(ClientGameTestContext context, TestSingleplayerContext world) {
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitForScreen(null);
        world.getServer().waitFor(server -> player(server).containerMenu == player(server).inventoryMenu);
    }

    private static void require(boolean success, String message) {
        if (!success) throw new AssertionError(message);
    }
}
