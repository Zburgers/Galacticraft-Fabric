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
import dev.galacticraft.mod.client.model.GCModel;
import dev.galacticraft.mod.client.model.GCModelLoader;
import dev.galacticraft.mod.client.model.GCModelState;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import dev.galacticraft.mod.content.entity.vehicle.Buggy;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BuggyRenderer extends EntityRenderer<Buggy, BuggyRenderer.State> {
    public static final Identifier MODEL = Constant.id("models/misc/buggy.json");
    public static final GCModelState MAIN_MODEL = new GCModelState("MainBody");
    public static final GCModelState RADAR_DISH = new GCModelState("RadarDish_Dish");
    public static final GCModelState WHEEL_LEFT_COVER = new GCModelState("Wheel_Left_Cover");
    public static final GCModelState WHEEL_RIGHT = new GCModelState("Wheel_Right");
    public static final GCModelState WHEEL_LEFT = new GCModelState("Wheel_Left");
    public static final GCModelState WHEEL_RIGHT_COVER = new GCModelState("Wheel_Right_Cover");
    public static final GCModelState CARGO_LEFT = new GCModelState("CargoLeft");
    public static final GCModelState CARGO_MID = new GCModelState("CargoMid");
    public static final GCModelState CARGO_RIGHT = new GCModelState("CargoRight");

    public BuggyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Buggy buggy, State state, float partialTick) {
        super.extractRenderState(buggy, state, partialTick);
        state.pitch = Mth.lerp(partialTick, buggy.xRotO, buggy.getXRot());
        state.yaw = buggy.getViewYRot(partialTick);
        state.wheelRotation = buggy.wheelRotationX;
        state.steering = buggy.wheelRotationZ;
        state.radarTime = state.ageInTicks + buggy.getId() * 10000.0F;
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        GCModel model = GCModelLoader.INSTANCE.getModel(MODEL);
        int light = state.lightCoords;
        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - state.yaw));
        matrices.mulPose(Axis.ZP.rotationDegrees(-state.pitch));
        matrices.scale(0.41F, 0.41F, 0.41F);

        // Front wheels
        matrices.pushPose();
        float dZ = -2.727F;
        float dY = 0.976F;
        float dX = 1.25F;
        float rotation = state.wheelRotation;
        matrices.translate(dX, dY, dZ);
        matrices.mulPose(Axis.YP.rotationDegrees(state.steering));
        model.submit(matrices, WHEEL_RIGHT_COVER, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.mulPose(Axis.XP.rotationDegrees(rotation));
        model.submit(matrices, WHEEL_RIGHT, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.popPose();

        matrices.pushPose();
        matrices.translate(-dX, dY, dZ);
        matrices.mulPose(Axis.YP.rotationDegrees(state.steering));
        model.submit(matrices, WHEEL_LEFT_COVER, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.mulPose(Axis.XP.rotationDegrees(rotation));
        model.submit(matrices, WHEEL_LEFT, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.popPose();

        // Back wheels
        matrices.pushPose();
        dX = 1.9F;
        dZ = -dZ;
        matrices.translate(dX, dY, dZ);
        matrices.mulPose(Axis.YP.rotationDegrees(-state.steering));
        matrices.mulPose(Axis.XP.rotationDegrees(rotation));
        model.submit(matrices, WHEEL_RIGHT, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.popPose();

        matrices.pushPose();
        matrices.translate(-dX, dY, dZ);
        matrices.mulPose(Axis.YP.rotationDegrees(-state.steering));
        matrices.mulPose(Axis.XP.rotationDegrees(rotation));
        model.submit(matrices, WHEEL_LEFT, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.popPose();

        model.submit(matrices, MAIN_MODEL, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);

        // Radar Dish
        matrices.pushPose();
        matrices.translate(-1.178F, 4.1F, -2.397F);
        float ticks = state.radarTime;
        matrices.mulPose(Axis.XP.rotationDegrees(Mth.sin(ticks * 0.05F) * 50.0F));
        matrices.mulPose(Axis.ZP.rotationDegrees(Mth.cos(ticks * 0.1F) * 50.0F));
        model.submit(matrices, RADAR_DISH, collector, GCRenderTypes.OBJ, light, OverlayTexture.NO_OVERLAY, -1);
        matrices.popPose();

        matrices.popPose();
    }

    public static final class State extends EntityRenderState {
        float pitch;
        float yaw;
        float wheelRotation;
        float steering;
        float radarTime;
    }
}
