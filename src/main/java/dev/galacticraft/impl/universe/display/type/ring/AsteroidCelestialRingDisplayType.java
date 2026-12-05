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

package dev.galacticraft.impl.universe.display.type.ring;

import net.minecraft.util.ARGB;
import dev.galacticraft.mod.client.util.Graphics;
import com.mojang.serialization.Codec;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.api.universe.display.ring.CelestialRingDisplayType;
import dev.galacticraft.impl.universe.display.config.ring.DefaultCelestialRingDisplayConfig;
import dev.galacticraft.mod.client.gui.screen.ingame.CelestialSelectionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public class AsteroidCelestialRingDisplayType extends CelestialRingDisplayType<DefaultCelestialRingDisplayConfig> {
    public static final AsteroidCelestialRingDisplayType INSTANCE = new AsteroidCelestialRingDisplayType(DefaultCelestialRingDisplayConfig.CODEC);

    public AsteroidCelestialRingDisplayType(Codec<DefaultCelestialRingDisplayConfig> codec) {
        super(codec);
    }

    @Override
    public boolean render(CelestialBody<?, ?> body, GuiGraphicsExtractor graphics, int count, Vector3f systemOffset, float lineScale, float alpha, double mouseX, double mouseY, float delta, DefaultCelestialRingDisplayConfig config) {
        if (!(alpha > 0.0F) || !Float.isFinite(lineScale)) {
            return false;
        }

        float scale = body.position().lineScale();
        float inner = 72.0F * scale;
        float outer = 78.0F * scale;
        var pose = graphics.pose();
        pose.pushMatrix().translate(systemOffset.x, systemOffset.y);
        Graphics.ColoredQuads fill = new Graphics.ColoredQuads(graphics);
        Graphics.ColoredQuads outline = new Graphics.ColoredQuads(graphics);
        for (int i = 0; i < 90; i++) {
            float start = i * Mth.TWO_PI / 90;
            float end = (i + 1) * Mth.TWO_PI / 90;
            float x0 = Mth.cos(start);
            float y0 = Mth.sin(start);
            float x1 = Mth.cos(end);
            float y1 = Mth.sin(end);
            fill.quad(outer * x0, outer * y0, inner * x0, inner * y0,
                    inner * x1, inner * y1, outer * x1, outer * y1);
            outline.line(inner * x0, inner * y0, inner * x1, inner * y1, 4.0F);
            outline.line(outer * x0, outer * y0, outer * x1, outer * y1, 4.0F);
        }
        fill.submit(ARGB.color((int) (alpha * 25.5F), 178, 0, 0));
        if (Minecraft.getInstance().gui.screen() instanceof CelestialSelectionScreen) {
            outline.submit(ARGB.color((int) (alpha * 127.5F), 178, 0, 0));
        } else {
            outline.submit(ARGB.color(255, 76, 25, 25));
        }
        pose.popMatrix();
        return false;
    }
}
