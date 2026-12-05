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

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.dimension.GCSkyRenderState;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Shadow private ClientLevel level;
    @Shadow @Final private LevelRenderState levelRenderState;

    @Inject(method = "extract", at = @At("TAIL"))
    private void galacticraft$extractCelestialSky(DeltaTracker ticks, Camera camera, float partialTick, CallbackInfo ci) {
        GCSkyRenderState sky = GCSkyRenderState.extract(this.level, camera, partialTick);
        this.levelRenderState.skyRenderState.setData(GCSkyRenderState.KEY, sky);
        if (sky != null && sky.kind() != GCSkyRenderState.Kind.OVERWORLD_FLIGHT) {
            this.levelRenderState.cloudColor = 0;
        }
        if (camera.entity().getVehicle() instanceof RocketEntity rocket && rocket.getY() > Constant.CLOUD_HEIGHT) {
            float alpha = Mth.clamp((Constant.CLOUD_LIMIT - (float) rocket.getY()) / (Constant.CLOUD_LIMIT - Constant.CLOUD_HEIGHT), 0.0F, 1.0F);
            int color = this.levelRenderState.cloudColor;
            this.levelRenderState.cloudColor = ARGB.color(Math.round(ARGB.alpha(color) * alpha), color);
            this.levelRenderState.weatherRenderState.reset();
        }
    }
}
