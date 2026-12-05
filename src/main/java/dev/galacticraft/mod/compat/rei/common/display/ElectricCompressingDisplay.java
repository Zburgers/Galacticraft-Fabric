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
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.SimpleGridMenuDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public interface ElectricCompressingDisplay extends SimpleGridMenuDisplay {
    default @NotNull CategoryIdentifier<?> getCategoryIdentifier() {
        return GalacticraftREIServerPlugin.ELECTRIC_COMPRESSING;
    }

    default int getWidth() {
        return 3;
    }

    default int getHeight() {
        return 3;
    }

    default int getProcessingTime() {
        return (int) (200 / 1.5F);
    }

    boolean isShapeless();

    @Override
    default java.util.Optional<net.minecraft.resources.Identifier> getDisplayLocation() {
        return java.util.Optional.empty();
    }

    DisplaySerializer<ElectricCompressingDisplay> SERIALIZER = REIDisplayCodecs.serializer(
            com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(instance -> instance.group(
                    REIDisplayCodecs.INGREDIENTS.fieldOf("inputs").forGetter(ElectricCompressingDisplay::getInputEntries),
                    REIDisplayCodecs.INGREDIENTS.fieldOf("outputs").forGetter(ElectricCompressingDisplay::getOutputEntries),
                    com.mojang.serialization.Codec.INT.fieldOf("processing_time").forGetter(ElectricCompressingDisplay::getProcessingTime),
                    com.mojang.serialization.Codec.BOOL.fieldOf("shapeless").forGetter(ElectricCompressingDisplay::isShapeless)
            ).apply(instance, (inputs, outputs, time, shapeless) -> shapeless
                    ? new ElectricShapelessCompressingDisplay(inputs, outputs, time)
                    : new ElectricShapedCompressingDisplay(inputs, outputs, time))));

    @Override
    default DisplaySerializer<ElectricCompressingDisplay> getSerializer() {
        return SERIALIZER;
    }
}
