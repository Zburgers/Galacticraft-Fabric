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

package dev.galacticraft.impl.internal.mixin.oxygen;

import dev.galacticraft.impl.internal.accessor.ChunkSectionOxygenAccessor;
import dev.galacticraft.mod.Constant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;

@Mixin(SerializableChunkData.class)
public abstract class ChunkSerializerMixin {
    @Inject(method = "write", at = @At("RETURN"))
    private void galacticraft$serializeOxygen(CallbackInfoReturnable<CompoundTag> cir) {
        SerializableChunkData snapshot = (SerializableChunkData) (Object) this;
        Map<Integer, byte[]> oxygenBySection = new HashMap<>();
        for (var section : snapshot.sectionData()) {
            if (section.chunkSection() instanceof ChunkSectionOxygenAccessor accessor && !accessor.galacticraft$isEmpty()) {
                oxygenBySection.put(section.y(), accessor.galacticraft$getBits().toByteArray());
            }
        }
        for (Tag tag : cir.getReturnValue().getListOrEmpty("sections")) {
            if (tag instanceof CompoundTag section && section.getByte("Y").isPresent()) {
                byte[] oxygen = oxygenBySection.get((int) section.getByteOr("Y", (byte) 0));
                if (oxygen != null) {
                    CompoundTag nbt = new CompoundTag();
                    nbt.putByteArray(Constant.Nbt.OXYGEN, oxygen);
                    section.put(Constant.Nbt.GC_API, nbt);
                }
            }
        }
    }

    @Inject(method = "parse", at = @At("RETURN"))
    private static void galacticraft$deserializeOxygen(LevelHeightAccessor height, PalettedContainerFactory containers,
                                                       CompoundTag chunkData, CallbackInfoReturnable<SerializableChunkData> cir) {
        SerializableChunkData snapshot = cir.getReturnValue();
        if (snapshot == null) {
            return;
        }
        Map<Integer, BitSet> oxygenBySection = new HashMap<>();
        for (Tag tag : chunkData.getListOrEmpty("sections")) {
            if (tag instanceof CompoundTag section && section.getByte("Y").isPresent()) {
                section.getCompoundOrEmpty(Constant.Nbt.GC_API).getByteArray(Constant.Nbt.OXYGEN)
                        .filter(bytes -> bytes.length > 0 && bytes.length <= 512)
                        .ifPresent(bytes -> oxygenBySection.put((int) section.getByteOr("Y", (byte) 0), BitSet.valueOf(bytes)));
            }
        }
        for (var section : snapshot.sectionData()) {
            if (section.chunkSection() instanceof ChunkSectionOxygenAccessor accessor) {
                accessor.galacticraft$setBits(oxygenBySection.get(section.y()));
            }
        }
    }
}
