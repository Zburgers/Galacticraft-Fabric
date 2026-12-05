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

package dev.galacticraft.mod.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.tag.GCFluidTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    @Shadow @Final private Minecraft minecraft;
    @Unique private static final Identifier OIL_LOCATION = Constant.id("textures/misc/crude_oil_overlay.png");
    @Unique private static final Identifier FUEL_LOCATION = Constant.id("textures/misc/fuel_overlay.png");
    @Unique private static final Identifier ACID_LOCATION = Constant.id("textures/misc/sulfuric_acid_overlay.png");

    @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private void galacticraft$submitFluidOverlay(boolean firstPerson, boolean sleeping, float partialTick,
                                                SubmitNodeCollector collector, boolean hideGui, CallbackInfo ci) {
        var player = this.minecraft.player;
        Identifier texture;
        if (player.isEyeInFluid(GCFluidTags.OIL)) texture = OIL_LOCATION;
        else if (player.isEyeInFluid(GCFluidTags.FUEL)) texture = FUEL_LOCATION;
        else if (player.isEyeInFluid(GCFluidTags.SULFURIC_ACID)) texture = ACID_LOCATION;
        else return;

        var level = player.level();
        int brightness = level.getMaxLocalRawBrightness(BlockPos.containing(player.getEyePosition()));
        float shade = Lightmap.getBrightness(level.dimensionType(), brightness);
        int color = ARGB.colorFromFloat(0.1F, shade, shade, shade);
        float u = -player.getYRot() / 64.0F;
        float v = player.getXRot() / 64.0F;
        collector.submitCustomGeometry(new PoseStack(), RenderTypes.blockScreenEffect(texture), (pose, vertices) -> {
            var matrix = pose.pose();
            vertices.addVertex(matrix, -1, -1, -0.5F).setUv(u + 4, v + 4).setColor(color);
            vertices.addVertex(matrix, 1, -1, -0.5F).setUv(u, v + 4).setColor(color);
            vertices.addVertex(matrix, 1, 1, -0.5F).setUv(u, v).setColor(color);
            vertices.addVertex(matrix, -1, 1, -0.5F).setUv(u + 4, v).setColor(color);
        });
    }
}
