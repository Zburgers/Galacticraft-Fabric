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

package dev.galacticraft.mod.content.block.entity.decoration;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCBlockEntityTypes;
import dev.galacticraft.mod.content.item.CannedFoodItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static dev.galacticraft.mod.content.item.GCItems.EMPTY_CAN;

public class CannedFoodBlockEntity extends BlockEntity {
    private final List<ItemStack> canContents = new ArrayList<>();

    public CannedFoodBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(GCBlockEntityTypes.CANNED_FOOD, blockPos, blockState);
    }

    public int getCanCount() {
        return canContents.size();
    }

    public List<ItemStack> getCanContents() {
        return canContents;
    }

    public void addCanItem(ItemStack stack) {
        if (this.canContents.size() < 8) {
            ItemStack copy = stack.copyWithCount(1);
            this.canContents.add(copy);

            setChanged();
            if (level != null) {
                BlockState state = getBlockState();
                level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
                level.setBlocksDirty(worldPosition, state, state);

                if (!level.isClientSide()) {
                    level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    public void dropStoredCans(Level level, BlockPos pos) {
        for (ItemStack stack : canContents) {
            if (CannedFoodItem.getSize(stack) > 0) {
                Block.popResource(level, pos, stack);
            } else {
                Block.popResource(level, pos, EMPTY_CAN.getDefaultInstance());
            }
        }
    }

    @Override
    public List<ItemStack> getRenderData() {
        return List.copyOf(this.getCanContents());
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.canContents.clear();
        input.listOrEmpty(Constant.Nbt.CAN_CONTENTS, ItemStack.CODEC).forEach(this.canContents::add);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(Constant.Nbt.CAN_COUNT, getCanCount());
        var storedContents = output.list(Constant.Nbt.CAN_CONTENTS, ItemStack.CODEC);
        for (ItemStack stack : this.canContents) {
            if (!stack.isEmpty()) {
                storedContents.add(stack);
            }
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        return this.saveCustomOnly(lookup);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel server) this.dropStoredCans(server, pos);
        super.preRemoveSideEffects(pos, state);
    }
}
