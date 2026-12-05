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

package dev.galacticraft.mod.gametest.machine;

import dev.galacticraft.machinelib.api.gametest.MachineGameTest;
import dev.galacticraft.machinelib.api.gametest.annotation.MachineTest;
import dev.galacticraft.machinelib.api.gametest.annotation.TestSuite;
import dev.galacticraft.machinelib.api.storage.slot.FluidResourceSlot;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.entity.machine.OxygenCollectorBlockEntity;
import dev.galacticraft.mod.content.item.GCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import dev.galacticraft.machinelib.api.gametest.MachineTestDefinition;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;

import java.util.List;

@TestSuite("oxygen_collector")
public final class OxygenCollectorTestSuite extends MachineGameTest<OxygenCollectorBlockEntity> {
    public OxygenCollectorTestSuite() {
        super(GCBlocks.OXYGEN_COLLECTOR);
    }

    @Override
    public @NotNull List<MachineTestDefinition> registerTests() {
        List<MachineTestDefinition> tests = super.registerTests();
        tests.add(this.createChargeFromEnergyItemTest(OxygenCollectorBlockEntity.CHARGE_SLOT, GCItems.INFINITE_BATTERY));
        tests.add(this.createTest("vacuum", "no_atmospheric_oxygen", STRUCTURE_3x3, 2, 1,
                helper -> this.checkVacuumCollection(helper, false)));
        tests.add(this.createTest("vacuum", "collect_from_leaves", STRUCTURE_3x3, 2, 1,
                helper -> this.checkVacuumCollection(helper, true)));
        return tests;
    }

    @MachineTest(batch = "breathable")
    public Runnable collectOxygenFromAtmosphere(OxygenCollectorBlockEntity machine) {
        FluidResourceSlot oxygen = machine.fluidStorage().slot(OxygenCollectorBlockEntity.OXYGEN_TANK);

        machine.energyStorage().setEnergy(Long.MAX_VALUE / 2);

        return () -> Assertions.assertFalse(oxygen.isEmpty(), "Expected oxygen collector to produce oxygen in a breathable atmosphere!");
    }

    private void checkVacuumCollection(GameTestHelper helper, boolean addLeaves) {
        var level = helper.getLevel();
        boolean breathable = level.getDefaultBreathable();
        OxygenCollectorBlockEntity machine;
        // The collector captures the atmosphere when it enters the level.
        level.setDefaultBreathable(false);
        try {
            machine = this.createMachine(helper);
        } finally {
            level.setDefaultBreathable(breathable);
        }
        machine.energyStorage().setEnergy(Long.MAX_VALUE / 2);

        if (addLeaves) {
            BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);
            for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 2, 3, 2)) {
                if (helper.getBlockState(pos).is(Blocks.AIR)) {
                    helper.setBlock(pos, leaves);
                }
            }
        }

        helper.runAfterDelay(1, () -> {
            boolean produced = !machine.fluidStorage().slot(OxygenCollectorBlockEntity.OXYGEN_TANK).isEmpty();
            helper.assertTrue(produced == addLeaves, "Unexpected oxygen output in a vacuum");
            helper.succeed();
        });
    }
}
