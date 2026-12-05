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

package dev.galacticraft.mod.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.entity.LanderModel;
import dev.galacticraft.mod.client.render.entity.model.GCEntityModelLayer;
import dev.galacticraft.mod.content.entity.vehicle.LanderEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class LanderEntityRenderer extends EntityRenderer<LanderEntity, LanderEntityRenderer.State> {
    public static final Identifier TEXTURE = Constant.id(Constant.EntityTexture.LANDER);
    protected final LanderModel model;

    public LanderEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2F;
        this.model = new LanderModel(context.bakeLayer(GCEntityModelLayer.LANDER));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LanderEntity lander, State state, float partialTicks) {
        super.extractRenderState(lander, state, partialTicks);
        state.pitch = lander.getViewXRot(partialTicks);
        state.yaw = lander.getViewYRot(partialTicks);
        float hurtTime = lander.getHurtTime() - partialTicks;
        float damage = Math.max(lander.getDamage() - partialTicks, 0.0F);
        state.damageTilt = hurtTime > 0.0F ? Mth.sin(hurtTime) * 0.2F * hurtTime * damage / 25.0F : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(180));
        poseStack.translate(0, -1.5, 0);
        poseStack.mulPose(Axis.XP.rotationDegrees(state.damageTilt));
        poseStack.mulPose(Axis.YN.rotationDegrees(180.0F - state.yaw));
        poseStack.mulPose(Axis.ZN.rotationDegrees(state.pitch));
        collector.submitModel(this.model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    public static final class State extends EntityRenderState {
        float pitch;
        float yaw;
        float damageTilt;
    }
}
