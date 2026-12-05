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

package dev.galacticraft.mod.data.tag;

import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.tag.GCFluidTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.FluidTags;

import java.util.concurrent.CompletableFuture;

public class GCFluidTagProvider extends FabricTagsProvider.FluidTagsProvider {
    public GCFluidTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider arg) {
        this.builder(GCFluidTags.OIL)
                .add(GCFluids.CRUDE_OIL.builtInRegistryHolder().key())
                .add(GCFluids.FLOWING_CRUDE_OIL.builtInRegistryHolder().key());
        this.builder(GCFluidTags.OIL_COMMON)
                .addTag(GCFluidTags.OIL);

        this.builder(GCFluidTags.FUEL)
                .add(GCFluids.FUEL.builtInRegistryHolder().key())
                .add(GCFluids.FLOWING_FUEL.builtInRegistryHolder().key());
        this.builder(GCFluidTags.FUEL_COMMON)
                .addTag(GCFluidTags.FUEL);

        this.builder(GCFluidTags.SULFURIC_ACID)
                .add(GCFluids.SULFURIC_ACID.builtInRegistryHolder().key())
                .add(GCFluids.FLOWING_SULFURIC_ACID.builtInRegistryHolder().key());
        this.builder(GCFluidTags.SULFURIC_ACID_COMMON)
                .addTag(GCFluidTags.SULFURIC_ACID);

        this.builder(GCFluidTags.LIQUID_OXYGEN)
                .add(GCFluids.LIQUID_OXYGEN.builtInRegistryHolder().key());
        this.builder(GCFluidTags.OXYGEN)
                .add(Gases.OXYGEN.builtInRegistryHolder().key());

        this.builder(GCFluidTags.NON_BREATHABLE)
                .addTag(GCFluidTags.OIL)
                .addTag(GCFluidTags.FUEL)
                .addTag(GCFluidTags.SULFURIC_ACID)
                .addOptionalTag(FluidTags.WATER);

        // Add fluids here so they can't be inserted into the Fluid Canister
        this.builder(GCFluidTags.FLUID_CANISTER_EXCLUSIONS)
                .add(Gases.OXYGEN.builtInRegistryHolder().key());
    }
}
