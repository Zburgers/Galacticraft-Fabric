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

package dev.galacticraft.mod.compat.rei.common;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.recipe.GCRecipes;
import net.minecraft.world.item.crafting.RecipeType;
import dev.galacticraft.mod.compat.rei.client.filler.EmergencyKitRecipeFiller;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import dev.galacticraft.mod.recipe.FabricationRecipe;
import dev.galacticraft.mod.recipe.ShapedCompressingRecipe;
import dev.galacticraft.mod.recipe.ShapelessCompressingRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import dev.galacticraft.mod.recipe.RocketRecipe;
import dev.galacticraft.mod.compat.rei.common.display.DefaultFabricationDisplay;
import dev.galacticraft.mod.compat.rei.common.display.DefaultShapedCompressingDisplay;
import dev.galacticraft.mod.compat.rei.common.display.DefaultShapelessCompressingDisplay;
import dev.galacticraft.mod.compat.rei.common.display.ElectricShapedCompressingDisplay;
import dev.galacticraft.mod.compat.rei.common.display.ElectricShapelessCompressingDisplay;
import dev.galacticraft.mod.compat.rei.common.display.ElectricFurnaceDisplay;
import dev.galacticraft.mod.compat.rei.common.display.ElectricArcFurnaceDisplay;
import dev.galacticraft.mod.compat.rei.common.display.DefaultRocketDisplay;

import dev.galacticraft.mod.compat.rei.common.display.*;
import dev.galacticraft.mod.content.item.CannedFoodItem;
import dev.galacticraft.mod.content.item.GCItems;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import net.minecraft.world.item.ItemStack;

public class GalacticraftREIServerPlugin implements REICommonPlugin {
    public static final CategoryIdentifier<DefaultFabricationDisplay> FABRICATION = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.FABRICATION);
    public static final CategoryIdentifier<DefaultCompressingDisplay> COMPRESSING = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.COMPRESSING);
    public static final CategoryIdentifier<ElectricCompressingDisplay> ELECTRIC_COMPRESSING = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.ELECTRIC_COMPRESSING);
    public static final CategoryIdentifier<ElectricFurnaceDisplay> ELECTRIC_SMELTING = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.ELECTRIC_SMELTING);
    public static final CategoryIdentifier<ElectricArcFurnaceDisplay> ELECTRIC_BLASTING = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.ELECTRIC_BLASTING);
    public static final CategoryIdentifier<DefaultCanningDisplay> CANNING = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.CANNING);
//    public static final CategoryIdentifier<DefaultCompressingDisplay> COAL_GENERATOR_FUEL = CategoryIdentifier.of(Constant.MOD_ID, "plugins/coal_generator_fuel");
    public static final CategoryIdentifier<DefaultRocketDisplay> ROCKET = CategoryIdentifier.of(Constant.MOD_ID, "plugins/" + Constant.Recipe.ROCKET);

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(FABRICATION.getIdentifier(), DefaultFabricationDisplay.SERIALIZER);
        registry.register(COMPRESSING.getIdentifier(), DefaultCompressingDisplay.SERIALIZER);
        registry.register(ELECTRIC_COMPRESSING.getIdentifier(), ElectricCompressingDisplay.SERIALIZER);
        registry.register(ELECTRIC_SMELTING.getIdentifier(), ElectricFurnaceDisplay.SERIALIZER);
        registry.register(ELECTRIC_BLASTING.getIdentifier(), ElectricArcFurnaceDisplay.SERIALIZER);
        registry.register(CANNING.getIdentifier(), DefaultCanningDisplay.SERIALIZER);
        registry.register(ROCKET.getIdentifier(), DefaultRocketDisplay.SERIALIZER);
    }

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(FabricationRecipe.class).filterType(GCRecipes.FABRICATION_TYPE).fill(DefaultFabricationDisplay::new);
        registry.beginRecipeFiller(ShapedCompressingRecipe.class).filterType(GCRecipes.COMPRESSING_TYPE).fill(DefaultShapedCompressingDisplay::new);
        registry.beginRecipeFiller(ShapelessCompressingRecipe.class).filterType(GCRecipes.COMPRESSING_TYPE).fill(DefaultShapelessCompressingDisplay::new);
        registry.beginRecipeFiller(ShapedCompressingRecipe.class).filterType(GCRecipes.COMPRESSING_TYPE).fill(ElectricShapedCompressingDisplay::new);
        registry.beginRecipeFiller(ShapelessCompressingRecipe.class).filterType(GCRecipes.COMPRESSING_TYPE).fill(ElectricShapelessCompressingDisplay::new);
        registry.beginRecipeFiller(SmeltingRecipe.class).filterType(RecipeType.SMELTING).fill(ElectricFurnaceDisplay::new);
        registry.beginRecipeFiller(BlastingRecipe.class).filterType(RecipeType.BLASTING).fill(ElectricArcFurnaceDisplay::new);
        registry.beginRecipeFiller(RocketRecipe.class).filterType(GCRecipes.ROCKET_TYPE).fill(DefaultRocketDisplay::new);
        new EmergencyKitRecipeFiller().registerDisplays(registry);
    }

    @Override
    public void registerItemComparators(ItemComparatorRegistry registry) {
        registry.register((context, cannedFood) -> {
            long hash = 0;
            for (ItemStack stack : CannedFoodItem.getContents(cannedFood)) {
                hash = hash * 31 + ItemStack.hashItemAndComponents(stack);
            }
            return hash;
        }, GCItems.CANNED_FOOD);
    }
}
