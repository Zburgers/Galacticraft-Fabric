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
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class OxygenTanksRenderLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier TEXTURE = Constant.id(Constant.GearTexture.OXYGEN_TANKS);
    private final ModelPart tanks;
    private final boolean spider;

    public OxygenTanksRenderLayer(RenderLayerParent<S, M> context) {
        super(context);
        float x = 0.0F;
        float y = context.getModel() instanceof EndermanModel ? 2.0F : 1.0F;
        float z = context.getModel() instanceof IllagerModel || context.getModel() instanceof WitchModel ? 3.01F : 2.01F;
        this.spider = context.getModel() instanceof SpiderModel;
        if (this.spider) {
            y = -5.0F;
            z = 4.01F;
        }

        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild(Constant.Item.SMALL_OXYGEN_TANK, CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, 4, 8, 4, CubeDeformation.NONE), PartPose.ZERO);
        partDefinition.addOrReplaceChild(Constant.Item.MEDIUM_OXYGEN_TANK, CubeListBuilder.create().texOffs(16, 0).addBox(x, y, z, 4, 8, 4, CubeDeformation.NONE), PartPose.ZERO);
        partDefinition.addOrReplaceChild(Constant.Item.LARGE_OXYGEN_TANK, CubeListBuilder.create().texOffs(0, 16).addBox(x, y, z, 4, 8, 4, CubeDeformation.NONE), PartPose.ZERO);
        partDefinition.addOrReplaceChild(Constant.Item.INFINITE_OXYGEN_TANK, CubeListBuilder.create().texOffs(16, 16).addBox(x, y, z, 4, 8, 4, CubeDeformation.NONE), PartPose.ZERO);

        this.tanks = LayerDefinition.create(meshDefinition, 32, 32).bakeRoot();
    }

    @Override
    public void submit(PoseStack matrices, SubmitNodeCollector collector, int light, S state, float headYaw, float headPitch) {
        OxygenGearRenderState gear = OxygenGearRenderState.get(state);
        ModelPart root = this.getParentModel().root();
        String bodyName = this.spider ? "body1" : PartNames.BODY;
        if (!root.hasChild(bodyName)) return;
        ModelPart body = root.getChild(bodyName);

        matrices.pushPose();
        this.submitTank(collector, matrices, light, body, gear.firstTank());
        matrices.translate(-0.25F, 0.0F, 0.0F);
        this.submitTank(collector, matrices, light, body, gear.secondTank());
        matrices.popPose();
    }

    private void submitTank(SubmitNodeCollector collector, PoseStack matrices, int light, ModelPart body, String size) {
        if (!this.tanks.hasChild(size)) return;
        ModelPart tank = this.tanks.getChild(size);
        RenderType type = RenderTypes.entityCutout(TEXTURE);
        if (this.spider) {
            OxygenGearModelPart.submit(collector, matrices, type, light, body, tank, Mth.HALF_PI);
        } else {
            OxygenGearModelPart.submit(collector, matrices, type, light, body, tank);
        }
    }
}
