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

package dev.galacticraft.mod.compat.rei.common.display;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.compat.rei.common.GalacticraftREIServerPlugin;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ElectricArcFurnaceDisplay extends BasicDisplay {
    public static final DisplaySerializer<ElectricArcFurnaceDisplay> SERIALIZER = REIDisplayCodecs.serializer(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    REIDisplayCodecs.INGREDIENTS.fieldOf("inputs").forGetter(ElectricArcFurnaceDisplay::getInputEntries),
                    REIDisplayCodecs.INGREDIENTS.fieldOf("outputs").forGetter(ElectricArcFurnaceDisplay::getOutputEntries),
                    Identifier.CODEC.optionalFieldOf("recipe").forGetter(ElectricArcFurnaceDisplay::getDisplayLocation),
                    Codec.INT.fieldOf("processing_time").forGetter(ElectricArcFurnaceDisplay::getProcessingTime),
                    Codec.FLOAT.fieldOf("xp").forGetter(ElectricArcFurnaceDisplay::getXp)
            ).apply(instance, ElectricArcFurnaceDisplay::new)));

    @Override
    public DisplaySerializer<ElectricArcFurnaceDisplay> getSerializer() {
        return SERIALIZER;
    }

    private final int processingTime;
    private final float xp;

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    protected ElectricArcFurnaceDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs, Optional<Identifier> location, int processingTime, float xp) {
        super(inputs, outputs, location);
        this.processingTime = processingTime;
        this.xp = xp;
    }

    @SuppressWarnings("UnstableApiUsage")
    public ElectricArcFurnaceDisplay(RecipeHolder<BlastingRecipe> recipe) {
        super(List.of(EntryIngredients.ofIngredient(recipe.value().input())), Collections.singletonList(EntryIngredients.of(recipe.value().assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(net.minecraft.world.item.ItemStack.EMPTY)))), Optional.of(recipe.id().identifier()));
        this.processingTime = (int) (recipe.value().cookingTime() / 1.5F);
        this.xp = recipe.value().experience();
    }

    public int getProcessingTime() {
        return this.processingTime;
    }

    public float getXp() {
        return this.xp;
    }

    @Override
    public CategoryIdentifier<? extends ElectricArcFurnaceDisplay> getCategoryIdentifier() {
        return GalacticraftREIServerPlugin.ELECTRIC_BLASTING;
    }

}