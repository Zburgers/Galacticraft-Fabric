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

package dev.galacticraft.mod.api.data.recipe;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.data.EmiDefaultRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class GCRecipeBuilder<T extends GCRecipeBuilder<T>> implements RecipeBuilder {
    protected final String prefix;
    @Nullable
    protected final RecipeCategory category;
    protected final Item result;
    protected final int count;
    protected final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    @Nullable
    protected String group = "";
    protected boolean emiDefaultRecipe = false;

    protected GCRecipeBuilder(String prefix, RecipeCategory category, ItemLike result, int count) {
        this.prefix = prefix;
        this.category = category;
        this.result = result.asItem();
        this.count = count;
    }

    @Override
    public T unlockedBy(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return (T) this;
    }

    @Override
    public T group(@Nullable String group) {
        this.group = group;
        return (T) this;
    }

    public T emiDefaultRecipe(boolean emiDefaultRecipe) {
        this.emiDefaultRecipe = emiDefaultRecipe;
        return (T) this;
    }

    public Item getResult() {
        return this.result;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(this.result));
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        this.save(output, id.identifier());
    }

    public void save(RecipeOutput output, Identifier id) {
        ResourceKey<Recipe<?>> recipeId = ResourceKey.create(Registries.RECIPE, id.withPrefix(this.prefix));
        Advancement.Builder builder = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
                .rewards(AdvancementRewards.Builder.recipe(recipeId))
                .requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(builder::addCriterion);
        String advancementPath = this.category == null ? "recipes/" : "recipes/" + this.category.getFolderName() + "/";
        output.accept(recipeId, createRecipe(id), builder.build(id.withPrefix(advancementPath)));

        if (this.emiDefaultRecipe) {
            EmiDefaultRecipeProvider.add(recipeId.identifier());
        }
    }

    @Override
    public void save(RecipeOutput output, String path) {
        this.save(output, Constant.id(path));
    }

    public abstract Recipe<?> createRecipe(Identifier id);
}
