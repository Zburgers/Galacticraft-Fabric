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
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record ShapelessCompressingRecipe(String group,
                                         ItemStackTemplate result,
                                         List<Ingredient> ingredients, int time) implements CompressingRecipe {

    @Override
    public @NotNull RecipeSerializer<ShapelessCompressingRecipe> getSerializer() {
        return GCRecipes.SHAPELESS_COMPRESSING_SERIALIZER;
    }

    @Override
    public @NotNull String group() {
        return this.group;
    }

    public @NotNull List<Ingredient> getIngredients() {
        return this.ingredients;
    }

    @Override
    public boolean matches(CraftingInput inv, Level world) {
        return inv.ingredientCount() == this.ingredients.size() && inv.stackedContents().canCraft(this, null);
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredients);
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput input) {
        return this.result.create();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= this.ingredients.size();
    }

    public @NotNull ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result.create();
    }

    public static class Serializer {
        public static final MapCodec<ShapelessCompressingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(ShapelessCompressingRecipe::group),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                Ingredient.CODEC.listOf(1, 9)
                        .fieldOf("ingredients").forGetter(ShapelessCompressingRecipe::ingredients),
                Codec.INT.optionalFieldOf("time", 200).forGetter(ShapelessCompressingRecipe::time)
        ).apply(instance, ShapelessCompressingRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessCompressingRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ShapelessCompressingRecipe::group,
                ItemStackTemplate.STREAM_CODEC, ShapelessCompressingRecipe::result,
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(9)), ShapelessCompressingRecipe::ingredients,
                ByteBufCodecs.INT, ShapelessCompressingRecipe::time,
                ShapelessCompressingRecipe::new
        );
    }

    @Override
    public int getTime() {
        return this.time;
    }
}
