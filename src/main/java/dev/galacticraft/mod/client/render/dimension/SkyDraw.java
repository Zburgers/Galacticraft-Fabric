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

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.galacticraft.mod.Constant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;

public record SkyDraw(RenderTarget target) {
    public static final RenderPipeline TEXTURED = register("textured", "position_tex", PrimitiveTopology.QUADS, BlendFunction.TRANSLUCENT, true);
    public static final RenderPipeline GLOW = register("glow", "position_tex", PrimitiveTopology.QUADS, BlendFunction.OVERLAY, true);
    public static final RenderPipeline COLORED_STARS = register("stars", "position_color", PrimitiveTopology.QUADS, BlendFunction.OVERLAY, false);
    public static final RenderPipeline GRADIENT = register("gradient", "position_color", PrimitiveTopology.TRIANGLE_FAN, BlendFunction.TRANSLUCENT, false);
    private static final Vector4f WHITE = new Vector4f(1.0F);

    private static RenderPipeline register(String name, String shader, PrimitiveTopology topology, BlendFunction blend, boolean texture) {
        var builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(Constant.id("pipeline/sky/" + name))
                .withVertexShader("core/" + shader)
                .withFragmentShader("core/" + shader)
                .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
                .withColorTargetState(new ColorTargetState(blend))
                .withVertexBinding(0, texture ? DefaultVertexFormat.POSITION_TEX : DefaultVertexFormat.POSITION_COLOR)
                .withPrimitiveTopology(topology)
                .withCull(false);
        if (texture) builder.withBindGroupLayout(BindGroupLayouts.SAMPLER0);
        return RenderPipelines.register(builder.build());
    }

    public void quad(PoseStack matrices, RenderPipeline pipeline, Identifier texture, float y, float size,
                     float u0, float v0, float u1, float v1, Vector4f color) {
        this.draw(pipeline, matrices.last().pose(), texture, color, buffer -> {
            buffer.addVertex(-size, y, -size).setUv(u0, v0);
            buffer.addVertex(size, y, -size).setUv(u1, v0);
            buffer.addVertex(size, y, size).setUv(u1, v1);
            buffer.addVertex(-size, y, size).setUv(u0, v1);
        });
    }

    public void draw(RenderPipeline pipeline, Matrix4fc matrix, @Nullable Identifier texture, Vector4f color,
                     Consumer<BufferBuilder> fill) {
        try (Mesh mesh = build(pipeline, fill)) {
            if (mesh != null) this.draw(mesh, pipeline, matrix, texture, color);
        }
    }

    public void draw(Mesh mesh, RenderPipeline pipeline, Matrix4fc matrix, @Nullable Identifier texture, Vector4f color) {
        var pose = RenderSystem.getModelViewMatrixCopy().mul(matrix);
        var transforms = RenderSystem.getDynamicUniforms().writeTransform(pose, color);
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Galacticraft sky", this.target.getColorTextureView(), Optional.empty(),
                this.target.getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            if (texture != null) {
                var image = Minecraft.getInstance().getTextureManager().getTexture(texture);
                pass.bindTexture("Sampler0", image.getTextureView(), image.getSampler());
            }
            pass.setVertexBuffer(0, mesh.vertices().slice());
            if (pipeline.getPrimitiveTopology() == PrimitiveTopology.QUADS) {
                var indexBuffer = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
                pass.setIndexBuffer(indexBuffer.getBuffer(mesh.indexCount()), indexBuffer.type());
                pass.drawIndexed(mesh.indexCount(), 1, 0, 0, 0);
            } else {
                pass.draw(mesh.vertexCount(), 1, 0, 0);
            }
        }
    }

    public static @Nullable Mesh build(RenderPipeline pipeline, Consumer<BufferBuilder> fill) {
        try (var storage = new ByteBufferBuilder(4096)) {
            var builder = new BufferBuilder(storage, pipeline.getPrimitiveTopology(), pipeline.getVertexFormatBinding(0));
            fill.accept(builder);
            try (MeshData data = builder.build()) {
                if (data == null) return null;
                return new Mesh(RenderSystem.getDevice().createBuffer(() -> "Galacticraft sky vertices", GpuBuffer.USAGE_VERTEX,
                        data.vertexBuffer()), data.drawState().indexCount(), data.drawState().vertexCount());
            }
        }
    }

    public void quad(PoseStack matrices, RenderPipeline pipeline, Identifier texture, float y, float size) {
        this.quad(matrices, pipeline, texture, y, size, 0.0F, 0.0F, 1.0F, 1.0F, WHITE);
    }

    public record Mesh(GpuBuffer vertices, int indexCount, int vertexCount) implements AutoCloseable {
        @Override
        public void close() {
            this.vertices.close();
        }
    }
}
