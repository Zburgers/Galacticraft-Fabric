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

package dev.galacticraft.mod.client.render.entity.feature;

import dev.galacticraft.mod.accessor.ShoulderParrotGear;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

public record OxygenGearRenderState(boolean mask, boolean gear, String firstTank, String secondTank) {
    private static final RenderStateDataKey<OxygenGearRenderState> KEY = RenderStateDataKey.create();
    private static final RenderStateDataKey<Integer> LEFT_SHOULDER = RenderStateDataKey.create();
    private static final RenderStateDataKey<Integer> RIGHT_SHOULDER = RenderStateDataKey.create();
    private static final OxygenGearRenderState EMPTY = new OxygenGearRenderState(false, false, "", "");

    public static void extract(LivingEntity entity, LivingEntityRenderState state) {
        state.setData(KEY, new OxygenGearRenderState(
                entity.galacticraft$hasMask(), entity.galacticraft$hasGear(),
                entity.galacticraft$tankSize(0), entity.galacticraft$tankSize(1)));
        if (entity instanceof ShoulderParrotGear shoulder) {
            state.setData(LEFT_SHOULDER, shoulder.galacticraft$shoulderGear(true));
            state.setData(RIGHT_SHOULDER, shoulder.galacticraft$shoulderGear(false));
        }
    }

    public static void extractShoulder(LivingEntityRenderState player, ParrotRenderState parrot, boolean left) {
        int gear = player.getDataOrDefault(left ? LEFT_SHOULDER : RIGHT_SHOULDER, 0);
        parrot.setData(KEY, new OxygenGearRenderState((gear & 1) != 0, (gear & 2) != 0, ShoulderParrotGear.tankSize(gear), ""));
    }

    public static OxygenGearRenderState get(LivingEntityRenderState state) {
        return state.getDataOrDefault(KEY, EMPTY);
    }
}
