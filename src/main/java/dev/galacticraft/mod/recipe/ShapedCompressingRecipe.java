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
import net.minecraft.core.HolderLookup;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ShapedCompressingRecipe implements CompressingRecipe {
    private final String group;
    private final ShapedRecipePattern pattern;
    private final ItemStackTemplate result;
    private final int time;

    public ShapedCompressingRecipe(String group, ShapedRecipePattern pattern, ItemStackTemplate result, int time) {
        this.group = group;
        this.pattern = pattern;
        this.result = result;
        this.time = time;
    }

    @Override
    public @NotNull RecipeSerializer<ShapedCompressingRecipe> getSerializer() {
        return GCRecipes.SHAPED_COMPRESSING_SERIALIZER;
    }

    @Override
    public @NotNull String group() {
        return this.group;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result.create();
    }

    public @NotNull List<Optional<Ingredient>> getIngredients() {
        return this.pattern.ingredients();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width >= this.pattern.width() && height >= this.pattern.height();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return this.pattern.matches(input);
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput craftingInput) {
        return this.result.create();
    }

    public int getWidth() {
        return this.pattern.width();
    }

    public int getHeight() {
        return this.pattern.height();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(this.pattern.ingredients());
    }

    @Override
    public int getTime() {
        return this.time;
    }

    public static class Serializer {
        public static final MapCodec<ShapedCompressingRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
                                ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
                                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                                Codec.INT.optionalFieldOf("time", 200).forGetter(recipe -> recipe.time)
                        )
                        .apply(instance, ShapedCompressingRecipe::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, ShapedCompressingRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                r -> r.group,
                ShapedRecipePattern.STREAM_CODEC,
                r -> r.pattern,
                ItemStackTemplate.STREAM_CODEC,
                r -> r.result,
                ByteBufCodecs.INT,
                r -> r.time,
                ShapedCompressingRecipe::new
        );


    }
}
