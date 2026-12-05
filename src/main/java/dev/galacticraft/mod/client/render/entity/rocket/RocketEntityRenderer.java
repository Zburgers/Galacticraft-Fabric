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

package dev.galacticraft.mod.client.render.entity.rocket;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.api.rocket.RocketData;
import dev.galacticraft.mod.client.render.rocket.GalacticraftRocketPartRenderers;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class RocketEntityRenderer extends EntityRenderer<RocketEntity, RocketEntityRenderer.State> {
    public RocketEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RocketEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.data = entity.getRocketData();
        double amplitude = switch (entity.getLaunchStage()) {
            case IGNITED -> 0.1D;
            case LAUNCHED -> 0.04D;
            default -> 0.0D;
        };
        if (Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            amplitude *= 0.5D;
        }
        if (amplitude > 0.0D && !Galacticraft.CONFIG.disableRocketShake()) {
            state.shakeX = (entity.getRandom().nextDouble() - 0.5D) * amplitude;
            state.shakeZ = (entity.getRandom().nextDouble() - 0.5D) * amplitude;
        }

        state.rotation.rotationYXZ(-entity.getViewYRot(partialTick) * Mth.DEG_TO_RAD,
                entity.getViewXRot(partialTick) * Mth.DEG_TO_RAD, 0.0F);
        state.rotation.mul(Axis.YN.rotationDegrees(180.0F + entity.getViewZRot(partialTick)));
        float wobbleTicks = entity.getHurtTime() - partialTick;
        float wobbleStrength = Math.max(entity.getDamage() - partialTick, 0.0F);
        state.wobble = wobbleTicks > 0.0F ? Mth.sin(wobbleTicks) * wobbleTicks * wobbleStrength / 10.0F * entity.getHurtDir() : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, matrices, collector, camera);
        matrices.pushPose();
        matrices.translate(state.shakeX, 0.0D, state.shakeZ);
        matrices.rotateAround(state.rotation, 0.0F, 1.6F, 0.0F);
        matrices.mulPose(Axis.XP.rotationDegrees(state.wobble));
        matrices.translate(0.0F, 0.4375F, 0.0F);
        GalacticraftRocketPartRenderers.submit(matrices, state.data, collector, state.lightCoords, OverlayTexture.NO_OVERLAY);
        matrices.popPose();
    }

    @Override
    public boolean shouldRender(RocketEntity entity, Frustum visibleRegion, double cameraX, double cameraY, double cameraZ) {
        return true; //maybe fix this later
    }

    public static final class State extends EntityRenderState {
        RocketData data;
        double shakeX;
        double shakeZ;
        final Quaternionf rotation = new Quaternionf();
        float wobble;
    }
}
