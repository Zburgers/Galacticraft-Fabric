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

import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.rocket.RocketData;
import dev.galacticraft.mod.recipe.RocketRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import java.util.Optional;

public class RocketRecipeBuilder extends GCRecipeBuilder<RocketRecipeBuilder> {
    private int bodyHeight;
    private Ingredient body, cone, engine, fins;
    private Optional<Ingredient> boosters = Optional.empty();
    private Optional<Ingredient> storage = Optional.empty();
    private RocketData rocketData;

    protected RocketRecipeBuilder(ItemLike result, int count) {
        super("rocket/", null, result, count);
    }

    public static RocketRecipeBuilder create(ItemLike result) {
        return new RocketRecipeBuilder(result, 1);
    }

    public RocketRecipeBuilder bodyHeight(int bodyHeight) {
        this.bodyHeight = bodyHeight;
        return this;
    }

    public RocketRecipeBuilder body(Ingredient body) {
        this.body = body;
        return this;
    }

    public RocketRecipeBuilder body(ItemLike body) {
        this.body = Ingredient.of(body);
        return this;
    }


    public RocketRecipeBuilder cone(Ingredient cone) {
        this.cone = cone;
        return this;
    }

    public RocketRecipeBuilder cone(ItemLike cone) {
        this.cone = Ingredient.of(cone);
        return this;
    }


    public RocketRecipeBuilder engine(Ingredient engine) {
        this.engine = engine;
        return this;
    }

    public RocketRecipeBuilder engine(ItemLike engine) {
        this.engine = Ingredient.of(engine);
        return this;
    }


    public RocketRecipeBuilder fins(Ingredient fins) {
        this.fins = fins;
        return this;
    }

    public RocketRecipeBuilder fins(ItemLike fins) {
        this.fins = Ingredient.of(fins);
        return this;
    }


    public RocketRecipeBuilder boosters(Ingredient boosters) {
        this.boosters = Optional.of(boosters);
        return this;
    }

    public RocketRecipeBuilder boosters(ItemLike boosters) {
        this.boosters = Optional.of(Ingredient.of(boosters));
        return this;
    }


    public RocketRecipeBuilder storage(Ingredient storage) {
        this.storage = Optional.of(storage);
        return this;
    }

    public RocketRecipeBuilder storage(ItemLike storage) {
        this.storage = Optional.of(Ingredient.of(storage));
        return this;
    }


    public RocketRecipeBuilder rocketData(RocketData rocketData) {
        this.rocketData = rocketData;
        return this;
    }

    @Override
    public Recipe<?> createRecipe(Identifier id) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }

        ItemStack result = new ItemStack(this.result, this.count);
        result.set(GCDataComponents.ROCKET_DATA, this.rocketData);
        return new RocketRecipe(this.group, ItemStackTemplate.fromNonEmptyStack(result), this.bodyHeight, this.body, this.cone, this.engine, this.fins, this.boosters, this.storage);
    }
}
