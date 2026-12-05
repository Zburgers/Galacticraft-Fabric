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

package dev.galacticraft.mod.client.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.List;

public final class Graphics {
    private final GuiGraphicsExtractor graphics;
    private final Font font;

    public Graphics(GuiGraphicsExtractor graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }

    public Texture texture(Identifier texture) {
        return new Texture(texture, 256, 256);
    }

    public Texture texture(Identifier texture, int size) {
        return new Texture(texture, size, size);
    }

    public Texture texture(Identifier texture, int width, int height) {
        return new Texture(texture, width, height);
    }

    public final class Texture {
        private final Identifier texture;
        private final int width;
        private final int height;

        private Texture(Identifier texture, int width, int height) {
            this.texture = texture;
            this.width = width;
            this.height = height;
        }

        public void blit(int x, int y, int width, int height, int u, int v, int color) {
            this.blit(x, y, width, height, u, v, width, height, color);
        }

        public void blit(int x, int y, int width, int height, int u, int v, int srcWidth, int srcHeight, int color) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x, y, u, v,
                    width, height, srcWidth, srcHeight, this.width, this.height, color);
        }

        public int getSplitStringLines(FormattedText text, int width) {
            return font.split(text, width).size();
        }

        public void drawSplitText(Component text, int centerX, int y, int width, int color) {
            for (FormattedCharSequence line : font.split(text, width)) {
                graphics.text(font, line, centerX - font.width(line) / 2, y, color, false);
                y += font.lineHeight;
            }
        }

        public void drawCenteredText(Component text, int centerX, int y, int color) {
            this.drawCenteredText(text, centerX, y, color, false);
        }

        public void drawCenteredText(Component text, int centerX, int y, int color, boolean shadow) {
            this.drawText(text, centerX - font.width(text) / 2, y, color, shadow);
        }

        public void drawText(Component text, int x, int y, int color, boolean shadow) {
            graphics.text(font, text, x, y, color, shadow);
        }
    }

    public static void blitCentered(GuiGraphicsExtractor graphics, float width, float height,
                                    int u, int v, int srcWidth, int srcHeight, int textureWidth, int textureHeight,
                                    Identifier texture, int color) {
        var pose = graphics.pose();
        pose.pushMatrix().scale(width / 2.0F, height / 2.0F);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, -1, -1, u, v, 2, 2,
                srcWidth, srcHeight, textureWidth, textureHeight, color);
        pose.popMatrix();
    }

    public static final class ColoredQuads {
        private final List<Vector2f> vertices = new ArrayList<>();
        private final GuiGraphicsExtractor graphics;

        public ColoredQuads(GuiGraphicsExtractor graphics) {
            this.graphics = graphics;
        }

        public void quad(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3) {
            this.vertices.add(this.project(x0, y0));
            this.vertices.add(this.project(x1, y1));
            this.vertices.add(this.project(x2, y2));
            this.vertices.add(this.project(x3, y3));
        }

        public void line(float x0, float y0, float x1, float y1, float width) {
            Vector2f start = this.project(x0, y0);
            Vector2f end = this.project(x1, y1);
            // Match the winding of GUI rectangles so the pipeline keeps the front face.
            Vector2f normal = new Vector2f(end.y - start.y, start.x - end.x);
            if (normal.lengthSquared() == 0) {
                return;
            }
            normal.normalize(width * 0.5F);
            this.vertices.add(new Vector2f(start).add(normal));
            this.vertices.add(new Vector2f(start).sub(normal));
            this.vertices.add(new Vector2f(end).sub(normal));
            this.vertices.add(new Vector2f(end).add(normal));
        }

        private Vector2f project(float x, float y) {
            return this.graphics.pose().transformPosition(new Vector2f(x, y));
        }

        public void submit(int color) {
            if (this.vertices.isEmpty()) {
                return;
            }
            float left = Float.POSITIVE_INFINITY;
            float top = Float.POSITIVE_INFINITY;
            float right = Float.NEGATIVE_INFINITY;
            float bottom = Float.NEGATIVE_INFINITY;
            for (Vector2f point : this.vertices) {
                left = Math.min(left, point.x);
                top = Math.min(top, point.y);
                right = Math.max(right, point.x);
                bottom = Math.max(bottom, point.y);
            }
            int x = Mth.floor(left);
            int y = Mth.floor(top);
            ScreenRectangle bounds = new ScreenRectangle(x, y, Mth.ceil(right) - x, Mth.ceil(bottom) - y);
            ScreenRectangle scissor = this.graphics.scissorStack.peek();
            if (scissor != null) {
                bounds = bounds.intersection(scissor);
            }
            if (bounds != null) {
                this.graphics.guiRenderState.addGuiElement(new QuadRenderState(List.copyOf(this.vertices), color, scissor, bounds));
            }
        }
    }

    private record QuadRenderState(List<Vector2f> vertices, int color, @Nullable ScreenRectangle scissorArea,
                                   ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer consumer) {
            for (Vector2f point : this.vertices) {
                consumer.addVertex(point.x, point.y, 0).setColor(this.color);
            }
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }
    }
}
