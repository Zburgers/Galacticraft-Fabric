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

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class GCRecipeRunner extends FabricRecipeProvider {
    private final String name;
    private final ProviderFactory factory;

    public GCRecipeRunner(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookup, String name,
                          BiFunction<HolderLookup.Provider, RecipeOutput, RecipeProvider> factory) {
        this(output, lookup, name, (registries, recipes, conditional) -> factory.apply(registries, recipes));
    }

    public GCRecipeRunner(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookup, String name,
                          ProviderFactory factory) {
        super(output, lookup);
        this.name = name;
        this.factory = factory;
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider lookup, RecipeOutput output) {
        return this.factory.create(lookup, output, condition -> this.withConditions(output, condition));
    }

    @FunctionalInterface
    public interface ProviderFactory {
        RecipeProvider create(HolderLookup.Provider lookup, RecipeOutput output,
                              Function<ResourceCondition, RecipeOutput> conditionalOutput);
    }

    @Override
    public String getName() {
        return this.name + " Recipes";
    }
}
