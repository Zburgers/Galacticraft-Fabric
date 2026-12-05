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

import com.mojang.blaze3d.vertex.PoseStack;
import dev.galacticraft.mod.Constant;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class PetOxygenMaskRenderLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier TEXTURE = Constant.id(Constant.GearTexture.PET_GEAR);
    private final ModelPart mask;
    private final ModelPart pipe;
    private final ModelPart pipeSitting;

    public PetOxygenMaskRenderLayer(RenderLayerParent<S, M> context) {
        super(context);
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        if (context.getModel() instanceof WolfModel) {
            PartDefinition maskPart = partDefinition.addOrReplaceChild(Constant.ModelPartName.OXYGEN_MASK, CubeListBuilder.create(), PartPose.ZERO);
            maskPart.addOrReplaceChild(Constant.ModelPartName.REAL_OXYGEN_MASK, CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -6.0F, 8, 8, 8, new CubeDeformation(0.1F)), PartPose.ZERO);
            partDefinition.addOrReplaceChild(Constant.ModelPartName.OXYGEN_PIPE, CubeListBuilder.create().texOffs(48, 0).addBox(0.0F, -11.0F, 2.0F, 0, 9, 8, CubeDeformation.NONE), PartPose.ZERO);
            partDefinition.addOrReplaceChild(Constant.ModelPartName.OXYGEN_PIPE_SITTING, CubeListBuilder.create().texOffs(32, 0).addBox(0.0F, -11.0F, 2.0F, 0, 9, 8, CubeDeformation.NONE), PartPose.ZERO);
        } else {
            partDefinition.addOrReplaceChild(Constant.ModelPartName.OXYGEN_MASK, CubeListBuilder.create().texOffs(0, 18).addBox(-3.5F, -4.0F, -4.9F, 7, 7, 7, CubeDeformation.NONE), PartPose.ZERO);
            partDefinition.addOrReplaceChild(Constant.ModelPartName.OXYGEN_PIPE, CubeListBuilder.create().texOffs(48, 18).addBox(0.0F, 0.0F, -3.0F, 0, 6, 8, CubeDeformation.NONE), PartPose.ZERO);
            partDefinition.addOrReplaceChild(Constant.ModelPartName.OXYGEN_PIPE_SITTING, CubeListBuilder.create().texOffs(32, 18).addBox(0.0F, 0.0F, -3.0F, 0, 6, 8, CubeDeformation.NONE), PartPose.ZERO);
        }

        ModelPart root = LayerDefinition.create(meshDefinition, 64, 32).bakeRoot();
        this.mask = root.getChild(Constant.ModelPartName.OXYGEN_MASK);
        this.pipe = root.getChild(Constant.ModelPartName.OXYGEN_PIPE);
        this.pipeSitting = root.getChild(Constant.ModelPartName.OXYGEN_PIPE_SITTING);
    }

    @Override
    public void submit(PoseStack matrices, SubmitNodeCollector collector, int light, S state, float headYaw, float headPitch) {
        OxygenGearRenderState gear = OxygenGearRenderState.get(state);
        ModelPart root = this.getParentModel().root();
        RenderType type = RenderTypes.entityCutout(TEXTURE);
        if (gear.mask()) {
            ModelPart head = root.getChild(PartNames.HEAD);
            matrices.pushPose();
            if (state.isBaby) matrices.scale(0.75F, 0.75F, 0.75F);
            head.translateAndRotate(matrices);
            if (head.hasChild("real_head")) head.getChild("real_head").translateAndRotate(matrices);
            collector.submitModelPart(this.mask, matrices, type, light, OverlayTexture.NO_OVERLAY, null);
            matrices.popPose();
        }
        if (gear.gear()) {
            boolean sitting = state instanceof CatRenderState cat ? cat.isSitting : state instanceof WolfRenderState wolf && wolf.isSitting;
            ModelPart body = root.getChild(PartNames.BODY);
            matrices.pushPose();
            if (state.isBaby) {
                body.translateAndRotate(matrices);
                matrices.scale(0.65F, 0.65F, 0.65F);
                collector.submitModelPart(sitting ? this.pipeSitting : this.pipe, matrices, type, light,
                        OverlayTexture.NO_OVERLAY, null);
            } else {
                OxygenGearModelPart.submit(collector, matrices, type, light, body, sitting ? this.pipeSitting : this.pipe);
            }
            matrices.popPose();
        }
    }
}
