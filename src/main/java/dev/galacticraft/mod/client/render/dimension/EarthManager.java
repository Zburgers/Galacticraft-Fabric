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

import com.mojang.blaze3d.vertex.PoseStack;
import dev.galacticraft.mod.Constant;
import org.joml.Vector4f;

final class EarthManager {
    void render(SkyDraw sky, PoseStack matrices, double altitude, float timeOfDay, float light) {
        float size = (float) (6000.0D * Math.tan(Math.asin(128.0D / (128.0D + altitude))));
        Vector4f tint = new Vector4f(light, light, light, 1.0F);
        sky.quad(matrices, SkyDraw.GLOW, Constant.Skybox.ATMOSPHERE, -101.0F, size, 0, 0, 1, 1, tint);
        size *= 0.5F;
        sky.quad(matrices, SkyDraw.TEXTURED, Constant.Skybox.EARTH, -100.0F, size, 0, 0, 1, 1, tint);
        float cloudsY = -100.0F + (float) (size * 25.0D / altitude);
        float cloudOffset = (-2.0F * timeOfDay) % 1.0F;
        sky.quad(matrices, SkyDraw.TEXTURED, Constant.Skybox.CLOUDS, cloudsY, size, cloudOffset, 0, cloudOffset + 1, 1, tint);
    }
}
