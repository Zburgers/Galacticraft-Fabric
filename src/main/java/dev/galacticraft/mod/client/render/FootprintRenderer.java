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

package dev.galacticraft.mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.misc.footprint.Footprint;
import dev.galacticraft.mod.misc.footprint.FootprintManager;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class FootprintRenderer {
    private static final RenderStateDataKey<List<PrintState>> FOOTPRINTS = RenderStateDataKey.create();
    private static final net.minecraft.resources.Identifier FOOTPRINT_TEXTURE = Constant.id("textures/misc/footprint.png");

    private record PrintState(Vec3 position, float rotation, int color, int light) {}

    public static void extractFootprints(LevelExtractionContext context) {
        var level = context.level();
        var dimension = level.dimension().identifier();
        List<PrintState> prints = new ArrayList<>();
        for (List<Footprint> chunk : level.galacticraft$getFootprintManager().getFootprints().values()) {
            for (Footprint footprint : chunk) {
                if (footprint.dimension.equals(dimension)) {
                    float age = Mth.clamp(1.0F - footprint.age / (float) Footprint.MAX_AGE, 0.0F, 1.0F);
                    prints.add(new PrintState(new Vec3(footprint.position.x, footprint.position.y + 0.01F * age, footprint.position.z), footprint.rotation,
                            ARGB.colorFromFloat(age, age, age, age), net.minecraft.util.LightCoordsUtil.FULL_BRIGHT));
                }
            }
        }
        context.levelState().setData(FOOTPRINTS, List.copyOf(prints));
    }

    public static void submitFootprints(LevelRenderContext context) {
        List<PrintState> footprints = context.levelState().getData(FOOTPRINTS);
        if (footprints == null || footprints.isEmpty()) return;

        Vec3 camera = context.levelState().cameraRenderState.pos;
        PoseStack matrices = context.poseStack();
        for (PrintState footprint : footprints) {
            matrices.pushPose();
            matrices.translate(footprint.position().subtract(camera));
            context.submitNodeCollector().submitCustomGeometry(matrices,
                    RenderTypes.entityTranslucent(FOOTPRINT_TEXTURE, false), (pose, vertices) -> {
                        float rotation = 45.0F * Mth.DEG_TO_RAD - footprint.rotation();
                        for (int corner = 3; corner >= 0; corner--) {
                            vertices.addVertex(pose, Mth.sin(rotation) * 0.5F, 0, Mth.cos(rotation) * 0.5F)
                                    .setColor(footprint.color())
                                    .setUv(corner / 2, corner == 0 || corner == 3 ? 1 : 0)
                                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(footprint.light())
                                    .setNormal(pose, 0, 1, 0);
                            rotation += Mth.HALF_PI;
                        }
                    });
            matrices.popPose();
        }
    }

    public static void setFootprints(long chunk, List<Footprint> prints) {
        FootprintManager manager = Minecraft.getInstance().level.galacticraft$getFootprintManager();
        List<Footprint> footprintList = manager.getFootprints().get(chunk);

        if (footprintList == null) {
            footprintList = new ArrayList<>();
        }

        footprintList.addAll(prints);
        manager.getFootprints().put(chunk, footprintList);
    }
}