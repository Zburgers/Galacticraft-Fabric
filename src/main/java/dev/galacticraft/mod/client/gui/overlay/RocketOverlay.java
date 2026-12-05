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

package dev.galacticraft.mod.client.gui.overlay;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RocketOverlay {
    public static void onHudRender(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof RocketEntity rocket)) return;

        var body = rocket.level().galacticraft$getCelestialBody();
        var background = body != null ? body.value().display().rocketOverlay() : Constant.CelestialOverlay.EARTH;
        int centerY = graphics.guiHeight() / 2;
        int top = centerY - 85;
        graphics.blit(background, 0, top, 13, top + 157, 0.0F, 1.0F, 0.0F, 1.0F);

        int markerY = centerY + 60 - (int) Math.floor(rocket.getY() / 10.5F);
        var state = minecraft.getEntityRenderDispatcher().extractEntity(rocket, delta.getGameTimeDeltaPartialTick(false));
        state.shadowPieces.clear();
        state.outlineColor = 0;
        graphics.entity(state, 5, new Vector3f(), new Quaternionf().rotationXYZ((float) Math.PI, (float) Math.PI / 2, 0),
                null, -13, markerY - 20, 27, markerY + 20);

        var skin = minecraft.player.getSkin().body().texturePath();
        graphics.blit(RenderPipelines.GUI_TEXTURED, skin, 3, markerY - 10, 8, 8, 8, 8, 64, 64);
        if (minecraft.player.isModelPartShown(PlayerModelPart.HAT)) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, skin, 3, markerY - 10, 40, 8, 8, 8, 64, 64);
        }
    }
}
