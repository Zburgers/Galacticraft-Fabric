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

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.galacticraft.mod.client.render.entity.feature.HumanoidPoseState;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftLeg;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart body;

    @ModifyExpressionValue(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;isPassenger:Z"))
    private boolean galacticraft$standInRocket(boolean passenger, HumanoidRenderState state) {
        HumanoidPoseState pose = state.getData(HumanoidPoseState.KEY);
        return passenger && (pose == null || !pose.standingInRocket());
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;mainArm:Lnet/minecraft/world/entity/HumanoidArm;", ordinal = 0))
    private void galacticraft$applyLowGravityWalk(HumanoidRenderState state, CallbackInfo ci) {
        HumanoidPoseState pose = state.getData(HumanoidPoseState.KEY);
        if (pose != null && pose.lowGravity()) {
            float armSwing = Mth.cos(state.walkAnimationPos * 0.1162F) * 2.0F * state.walkAnimationSpeed;
            float legSwing = Mth.cos(state.walkAnimationPos * 0.2324F) * 1.4F * state.walkAnimationSpeed;
            this.leftArm.xRot = armSwing;
            this.rightArm.xRot = -armSwing;
            this.leftLeg.xRot = -legSwing;
            this.rightLeg.xRot = legSwing;
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void galacticraft$applySpecialPoses(HumanoidRenderState state, CallbackInfo ci) {
        HumanoidPoseState pose = state.getData(HumanoidPoseState.KEY);
        if (pose == null) return;
        if (pose.mainHandRocket() || pose.offHandRocket()) {
            if (pose.inVehicle()) {
                float swing = Mth.cos(state.walkAnimationPos * (pose.lowGravity() ? 0.1162F : 0.6662F))
                        * state.walkAnimationSpeed * (pose.lowGravity() ? 2.0F : 1.0F);
                boolean rightHanded = state.mainArm == HumanoidArm.RIGHT;
                if (rightHanded ? pose.mainHandRocket() : pose.offHandRocket()) {
                    this.rightArm.setRotation(-swing, 0, 0);
                    AnimationUtils.bobModelPart(this.rightArm, state.ageInTicks, 1);
                }
                if (rightHanded ? pose.offHandRocket() : pose.mainHandRocket()) {
                    this.leftArm.setRotation(swing, 0, 0);
                    AnimationUtils.bobModelPart(this.leftArm, state.ageInTicks, -1);
                }
            } else {
                this.leftArm.setRotation(Mth.PI + 0.3F, 0, 0.1F * Mth.PI);
                this.rightArm.setRotation(Mth.PI + 0.3F, 0, -0.1F * Mth.PI);
            }
        }

        if (pose.cryoSleep()) {
            this.head.setRotation(Mth.PI / 8, 0, 0);
            this.body.resetPose();
            this.leftArm.resetPose();
            this.rightArm.resetPose();
            this.leftLeg.resetPose();
            this.rightLeg.resetPose();
        }
    }
}
