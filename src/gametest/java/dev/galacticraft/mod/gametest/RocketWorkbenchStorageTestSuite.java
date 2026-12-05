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

import dev.galacticraft.mod.machine.storage.VariableSizedContainer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public class RocketWorkbenchStorageTestSuite implements GalacticraftGameTest {
    @GameTest(structure = EMPTY_STRUCTURE)
    public void malformedIngredientKeepsOtherSlots(GameTestHelper context) {
        var saved = new VariableSizedContainer(5);
        saved.setItem(0, new ItemStack(Items.IRON_INGOT, 3));
        saved.setItem(1, new ItemStack(Items.GOLD_INGOT));
        saved.setItem(3, new ItemStack(Items.COPPER_INGOT, 2));
        saved.setItem(4, new ItemStack(Items.REDSTONE));
        saved.resize(4);

        var registries = context.getLevel().registryAccess();
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        saved.save(output);
        var tag = output.buildResult();
        tag.getListOrEmpty("Items").getCompoundOrEmpty(1).putString("id", "galacticraft-test:missing_item");

        var loaded = new VariableSizedContainer(1);
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
        context.assertTrue(loaded.getTargetSize() == 4 && loaded.getContainerSize() == 5,
                "The workbench should retain the target size and occupied overflow slot");
        context.assertTrue(loaded.getItem(0).is(Items.IRON_INGOT) && loaded.getItem(0).getCount() == 3,
                "The ingredient before the malformed slot should survive");
        context.assertTrue(loaded.getItem(1).isEmpty() && loaded.getItem(2).isEmpty(),
                "The malformed slot should become empty and the saved empty slot should keep its index");
        context.assertTrue(loaded.getItem(3).is(Items.COPPER_INGOT) && loaded.getItem(3).getCount() == 2
                && loaded.getItem(4).is(Items.REDSTONE), "Ingredients after the malformed slot should retain their indices");
        context.succeed();
    }
}
