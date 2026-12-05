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

package dev.galacticraft.mod.accessor;

import dev.galacticraft.mod.Constant;
import net.minecraft.nbt.CompoundTag;

public interface ShoulderParrotGear {
    int galacticraft$shoulderGear(boolean left);
    void galacticraft$setShoulderGear(boolean left, int gear);

    static int encode(CompoundTag tag) {
        int tank = switch (tag.getStringOr(Constant.Nbt.OXYGEN_TANK_1, "")) {
            case Constant.Item.SMALL_OXYGEN_TANK -> 1;
            case Constant.Item.MEDIUM_OXYGEN_TANK -> 2;
            case Constant.Item.LARGE_OXYGEN_TANK -> 3;
            case Constant.Item.INFINITE_OXYGEN_TANK -> 4;
            default -> 0;
        };
        return (tank << 2) | (tag.getBooleanOr(Constant.Nbt.HAS_GEAR, false) ? 2 : 0) | (tag.getBooleanOr(Constant.Nbt.HAS_MASK, false) ? 1 : 0);
    }

    static String tankSize(int gear) {
        return switch (gear >>> 2) {
            case 1 -> Constant.Item.SMALL_OXYGEN_TANK;
            case 2 -> Constant.Item.MEDIUM_OXYGEN_TANK;
            case 3 -> Constant.Item.LARGE_OXYGEN_TANK;
            case 4 -> Constant.Item.INFINITE_OXYGEN_TANK;
            default -> "";
        };
    }
}
