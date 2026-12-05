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

import dev.galacticraft.machinelib.api.block.entity.RecipeMachineBlockEntity;
import dev.galacticraft.machinelib.api.gametest.MachineTestDefinition;
import dev.galacticraft.machinelib.api.gametest.RecipeGameTest;
import dev.galacticraft.machinelib.api.gametest.annotation.TestSuite;
import dev.galacticraft.machinelib.api.gametest.recipe.IngredientSupplier;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

abstract class GalacticraftRecipeGameTest<I extends RecipeInput, R extends Recipe<I>, M extends RecipeMachineBlockEntity<I, R>>
        extends RecipeGameTest<I, R, M> {
    protected GalacticraftRecipeGameTest(Block block, List<IngredientSupplier<I, R, M>> conditions,
                                         int outputSlot, int recipeRuntime) {
        super(block, conditions, outputSlot, recipeRuntime);
    }

    protected GalacticraftRecipeGameTest(Block block, List<IngredientSupplier<I, R, M>> conditions,
                                         int outputStart, int outputLength, int recipeRuntime) {
        super(block, conditions, outputStart, outputLength, recipeRuntime);
    }

    @Override
    protected MachineTestDefinition createTest(@Nullable String batch, @Nullable String group, String name,
                                               String structure, int ticks, int setupTicks, Consumer<GameTestHelper> test) {
        // MachineLib gives each recipe suite the same group, but 26.2 needs unique registry IDs.
        if ("recipe".equals(group)) {
            group = getClass().getAnnotation(TestSuite.class).value() + ".recipe";
        }
        return super.createTest(batch, group, name, structure, ticks, setupTicks, test);
    }
}
