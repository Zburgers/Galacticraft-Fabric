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

package dev.galacticraft.mod.client.render.dimension;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.dimension.star.CelestialBodyRendererManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Vector4f;

public final class SpaceSkyRenderer implements AutoCloseable {
    private static final Vector4f WHITE = new Vector4f(1.0F);
    private final StarManager stars = new StarManager();
    private final EarthManager earth = new EarthManager();
    private final CelestialBodyRendererManager clusteredStars = CelestialBodyRendererManager.getInstance();

    public void render(RenderTarget target, GCSkyRenderState state) {
        SkyDraw sky = new SkyDraw(target);
        PoseStack matrices = new PoseStack();
        if (state.kind() == GCSkyRenderState.Kind.VENUS || state.kind() == GCSkyRenderState.Kind.OVERWORLD_FLIGHT) {
            drawSkyDome(sky, matrices, state.skyColor());
        }

        matrices.pushPose();
        float angle = state.timeOfDay() * 360.0F;
        if (state.kind() == GCSkyRenderState.Kind.MOON) {
            this.clusteredStars.updateSolarPosition(0, 0, 0);
            this.clusteredStars.render(sky);
        } else {
            if (state.kind() == GCSkyRenderState.Kind.ASTEROID) {
                matrices.mulPose(Axis.YP.rotationDegrees(angle - 90.0F));
                matrices.mulPose(Axis.XP.rotationDegrees(angle));
                matrices.mulPose(Axis.YP.rotationDegrees(-19.0F));
            } else {
                matrices.mulPose(Axis.ZP.rotationDegrees(angle));
            }
            this.stars.render(sky, matrices, state.brightness());
        }
        matrices.popPose();

        matrices.pushPose();
        if (state.kind() == GCSkyRenderState.Kind.VENUS) {
            matrices.mulPose(Axis.YN.rotationDegrees(90.0F));
            matrices.mulPose(Axis.XN.rotationDegrees(angle));
            drawVenusSun(sky, matrices, state.brightness());
        } else {
            matrices.mulPose(Axis.ZP.rotationDegrees(angle));
            switch (state.kind()) {
                case MOON -> drawSun(sky, matrices, Constant.Skybox.SUN_MOON);
                case OVERWORLD_FLIGHT -> {
                    drawSun(sky, matrices, Identifier.withDefaultNamespace("textures/environment/celestial/sun.png"));
                    drawMoon(sky, matrices, state.moonPhase(), true, 10.0F);
                }
                case ASTEROID -> sky.quad(matrices, SkyDraw.TEXTURED, Constant.CelestialBody.SOL, 100.0F, 6.0F);
                case SATELLITE -> {
                    sky.quad(matrices, SkyDraw.TEXTURED, Constant.CelestialBody.SOL_FROM_MOON, 100.0F, 6.0F);
                    drawMoon(sky, matrices, state.moonPhase(), false, 6.0F);
                }
                case VENUS -> throw new AssertionError();
            }
        }
        matrices.popPose();

        switch (state.kind()) {
            case MOON, ASTEROID, VENUS -> {
                matrices.mulPose(Axis.XP.rotationDegrees(state.kind() == GCSkyRenderState.Kind.VENUS ? 200.0F : state.earthRotation()));
                if (state.kind() == GCSkyRenderState.Kind.MOON) matrices.mulPose(Axis.YP.rotationDegrees(180.0F));
                float size = switch (state.kind()) {
                    case MOON -> 6.0F;
                    case ASTEROID -> 0.6F;
                    default -> 1.0F;
                };
                sky.quad(matrices, SkyDraw.TEXTURED, Constant.CelestialBody.EARTH, -100.0F, size);
            }
            case SATELLITE, OVERWORLD_FLIGHT -> {
                boolean satellite = state.kind() == GCSkyRenderState.Kind.SATELLITE;
                double altitude = satellite ? state.altitude() + 2048.0 : 2.0 * (state.altitude() - 64.0);
                float light = Mth.clamp(Mth.cos(state.timeOfDay() * Mth.TWO_PI) * 2.0F + (satellite ? 1.5F : 1.0F), 0.5F, 1.0F);
                this.earth.render(sky, matrices, Math.max(altitude, 1.0), state.timeOfDay(), light);
            }
        }
    }

    private static void drawSkyDome(SkyDraw sky, PoseStack matrices, int color) {
        var tint = ARGB.vector4fFromARGB32(color);
        for (int half : new int[] {1, -1}) {
            sky.draw(RenderPipelines.SKY, matrices.last().pose(), null, tint, buffer -> {
                buffer.addVertex(0.0F, half * 16.0F, 0.0F);
                for (int deg = -180; deg <= 180; deg += 45) {
                    float angle = deg * Mth.DEG_TO_RAD;
                    buffer.addVertex(half * 512.0F * Mth.cos(angle), half * 16.0F, 512.0F * Mth.sin(angle));
                }
            });
        }
    }

    private static void drawSun(SkyDraw sky, PoseStack matrices, Identifier texture) {
        sky.quad(matrices, SkyDraw.GLOW, texture, 100.0F, 30.0F);
        sky.quad(matrices, SkyDraw.TEXTURED, texture, 100.0F, 7.5F, 0.375F, 0.375F, 0.625F, 0.625F, WHITE);
    }

    private static void drawMoon(SkyDraw sky, PoseStack matrices, int phase, boolean glow, float size) {
        String name = net.minecraft.world.level.MoonPhase.values()[phase].getSerializedName();
        Identifier texture = Identifier.withDefaultNamespace("textures/environment/celestial/moon/" + name + ".png");
        if (glow) sky.quad(matrices, SkyDraw.GLOW, texture, -100.0F, size * 1.5F,
                0.0F, 0.0F, 1.0F, 1.0F, new Vector4f(1.0F, 1.0F, 1.0F, 0.25F));
        sky.quad(matrices, SkyDraw.TEXTURED, texture, -100.0F, size);
    }

    private static void drawVenusSun(SkyDraw sky, PoseStack matrices, float stars) {
        float light = 1.0F - stars;
        sky.draw(SkyDraw.GRADIENT, matrices.last().pose(), null, WHITE, buffer -> {
            buffer.addVertex(0.0F, 100.0F, 0.0F).setColor(light, 0.76F * light, 0.706F * light, 0.6F);
            for (int i = 0; i <= 16; i++) {
                float angle = Mth.TWO_PI * i / 16.0F;
                buffer.addVertex(Mth.sin(angle) * 95.0F, 99.0F, Mth.cos(angle) * 95.0F).setColor(light, 0.76F * light, 0.04F, 0.0F);
            }
        });
        sky.quad(matrices, SkyDraw.GLOW, Constant.Skybox.SUN_VENUS, 100.0F, 18.0F,
                0.0F, 0.0F, 1.0F, 1.0F, new Vector4f(1.0F, 1.0F, 1.0F, 0.1F));
    }

    @Override
    public void close() {
        this.stars.close();
        this.clusteredStars.close();
    }
}
