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

package dev.galacticraft.mod.client.render.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.entity.model.GCEntityModelLayer;
import dev.galacticraft.mod.content.block.entity.machine.AbstractSolarPanelBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class SolarPanelBlockEntityRenderer implements BlockEntityRenderer<AbstractSolarPanelBlockEntity, SolarPanelBlockEntityRenderer.State> {
    private static final Identifier TEXTURE = Constant.id("textures/model/solar_panel.png");
    private final ModelPart panel;
    private final ModelPart pole;

    public SolarPanelBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(GCEntityModelLayer.SOLAR_PANEL);
        this.panel = root.getChild(Constant.ModelPartName.SOLAR_PANEL_PANEL);
        this.pole = root.getChild(Constant.ModelPartName.SOLAR_PANEL_POLE);
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_POLE, CubeListBuilder.create().texOffs(94, 50).addBox(-1.5F, 0.0F, -1.5F, 3, 24, 3, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition panel = partDefinition.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL, CubeListBuilder.create().texOffs(0, 0).addBox(-23F, -1F, -23F, 46, 1, 46, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_HORIZONTAL_1, CubeListBuilder.create().texOffs(0, 48).addBox(-24F, -2F, -23F, 1, 1, 46, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_HORIZONTAL_2, CubeListBuilder.create().texOffs(0, 48).addBox(-9F, -2F, -23F, 1, 1, 46, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_HORIZONTAL_3, CubeListBuilder.create().texOffs(0, 48).addBox(8F, -2F, -23F, 1, 1, 46, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_HORIZONTAL_4, CubeListBuilder.create().texOffs(0, 48).addBox(23F, -2F, -23F, 1, 1, 46, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_VERTICAL_1, CubeListBuilder.create().texOffs(94, 48).addBox(-24F, -2F, 23F, 48, 1, 1, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_VERTICAL_2, CubeListBuilder.create().texOffs(94, 48).addBox(-24F, -2F, -24F, 48, 1, 1, CubeDeformation.NONE), PartPose.ZERO);
        panel.addOrReplaceChild(Constant.ModelPartName.SOLAR_PANEL_PANEL_VERTICAL_3, CubeListBuilder.create().texOffs(94, 48).addBox(-24F, -2F, -0.5F, 48, 1, 1, CubeDeformation.NONE), PartPose.ZERO);
        return LayerDefinition.create(meshDefinition, 256, 128);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractSolarPanelBlockEntity blockEntity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, camera, breakProgress);
        if (blockEntity.getLevel() != null) {
            state.lightCoords = LightCoordsUtil.getLightCoords(blockEntity.getLevel(), state.blockPos.above(2));
        }
        state.tilt = blockEntity.getTilt(partialTick);
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        RenderType renderType = RenderTypes.entityCutout(TEXTURE);
        matrices.pushPose();
        matrices.translate(0.5F, 1.0F, 0.5F);
        collector.submitModelPart(this.pole, matrices, renderType, light, OverlayTexture.NO_OVERLAY, null);
        matrices.translate(0.0F, 1.5F, 0.0F);
        matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));
        matrices.mulPose(Axis.YP.rotationDegrees(-90.0F));
        matrices.mulPose(Axis.XP.rotation(state.tilt));
        collector.submitModelPart(this.panel, matrices, renderType, light, OverlayTexture.NO_OVERLAY, null);
        matrices.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        float tilt;
    }
}
