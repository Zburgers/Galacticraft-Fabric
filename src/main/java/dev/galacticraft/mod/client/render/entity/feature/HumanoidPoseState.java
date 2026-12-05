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

import dev.galacticraft.mod.content.entity.vehicle.AdvancedVehicle;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.content.item.RocketItem;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

public record HumanoidPoseState(boolean lowGravity, boolean standingInRocket, boolean inVehicle,
                                boolean mainHandRocket, boolean offHandRocket, boolean cryoSleep) {
    public static final RenderStateDataKey<HumanoidPoseState> KEY = RenderStateDataKey.create();

    public static void extract(LivingEntity entity, LivingEntityRenderState state) {
        var celestial = entity.level().galacticraft$getCelestialBody();
        state.setData(KEY, new HumanoidPoseState(
                celestial != null && celestial.value().gravity() < 0.8,
                entity.getVehicle() instanceof RocketEntity, entity.getVehicle() instanceof AdvancedVehicle,
                entity.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof RocketItem,
                entity.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof RocketItem, entity.isInCryoSleep()));
    }
}
