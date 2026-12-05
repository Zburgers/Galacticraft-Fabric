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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.galacticraft.impl.internal.accessor.ChunkOxygenAccessor;
import dev.galacticraft.impl.internal.accessor.ChunkOxygenSyncer;
import dev.galacticraft.impl.internal.accessor.ChunkSectionOxygenAccessor;
import dev.galacticraft.impl.network.s2c.OxygenUpdatePayload;
import dev.galacticraft.mod.events.GCEventHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.server.level.ServerLevel;
import dev.galacticraft.impl.internal.accessor.OxygenChunkBroadcast;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.BitSet;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin extends ChunkAccess implements ChunkOxygenAccessor, ChunkOxygenSyncer {
    @Shadow
    @Final
    Level level;
    private final @Unique BitSet dirtySections = new BitSet();

    private LevelChunkMixin(ChunkPos pos, UpgradeData upgradeData, LevelHeightAccessor heightLimitView, PalettedContainerFactory containers, long inhabitedTime, @Nullable LevelChunkSection[] sectionArrayInitializer, @Nullable BlendingData blendingData) {
        super(pos, upgradeData, heightLimitView, containers, inhabitedTime, sectionArrayInitializer, blendingData);
    }

    @Override
    public boolean galacticraft$isInverted(int x, int y, int z) {
        return ((ChunkSectionOxygenAccessor) this.sections[this.getSectionIndex(y)]).galacticraft$isInverted(x, y & 15, z);
    }

    @Override
    public void galacticraft$setInverted(int x, int y, int z, boolean inverted) {
        int section = this.getSectionIndex(y);
        var accessor = (ChunkSectionOxygenAccessor) this.sections[section];
        if (inverted != accessor.galacticraft$isInverted(x, y & 15, z)) {
            accessor.galacticraft$setInverted(x, y & 15, z, inverted);
            if (this.level instanceof ServerLevel serverLevel) {
                this.markUnsaved();
                if (this.dirtySections.isEmpty()) {
                    ((OxygenChunkBroadcast) serverLevel.getChunkSource()).galacticraft$queueOxygenBroadcast(this.getPos());
                }
                this.dirtySections.set(section);
            }
        }
    }

    @Override
    public @Nullable OxygenUpdatePayload.OxygenData[] galacticraft$syncOxygenPacketsToClient() {
        if (this.dirtySections.isEmpty()) {
            return null;
        }
        OxygenUpdatePayload.OxygenData[] data = new OxygenUpdatePayload.OxygenData[this.dirtySections.cardinality()];
        int index = 0;
        for (int section = this.dirtySections.nextSetBit(0); section >= 0; section = this.dirtySections.nextSetBit(section + 1)) {
            BitSet bits = ((ChunkSectionOxygenAccessor) this.sections[section]).galacticraft$getBits();
            data[index++] = new OxygenUpdatePayload.OxygenData(section, bits == null ? new BitSet() : (BitSet) bits.clone());
        }
        this.dirtySections.clear();
        return data;
    }

    @Override
    public void galacticraft$readOxygenUpdate(@NotNull OxygenUpdatePayload.OxygenData[] buf) {
        for (OxygenUpdatePayload.@NotNull OxygenData oxygenData : buf) {
            if (oxygenData.section() >= 0 && oxygenData.section() < this.sections.length) {
                ((ChunkSectionOxygenAccessor) this.sections[oxygenData.section()]).galacticraft$setBits(oxygenData.data());
            }
        }
    }

    @Inject(method = "setBlockState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;", ordinal = 0))
    private void resetAirOnBlockChange(BlockPos pos, BlockState blockState, int flags, CallbackInfoReturnable<BlockState> cir) {
        // TODO: Better system for checking whether the oxygen should be reset
        if (blockState.isSolidRender()) {
            this.galacticraft$setInverted(pos.getX() & 15, pos.getY(), pos.getZ() & 15, false);
        }
    }

    @WrapOperation(method = "setBlockState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;onPlace(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V", ordinal = 0))
    private void extinguishFire(BlockState newState, Level level, BlockPos pos, BlockState oldState, boolean bl, Operation<Void> original) {
        if (level.isBreathable(pos) || !GCEventHandlers.extinguishBlock(level, pos, newState)) {
            original.call(newState, level, pos, oldState, bl);
        }
    }
}
