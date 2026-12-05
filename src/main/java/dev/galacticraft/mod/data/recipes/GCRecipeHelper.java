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

package dev.galacticraft.mod.data.recipes;

import dev.galacticraft.mod.api.data.recipe.GCShapelessRecipeBuilder;
import dev.galacticraft.mod.content.GCRegistry;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;


public final class GCRecipeHelper {
    public static void dyeColoring(RecipeOutput output, RecipeCategory category, GCRegistry.ColorSet<? extends Item> set, boolean emiDefaultRecipe) {
        Item base = set.get(DyeColor.WHITE);
        for (DyeColor color : DyeColor.values()) {
            if (color == DyeColor.WHITE) continue;
            Item dye = Items.DYE.pick(color);
            GCShapelessRecipeBuilder.crafting(category, set.get(color))
                    .requires(base)
                    .requires(dye)
                    .unlockedBy(RecipeProvider.getHasName(dye), InventoryChangeTrigger.TriggerInstance.hasItems(base))
                    .emiDefaultRecipe(emiDefaultRecipe)
                    .save(output);
        }
    }

    public static void dyeColoring(RecipeOutput output, RecipeCategory category, Item base, GCRegistry.ColorSet<? extends Item> set, boolean emiDefaultRecipe) {
        for (DyeColor color : DyeColor.values()) {
            Item dye = Items.DYE.pick(color);
            GCShapelessRecipeBuilder.crafting(category, set.get(color))
                    .requires(base)
                    .requires(dye)
                    .unlockedBy(RecipeProvider.getHasName(dye), InventoryChangeTrigger.TriggerInstance.hasItems(base))
                    .emiDefaultRecipe(emiDefaultRecipe)
                    .save(output);
        }
    }
}
