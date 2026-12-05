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
import com.mojang.serialization.MapCodec;
import dev.galacticraft.mod.client.render.block.entity.FlagBlockEntityRenderer;
import dev.galacticraft.mod.client.render.entity.model.GCEntityModelLayer;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.decoration.FlagBlock;
import dev.galacticraft.mod.content.item.FlagItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.function.Consumer;

public final class FlagItemRenderer implements SpecialModelRenderer<FlagItemRenderer.Design> {
    private final FlagBlockEntityRenderer.FlagModel flag;
    private final SpriteGetter sprites;

    private FlagItemRenderer(BakingContext context) {
        this.flag = new FlagBlockEntityRenderer.FlagModel(context.entityModelSet().bakeLayer(GCEntityModelLayer.FLAG).getChild("flag"));
        this.sprites = context.sprites();
    }

    @Override
    public Design extractArgument(ItemStack item) {
        DyeColor color = item.getItem() instanceof FlagItem flagItem ? flagItem.getColor() : DyeColor.WHITE;
        return new Design(color, item.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
    }

    @Override
    public void submit(Design design, PoseStack matrices, SubmitNodeCollector collector, int light, int overlay, boolean foil,
                       int outlineColor) {
        if (design == null) return;
        FlagBlockEntityRenderer.submitFlag(this.flag, this.sprites, matrices, collector, light, overlay, 0.0F, 0.0F,
                design.color(), design.patterns(), outlineColor, null);
        var models = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        var pole = GCBlocks.FLAGS.get(design.color()).defaultBlockState();
        var random = RandomSource.create(42);
        matrices.pushPose();
        for (FlagBlock.Section section : FlagBlock.Section.values()) {
            var parts = new ArrayList<BlockStateModelPart>();
            models.get(pole.setValue(FlagBlock.SECTION, section)).collectParts(random, parts);
            collector.submitBlockModel(matrices, RenderTypes.cutoutMovingBlock(), parts, new int[0], light, overlay, outlineColor);
            matrices.translate(0.0F, 1.0F, 0.0F);
        }
        matrices.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 3.0F, 1.0F));
    }

    public record Design(DyeColor color, BannerPatternLayers patterns) {
    }

    public enum Unbaked implements SpecialModelRenderer.Unbaked<Design> {
        INSTANCE;

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public SpecialModelRenderer<Design> bake(BakingContext context) {
            return new FlagItemRenderer(context);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
