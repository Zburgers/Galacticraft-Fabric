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

package dev.galacticraft.mod.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class DrawableUtil {
    private DrawableUtil() {
    }

    public static MutableComponent getEnergyDisplay(long amount) {
        return Component.literal(String.valueOf(amount)); //todo
    }

    public static boolean mouseIn(double mouseX, double mouseY, double x, double y, double width, double height) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    public static void drawProgressTexture(GuiGraphicsExtractor graphics, Identifier texture,
                                           float x, float y, float u, float v, float width, float height) {
        if (width != 0 && height != 0) {
            float u0 = u / 256.0F;
            float u1 = (u + width) / 256.0F;
            float v0 = v / 256.0F;
            float v1 = (v + height) / 256.0F;
            int x0 = Math.round(x);
            int x1 = Math.round(x + width);
            int y0 = Math.round(y);
            int y1 = Math.round(y + height);
            graphics.blit(texture, Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1),
                    Math.min(u0, u1), Math.max(u0, u1), Math.min(v0, v1), Math.max(v0, v1));
        }
    }

    public static String roundForDisplay(double d, int places) {
        if (places == 0) return String.valueOf(Math.round(d));
        String s = String.valueOf(d);
        int dot = s.indexOf('.');
        if (dot == -1) {
            return s;
        }
        return s.substring(0, Math.min(s.length(), dot + 1 + places));
    }

    public static void renderItemMirrored(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed) {
        if (stack.isEmpty()) return;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x * 2.0F + 16, 0);
        graphics.pose().scale(-1, 1);
        graphics.item(stack, x, y, seed);
        graphics.pose().popMatrix();
    }
}
