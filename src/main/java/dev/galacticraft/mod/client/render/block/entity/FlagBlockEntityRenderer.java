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
import dev.galacticraft.mod.client.render.entity.model.GCEntityModelLayer;
import dev.galacticraft.mod.content.block.entity.decoration.FlagBlockEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FlagBlockEntityRenderer implements BlockEntityRenderer<FlagBlockEntity, FlagBlockEntityRenderer.State> {
    private final FlagModel flag;
    private final SpriteGetter sprites;

    public FlagBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.flag = new FlagModel(context.bakeLayer(GCEntityModelLayer.FLAG).getChild("flag"));
        this.sprites = context.sprites();
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition flag = root.addOrReplaceChild("flag",
                CubeListBuilder.create().texOffs(0, 0).addBox(48.5F, 1.5F, -0.5F, 20, 40, 1),
                PartPose.rotation(0, 0, Mth.HALF_PI)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FlagBlockEntity flag, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(flag, state, partialTick, camera, breakProgress);
        Level level = flag.getLevel();
        BlockPos pos = flag.getBlockPos();
        state.sway = 0.0F;
        if (shouldSway(level, pos)) {
            float sway = (partialTick + Math.floorMod(pos.getX() * 7L + pos.getY() * 9L + pos.getZ() * 13L + level.getGameTime(), 100)) / 100;
            state.sway = 0.01F * Mth.cos(Mth.TWO_PI * sway) * Mth.PI;
        }
        state.yaw = flag.getYaw();
        state.color = flag.getBaseColor();
        state.patterns = flag.getPatterns();
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        submitFlag(this.flag, this.sprites, matrices, collector, state.lightCoords, OverlayTexture.NO_OVERLAY,
                state.yaw, state.sway, state.color, state.patterns, 0, state.breakProgress);
    }

    public static boolean shouldSway(@Nullable Level level, BlockPos pos) {
        return level != null && level.galacticraft$getCelestialBody() != null &&
                (level.galacticraft$getCelestialBody().value().atmosphere().pressure() >= 1f ||
                level.isBreathable(pos.getX(), pos.getY(), pos.getZ()));
    }

    public static void submitFlag(FlagModel flag, SpriteGetter sprites, PoseStack matrices, SubmitNodeCollector collector,
                                  int light, int overlay, float yaw, float sway, DyeColor color, BannerPatternLayers patterns,
                                  int outlineColor, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        matrices.pushPose();
        matrices.translate(0.5F, 0.0F, 0.5F);
        matrices.mulPose(Axis.YN.rotationDegrees(yaw));
        matrices.scale(2.0F / 3.0F, 2.0F / 3.0F, 2.0F / 3.0F);
        collector.submitModel(flag, sway, matrices, light, overlay, -1, Sheets.BANNER_BASE, sprites, outlineColor, breakProgress);
        BannerRenderer.submitPatterns(sprites, matrices, collector, light, overlay, flag, sway, true, color, patterns, breakProgress);
        matrices.popPose();
    }

    public static final class FlagModel extends Model<Float> {
        public FlagModel(ModelPart root) {
            super(root, RenderTypes::entitySolid);
        }

        @Override
        public void setupAnim(Float sway) {
            super.setupAnim(sway);
            this.root.xRot = sway;
        }
    }

    public static final class State extends BlockEntityRenderState {
        float sway;
        float yaw;
        DyeColor color;
        BannerPatternLayers patterns;
    }
}
