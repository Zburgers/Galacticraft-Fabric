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

import dev.galacticraft.mod.client.render.dimension.GCSkyRenderState;
import dev.galacticraft.mod.tag.GCFluidTags;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void galacticraft$setSpaceAndFluidFog(Camera camera, int viewDistance, DeltaTracker ticks, float darkenWorld,
                                                ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        FogData data = cir.getReturnValue();
        if (camera.entity().isEyeInFluid(GCFluidTags.OIL)) {
            data.color.set(0.0F, 0.0F, 0.0F, 1.0F);
            setFluidDistance(data, 8.0F);
        } else if (camera.entity().isEyeInFluid(GCFluidTags.FUEL)) {
            data.color.set(0.72F, 0.58F, 0.18F, 1.0F);
            setFluidDistance(data, 12.0F);
        } else if (camera.entity().isEyeInFluid(GCFluidTags.SULFURIC_ACID)) {
            data.color.set(0.41F, 0.78F, 0.25F, 1.0F);
            setFluidDistance(data, 12.0F);
        } else if (camera.getFluidInCamera() == FogType.NONE) {
            var sky = GCSkyRenderState.extract(level, camera, ticks.getGameTimeDeltaPartialTick(false));
            if (sky == null) return;
            switch (sky.kind()) {
                case MOON, ASTEROID, SATELLITE -> data.color.set(0.0F, 0.0F, 0.0F, 1.0F);
                case VENUS -> {
                    float night = sky.brightness();
                    data.color.set((203 - 72 * night) / 255.0F, (147 - 39 * night) / 255.0F, 46 * night / 255.0F, 1.0F);
                }
                case OVERWORLD_FLIGHT -> {
                    float fade = GCSkyRenderState.atmosphereFade(sky.altitude());
                    data.color.set(data.color.x * fade, data.color.y * fade, data.color.z * fade, data.color.w);
                    float start = (float) Math.max(0.0, sky.altitude() - dev.galacticraft.mod.Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT) * 10.0F;
                    data.environmentalStart = Math.max(data.environmentalStart, start * start);
                    data.environmentalEnd = Math.max(data.environmentalEnd, data.environmentalStart + 1.0F);
                }
            }
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private static void setFluidDistance(FogData data, float end) {
        data.environmentalStart = -8.0F;
        data.environmentalEnd = end;
    }
}
