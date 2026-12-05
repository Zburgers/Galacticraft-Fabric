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
import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.Identifier;

public class ParrotOxygenGearRenderLayer extends RenderLayer<ParrotRenderState, ParrotModel> {
    private static final Identifier TEXTURE = Constant.id(Constant.GearTexture.PARROT_GEAR);
    private final ModelPart gearModel;

    public ParrotOxygenGearRenderLayer(RenderLayerParent<ParrotRenderState, ParrotModel> context) {
        super(context);
        this.gearModel = createGearModel();
    }

    public static ModelPart createGearModel() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        return LayerDefinition.create(meshDefinition, 32, 32).bakeRoot();
    }

    @Override
    public void submit(PoseStack matrices, SubmitNodeCollector collector, int light, ParrotRenderState state, float headYaw, float headPitch) {
        submitGear(this.gearModel, this.getParentModel(), state, matrices, collector, light);
    }

    public static void submitGear(ModelPart gearModel, ParrotModel parrot, ParrotRenderState state,
                                  PoseStack matrices, SubmitNodeCollector collector, int light) {
        OxygenGearRenderState gear = OxygenGearRenderState.get(state);
        ModelPart root = parrot.root();
        RenderType type = RenderTypes.entityCutout(TEXTURE);
        if (gear.mask()) {
            OxygenGearModelPart.submit(collector, matrices, type, light, root.getChild(PartNames.HEAD),
                    gearModel.getChild(Constant.ModelPartName.OXYGEN_MASK));
        }
        ModelPart body = root.getChild(PartNames.BODY);
        if (gear.gear()) {
            OxygenGearModelPart.submit(collector, matrices, type, light, body, gearModel.getChild(Constant.ModelPartName.OXYGEN_PIPE));
        }
        if (gearModel.hasChild(gear.firstTank())) {
            OxygenGearModelPart.submit(collector, matrices, type, light, body, gearModel.getChild(gear.firstTank()));
        }
    }
}
