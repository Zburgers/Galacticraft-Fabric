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

package dev.galacticraft.mod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.galacticraft.mod.tag.GCItemTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class FabricationRecipe implements Recipe<RecipeInput> {
    public static final TagKey<Item> DIAMOND_SLOT_TAG = ConventionalItemTags.DIAMOND_GEMS;
    public static final TagKey<Item> SILICON_SLOT_1_TAG = GCItemTags.SILICONS;
    public static final TagKey<Item> SILICON_SLOT_2_TAG = GCItemTags.SILICONS;
    public static final TagKey<Item> REDSTONE_SLOT_TAG = ConventionalItemTags.REDSTONE_DUSTS;

    private final String group;
    private final ItemStackTemplate result;
    private final Ingredient inputIngredient;
    private final int time;

    public FabricationRecipe(String group, Ingredient ingredient, ItemStackTemplate result, int time) {
        this.group = group;
        this.inputIngredient = ingredient;
        this.result = result;
        this.time = time;
    }

    @Override
    public boolean matches(RecipeInput input, Level world) {
        return input.size() == 5
                && input.getItem(0).is(DIAMOND_SLOT_TAG)
                && input.getItem(1).is(SILICON_SLOT_1_TAG)
                && input.getItem(2).is(SILICON_SLOT_2_TAG)
                && input.getItem(3).is(REDSTONE_SLOT_TAG)
                && this.inputIngredient.test(input.getItem(4));
    }

    @Override
    public @NotNull ItemStack assemble(RecipeInput input) {
        return this.result.create();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height > 0;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result.create();
    }

    public List<Ingredient> getIngredients(HolderLookup.Provider registries) {
        var items = registries.lookupOrThrow(Registries.ITEM);
        return List.of(Ingredient.of(items.getOrThrow(DIAMOND_SLOT_TAG)),
                Ingredient.of(items.getOrThrow(SILICON_SLOT_1_TAG)),
                Ingredient.of(items.getOrThrow(SILICON_SLOT_2_TAG)),
                Ingredient.of(items.getOrThrow(REDSTONE_SLOT_TAG)),
                this.inputIngredient);
    }

    @Override
    public @NotNull RecipeType<FabricationRecipe> getType() {
        return GCRecipes.FABRICATION_TYPE;
    }

    @Override
    public @NotNull RecipeSerializer<FabricationRecipe> getSerializer() {
        return GCRecipes.FABRICATION_SERIALIZER;
    }

    @Override
    public @NotNull String group() {
        return this.group;
    }

    public int getProcessingTime() {
        return this.time;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class Serializer {

        public static final MapCodec<FabricationRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
                Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.inputIngredient),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                Codec.INT.optionalFieldOf("time", 300).forGetter(recipe -> recipe.time)
        ).apply(instance, FabricationRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, FabricationRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                r -> r.group,
                Ingredient.CONTENTS_STREAM_CODEC,
                r -> r.inputIngredient,
                ItemStackTemplate.STREAM_CODEC,
                r -> r.result,
                ByteBufCodecs.INT,
                r -> r.time,
                FabricationRecipe::new
        );


    }
}