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

package dev.galacticraft.mod.world.inventory;

import dev.galacticraft.mod.Constant;
import net.minecraft.world.Container;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class GearInventory extends SimpleContainer {
    private final @Nullable Consumer<Container> changeListener;

    public GearInventory() {
        this(null);
    }

    public GearInventory(@Nullable Consumer<Container> changeListener) {
        super(12);
        this.changeListener = changeListener;
    }

    public void load(ValueInput input) {
        this.getItems().clear();
        for (ItemStackWithSlot entry : input.listOrEmpty(Constant.Nbt.GEAR_INV, ItemStackWithSlot.CODEC)) {
            if (entry.isValidInContainer(this.getContainerSize())) {
                this.getItems().set(entry.slot(), entry.stack());
            }
        }
        this.setChanged();
    }

    public void save(ValueOutput output) {
        var list = output.list(Constant.Nbt.GEAR_INV, ItemStackWithSlot.CODEC);
        for (int slot = 0; slot < this.getContainerSize(); slot++) {
            ItemStack stack = this.getItem(slot);
            if (!stack.isEmpty()) {
                list.add(new ItemStackWithSlot(slot, stack));
            }
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.changeListener != null) {
            this.changeListener.accept(this);
        }
    }
}
