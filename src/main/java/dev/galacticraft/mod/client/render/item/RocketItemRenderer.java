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

package dev.galacticraft.mod.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.rocket.RocketData;
import dev.galacticraft.api.rocket.RocketPrefabs;
import dev.galacticraft.mod.client.render.rocket.GalacticraftRocketPartRenderers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public final class RocketItemRenderer implements ItemModel, SpecialModelRenderer<RocketData> {
    private static final Vector3fc[] EXTENTS = {
            new Vector3f(-1.25F, 0.0F, -1.25F), new Vector3f(-1.25F, 0.0F, 1.25F),
            new Vector3f(1.25F, 0.0F, -1.25F), new Vector3f(1.25F, 0.0F, 1.25F),
            new Vector3f(-1.25F, 4.6F, -1.25F), new Vector3f(-1.25F, 4.6F, 1.25F),
            new Vector3f(1.25F, 4.6F, -1.25F), new Vector3f(1.25F, 4.6F, 1.25F)
    };
    private final Matrix4fc transformation;

    private RocketItemRenderer(Matrix4fc transformation) {
        this.transformation = new Matrix4f(transformation);
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext mode,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        RocketData data = this.extractArgument(item);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        if (level != null && mode == ItemDisplayContext.GUI) output.setAnimated();
        var layer = output.newLayer();
        layer.setExtents(() -> EXTENTS);
        layer.setUsesBlockLight(true);
        layer.setLocalTransform(this.transform(mode, level != null ? level.getGameTime() : 0L));
        layer.setupSpecialModel(this, data);
    }

    private Matrix4fc transform(ItemDisplayContext mode, long gameTime) {
        if (mode == ItemDisplayContext.GUI) {
            return new Matrix4f(this.transformation)
                    .rotateZ((float) Math.toRadians(-35.0F))
                    .rotateX((float) Math.toRadians(20.0F))
                    .rotateY(gameTime / 15.0F)
                    .scale(0.17F)
                    .translate(0.0F, -2.2F, 0.0F);
        }
        PoseStack matrices = new PoseStack();
        matrices.translate(0.5F, 0.5F, 0.5F);
        matrices.mulPose(this.transformation);
        switch (mode) {
            case THIRD_PERSON_LEFT_HAND:
                matrices.mulPose(Axis.XP.rotation(Mth.HALF_PI - 0.2F));
                matrices.mulPose(Axis.ZN.rotation(Mth.HALF_PI - 0.4F));
                matrices.mulPose(Axis.YP.rotation(Mth.PI));
                matrices.translate(-0.4F, 0.0F, 0.5F);
                break;
            case THIRD_PERSON_RIGHT_HAND:
                matrices.mulPose(Axis.XP.rotation(Mth.HALF_PI - 0.2F));
                matrices.mulPose(Axis.ZN.rotation(Mth.HALF_PI + 0.2F));
                matrices.mulPose(Axis.YP.rotation(Mth.PI));
                matrices.translate(0.1F, -1.6F, 0.5F);
                break;
            case FIRST_PERSON_LEFT_HAND:
            case FIRST_PERSON_RIGHT_HAND:
                matrices.scale(2.0F, 2.0F, 2.0F);
                matrices.mulPose(Axis.YP.rotationDegrees(45));
                matrices.mulPose(Axis.XP.rotation(Mth.HALF_PI + 0.2F));
                matrices.mulPose(Axis.ZN.rotation(0.65F));
                matrices.translate(0.5F, -2.0F, -2.0F);
                break;
            case FIXED:
                matrices.translate(0.5F, 0.0F, 0.4F);
                matrices.scale(0.25F, 0.25F, 0.25F);
                break;
            case GROUND:
            default:
                matrices.translate(0.5F, 0.5F, 0.5F);
                matrices.scale(0.2F, 0.2F, 0.2F);
        }
        return new Matrix4f(matrices.last().pose());
    }

    @Override
    public void submit(@Nullable RocketData data, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int outlineColor) {
        GalacticraftRocketPartRenderers.submit(pose, data == null ? RocketPrefabs.MISSING : data, collector, light, overlay);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (Vector3fc corner : EXTENTS) output.accept(corner);
    }

    @Override
    public RocketData extractArgument(ItemStack stack) {
        return stack.getOrDefault(GCDataComponents.ROCKET_DATA, RocketPrefabs.MISSING);
    }

    public enum Unbaked implements ItemModel.Unbaked {
        INSTANCE;

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            return new RocketItemRenderer(transformation);
        }
    }
}
