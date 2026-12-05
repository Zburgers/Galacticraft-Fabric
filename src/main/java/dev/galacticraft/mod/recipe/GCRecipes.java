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

import dev.galacticraft.mod.Constant;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;

public class GCRecipes {
    public static final RecipeType<FabricationRecipe> FABRICATION_TYPE = new GCRecipeType<>();
    private static final FlagRecipe FLAG = new FlagRecipe();
    private static final EmergencyKitRecipe EMERGENCY_KIT = new EmergencyKitRecipe();

    public static final RecipeType<CompressingRecipe> COMPRESSING_TYPE = new GCRecipeType<>();
    public static final RecipeType<RocketRecipe> ROCKET_TYPE = new GCRecipeType<>();

    public static final RecipeSerializer<FabricationRecipe> FABRICATION_SERIALIZER = new RecipeSerializer<>(FabricationRecipe.Serializer.CODEC, FabricationRecipe.Serializer.STREAM_CODEC);
    public static final RecipeSerializer<FlagRecipe> FLAG_SERIALIZER = new RecipeSerializer<>(MapCodec.unit(FLAG), StreamCodec.unit(FLAG));
    public static final RecipeSerializer<ShapelessCompressingRecipe> SHAPELESS_COMPRESSING_SERIALIZER = new RecipeSerializer<>(ShapelessCompressingRecipe.Serializer.CODEC, ShapelessCompressingRecipe.Serializer.STREAM_CODEC);
    public static final RecipeSerializer<ShapedCompressingRecipe> SHAPED_COMPRESSING_SERIALIZER = new RecipeSerializer<>(ShapedCompressingRecipe.Serializer.CODEC, ShapedCompressingRecipe.Serializer.STREAM_CODEC);
    public static final RecipeSerializer<RocketRecipe> ROCKET_SERIALIZER = new RecipeSerializer<>(RocketRecipe.Serializer.CODEC, RocketRecipe.Serializer.STREAM_CODEC);
    public static final RecipeSerializer<EmergencyKitRecipe> EMERGENCY_KIT_SERIALIZER = new RecipeSerializer<>(MapCodec.unit(EMERGENCY_KIT), StreamCodec.unit(EMERGENCY_KIT));

    public static void register() {
        for (RecipeSerializer<?> serializer : java.util.List.of(FABRICATION_SERIALIZER, SHAPELESS_COMPRESSING_SERIALIZER,
                SHAPED_COMPRESSING_SERIALIZER, ROCKET_SERIALIZER, EMERGENCY_KIT_SERIALIZER,
                net.minecraft.world.item.crafting.SmeltingRecipe.SERIALIZER, net.minecraft.world.item.crafting.BlastingRecipe.SERIALIZER)) {
            net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(serializer);
        }
        Registry.register(BuiltInRegistries.RECIPE_TYPE, Constant.id(Constant.Recipe.FABRICATION), FABRICATION_TYPE);
        Registry.register(BuiltInRegistries.RECIPE_TYPE, Constant.id(Constant.Recipe.COMPRESSING), COMPRESSING_TYPE);
        Registry.register(BuiltInRegistries.RECIPE_TYPE, Constant.id(Constant.Recipe.ROCKET), ROCKET_TYPE);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constant.id(Constant.Recipe.Serializer.FABRICATION), FABRICATION_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constant.id(Constant.Recipe.Serializer.FLAG), FLAG_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constant.id(Constant.Recipe.Serializer.COMPRESSING_SHAPELESS), SHAPELESS_COMPRESSING_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constant.id(Constant.Recipe.Serializer.COMPRESSING_SHAPED), SHAPED_COMPRESSING_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constant.id(Constant.Recipe.Serializer.ROCKET), ROCKET_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constant.id(Constant.Recipe.Serializer.EMERGENCY_KIT), EMERGENCY_KIT_SERIALIZER);
    }
}