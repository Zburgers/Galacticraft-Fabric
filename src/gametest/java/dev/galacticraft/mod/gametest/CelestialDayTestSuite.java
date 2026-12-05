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

import dev.galacticraft.dynamicdimensions.api.DynamicDimensionRegistry;
import dev.galacticraft.mod.api.block.entity.SolarPanel.SolarPanelSource;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.entity.machine.BasicSolarPanelBlockEntity;
import dev.galacticraft.mod.world.dimension.GCDimensionTypes;
import dev.galacticraft.mod.world.dimension.GCTimelines;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Objects;
import java.util.stream.IntStream;

public class CelestialDayTestSuite implements GalacticraftGameTest {
    @GameTest(structure = EMPTY_STRUCTURE)
    public void lunarSurfaceAndSolarOutputFollowTheDay(GameTestHelper context) {
        var testLevel = context.getLevel();
        var server = testLevel.getServer();
        // Fabric's server test preset only loads the vanilla dimensions.
        var registries = server.registryAccess();
        var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        var codec = DimensionType.DIRECT_CODEC;
        var moonType = codec.parse(ops, codec.encodeStart(ops, registries.getOrThrow(GCDimensionTypes.MOON).value()).getOrThrow()).getOrThrow();
        var moon = Objects.requireNonNull(DynamicDimensionRegistry.from(server).loadDynamicDimension(
                Identifier.fromNamespaceAndPath("galacticraft-test", "lunar_lighting"),
                testLevel.getChunkSource().getGenerator(), moonType), "Could not load the lunar lighting test dimension");
        var clock = moon.dimensionType().defaultClock().orElseThrow();
        var clocks = moon.clockManager();
        long originalTime = clocks.getTotalTicks(clock);
        var pos = moon.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(8, 0, 8)).above(2);
        var originalBlock = moon.getBlockState(pos);
        var panelState = GCBlocks.BASIC_SOLAR_PANEL.defaultBlockState();
        moon.setBlockAndUpdate(pos, panelState);
        var panel = (BasicSolarPanelBlockEntity) moon.getBlockEntity(pos);
        var spawnPos = pos.above(3);

        try {
            panel.tickConstant(moon, pos, panelState, Profiler.get());
            clocks.setTotalTicks(clock, 144_000);
            moon.environmentAttributes().invalidateTickCache();
            moon.updateSkyBrightness();
            panel.tick(moon, pos, panelState, Profiler.get());
            context.assertTrue(moon.canSeeSky(spawnPos) && moon.getMaxLocalRawBrightness(spawnPos) <= 4,
                    "The exposed lunar surface should have at most 4 light at midnight");
            context.assertTrue(moon.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos).canSleep(moon),
                    "Beds should allow sleep on the Moon at midnight");
            context.assertTrue(IntStream.range(0, 64).anyMatch(seed -> Monster.isDarkEnoughToSpawn(moon, spawnPos, RandomSource.create(seed))),
                    "The lunar surface should pass the natural monster light check at midnight");
            context.assertTrue(panel.getSource() == SolarPanelSource.NIGHT && panel.getCurrentEnergyGeneration() == 0,
                    "The lunar panel should report night and produce no power at midnight");
            context.assertTrue(clocks.moveToTimeMarker(clock, GCTimelines.MOON_WAKE_UP) && clocks.getTotalTicks(clock) == 192_000,
                    "Sleeping should advance the shared clock to the next lunar dawn");

            // Sample noon in the second lunar day to exercise the timeline's wrap.
            clocks.setTotalTicks(clock, 240_000);
            moon.environmentAttributes().invalidateTickCache();
            moon.updateSkyBrightness();
            panel.tick(moon, pos, panelState, Profiler.get());
            context.assertTrue(moon.getMaxLocalRawBrightness(spawnPos) == 15, "The lunar surface should have full light at noon");
            context.assertFalse(moon.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos).canSleep(moon),
                    "Beds should deny sleep on the Moon at noon");
            context.assertFalse(IntStream.range(0, 64).anyMatch(seed -> Monster.isDarkEnoughToSpawn(moon, spawnPos, RandomSource.create(seed))),
                    "The lunar surface should fail the natural monster light check at noon");
            context.assertTrue(panel.getSource() == SolarPanelSource.DAY && panel.getCurrentEnergyGeneration() > 0,
                    "The lunar panel should report daylight and produce power at noon");
            context.succeed();
        } finally {
            clocks.setTotalTicks(clock, originalTime);
            moon.environmentAttributes().invalidateTickCache();
            moon.updateSkyBrightness();
            moon.setBlockAndUpdate(pos, originalBlock);
        }
    }
}
