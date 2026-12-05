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

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.galacticraft.mod.client.render.dimension.GCSkyRenderState;
import dev.galacticraft.mod.client.render.dimension.SpaceSkyRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow @Final private GameRenderer gameRenderer;
    @Shadow @Final private LevelRenderState levelRenderState;
    @Shadow @Final private LevelTargetBundle targets;
    @Unique private final SpaceSkyRenderer galacticraft$spaceSky = new SpaceSkyRenderer();

    @Inject(method = "addSkyPass", at = @At("HEAD"), cancellable = true)
    private void galacticraft$addCelestialSkyPass(FrameGraphBuilder frame, CameraRenderState camera, GpuBufferSlice skyFog, CallbackInfo ci) {
        GCSkyRenderState sky = this.levelRenderState.skyRenderState.getData(GCSkyRenderState.KEY);
        if (sky == null) return;

        ci.cancel();
        if (camera.fogType == FogType.POWDER_SNOW || camera.fogType == FogType.LAVA || camera.entityRenderState.doesMobEffectBlockSky) {
            return;
        }
        var pass = frame.addPass("galacticraft_sky");
        this.targets.main = pass.readsAndWrites(this.targets.main);
        pass.executes(() -> {
            RenderSystem.setShaderFog(skyFog);
            this.galacticraft$spaceSky.render(this.gameRenderer.mainRenderTarget(), sky);
        });
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void galacticraft$releaseSkyBuffers(CallbackInfo ci) {
        this.galacticraft$spaceSky.close();
    }
}
