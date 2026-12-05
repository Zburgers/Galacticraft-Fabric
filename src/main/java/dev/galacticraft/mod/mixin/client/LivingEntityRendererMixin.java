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

package dev.galacticraft.mod.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.client.render.entity.feature.OxygenGearRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Unique
    private static float sleepDirectionToRotationCryo(Direction direction) {
        return switch (direction) {
            default -> 0.0F;
            case EAST -> 270.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
        };
    }

    @Unique
    private static final RenderStateDataKey<Direction> GALACTICRAFT_CRYO_DIRECTION = RenderStateDataKey.create();
    @Unique
    private static final RenderStateDataKey<Quaternionf> GALACTICRAFT_ROCKET_ROTATION = RenderStateDataKey.create();
    @Unique
    private static final RenderStateDataKey<double[]> GALACTICRAFT_ROCKET_SHAKE = RenderStateDataKey.create();

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void galacticraft$extract(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
        OxygenGearRenderState.extract(entity, state);
        dev.galacticraft.mod.client.render.entity.feature.HumanoidPoseState.extract(entity, state);
        if (entity.isInCryoSleep()) {
            state.setData(GALACTICRAFT_CRYO_DIRECTION, state.bedOrientation);
            state.pose = Pose.STANDING;
        }
        if (entity.getVehicle() instanceof RocketEntity rocket) {
            double amplitude = switch (rocket.getLaunchStage()) {
                case IGNITED -> 0.1D;
                case LAUNCHED -> 0.04D;
                default -> 0.0D;
            };
            if (Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                amplitude *= 0.5D;
            }
            if (amplitude > 0.0D && !Galacticraft.CONFIG.disableRocketShake()) {
                var random = entity.getRandom();
                state.setData(GALACTICRAFT_ROCKET_SHAKE, new double[] {
                        (random.nextDouble() - 0.5D) * amplitude, (random.nextDouble() - 0.5D) * amplitude });
            }
            float yaw = rocket.getViewYRot(tickDelta);
            Quaternionf rotation = new Quaternionf()
                    .rotateYXZ(-yaw * Mth.DEG_TO_RAD, rocket.getViewXRot(tickDelta) * Mth.DEG_TO_RAD, 0)
                    .mul(Axis.YP.rotationDegrees(yaw));
            state.setData(GALACTICRAFT_ROCKET_ROTATION, rotation);
        }
    }

    @Inject(method = "setupRotations", at = @At("HEAD"), cancellable = true)
    private void galacticraft$applyVehicleAndCryoTransforms(LivingEntityRenderState state, PoseStack pose, float bodyYaw, float scale, CallbackInfo ci) {
        Quaternionf rotation = state.getData(GALACTICRAFT_ROCKET_ROTATION);
        if (rotation != null) {
            double[] shake = state.getData(GALACTICRAFT_ROCKET_SHAKE);
            if (shake != null) pose.translate(shake[0], 0.0D, shake[1]);
            pose.rotateAround(rotation, 0.0F, 0.5F, 0.0F);
        }
        Direction cryoDirection = state.getData(GALACTICRAFT_CRYO_DIRECTION);
        if (cryoDirection != null) {
            pose.translate(0.0F, 0.82F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(sleepDirectionToRotationCryo(cryoDirection)));
            ci.cancel();
        }
    }
}
