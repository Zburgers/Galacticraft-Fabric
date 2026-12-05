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

package dev.galacticraft.mod.client.model;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.block.entity.Connected;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class WalkwayCenterModel implements BlockStateModel {
    private final Material.Baked sprite;
    private final Map<Direction, Mesh> meshes;
    private final float radius;

    public WalkwayCenterModel(Material.Baked sprite, float radius) {
        this.sprite = sprite;
        this.meshes = new EnumMap<>(Direction.class);
        this.radius = radius;

        float min = 0.5f - radius;
        float max = 0.5f + radius;
        float edgeMin = 0.0625f;
        float edgeMax = 0.9375f;
        float centerStart = this.centerStart();
        float centerEnd = this.centerEnd();
        float crossSectionWidth = this.crossSectionWidth();

        MutableMesh meshBuilder = Renderer.get().mutableMesh();
        QuadEmitter emitter = meshBuilder.emitter();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            emitter
                    .square(direction, min, edgeMin, max, min, min)
                    .uv(0, 0, centerEnd)
                    .uv(1, 0, 15)
                    .uv(2, crossSectionWidth, 15)
                    .uv(3, crossSectionWidth, centerEnd)
                    .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                    .color(-1, -1, -1, -1).emit();
        }
        this.emitCapQuad(emitter, Direction.DOWN, min, min, max, max, edgeMin);
        this.meshes.put(Direction.DOWN, meshBuilder.immutableCopy());
        meshBuilder.clear();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            emitter
                    .square(direction, min, max, max, edgeMax, min)
                    .uv(0, 0, 1)
                    .uv(1, 0, centerStart)
                    .uv(2, crossSectionWidth, centerStart)
                    .uv(3, crossSectionWidth, 1)
                    .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                    .color(-1, -1, -1, -1).emit();
        }
        this.emitCapQuad(emitter, Direction.UP, min, min, max, max, edgeMin);
        this.meshes.put(Direction.UP, meshBuilder.immutableCopy());
        meshBuilder.clear();

        emitter
                .square(Direction.WEST, edgeMin, min, min, max, min)
                .uv(0, 0, 1)
                .uv(1, crossSectionWidth, 1)
                .uv(2, crossSectionWidth, centerStart)
                .uv(3, 0, centerStart)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.UP, min, max, max, edgeMax, min)
                .uv(0, 0, 1)
                .uv(1, 0, centerStart)
                .uv(2, crossSectionWidth, centerStart)
                .uv(3, crossSectionWidth, 1)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.EAST, max, min, edgeMax, max, min)
                .uv(0, 0, centerEnd)
                .uv(1, crossSectionWidth, centerEnd)
                .uv(2, crossSectionWidth, 15)
                .uv(3, 0, 15)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.DOWN, min, edgeMin, max, min, min)
                .uv(0, 0, centerEnd)
                .uv(1, 0, 15)
                .uv(2, crossSectionWidth, 15)
                .uv(3, crossSectionWidth, centerEnd)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        this.emitCapQuad(emitter, Direction.NORTH, min, min, max, max, edgeMin);
        this.meshes.put(Direction.NORTH, meshBuilder.immutableCopy());
        meshBuilder.clear();

        emitter
                .square(Direction.WEST, max, min, edgeMax, max, min)
                .uv(0, 0, centerEnd)
                .uv(1, crossSectionWidth, centerEnd)
                .uv(2, crossSectionWidth, 15)
                .uv(3, 0, 15)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.EAST, edgeMin, min, min, max, min)
                .uv(0, 0, 1)
                .uv(1, crossSectionWidth, 1)
                .uv(2, crossSectionWidth, centerStart)
                .uv(3, 0, centerStart)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.UP, min, edgeMin, max, min, min)
                .uv(0, 0, centerEnd)
                .uv(1, 0, 15)
                .uv(2, crossSectionWidth, 15)
                .uv(3, crossSectionWidth, centerEnd)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.DOWN, min, max, max, edgeMax, min)
                .uv(0, 0, 1)
                .uv(1, 0, centerStart)
                .uv(2, crossSectionWidth, centerStart)
                .uv(3, crossSectionWidth, 1)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        this.emitCapQuad(emitter, Direction.SOUTH, min, min, max, max, edgeMin);
        this.meshes.put(Direction.SOUTH, meshBuilder.immutableCopy());
        meshBuilder.clear();

        emitter
                .square(Direction.NORTH, edgeMin, min, min, max, min)
                .uv(0, 0, 1)
                .uv(1, crossSectionWidth, 1)
                .uv(2, crossSectionWidth, centerStart)
                .uv(3, 0, centerStart)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.SOUTH, max, min, edgeMax, max, min)
                .uv(0, 0, centerEnd)
                .uv(1, crossSectionWidth, centerEnd)
                .uv(2, crossSectionWidth, 15)
                .uv(3, 0, 15)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.UP, max, min, edgeMax, max, min)
                .uv(0, crossSectionWidth, centerEnd)
                .uv(1, 0, centerEnd)
                .uv(2, 0, 15)
                .uv(3, crossSectionWidth, 15)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.DOWN, max, min, edgeMax, max, min)
                .uv(0, crossSectionWidth, centerEnd)
                .uv(1, 0, centerEnd)
                .uv(2, 0, 15)
                .uv(3, crossSectionWidth, 15)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        this.emitCapQuad(emitter, Direction.EAST, min, min, max, max, edgeMin);
        this.meshes.put(Direction.EAST, meshBuilder.immutableCopy());
        meshBuilder.clear();

        emitter
                .square(Direction.NORTH, max, min, edgeMax, max, min)
                .uv(0, 0, centerEnd)
                .uv(1, crossSectionWidth, centerEnd)
                .uv(2, crossSectionWidth, 15)
                .uv(3, 0, 15)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.SOUTH, edgeMin, min, min, max, min)
                .uv(0, 0, 1)
                .uv(1, crossSectionWidth, 1)
                .uv(2, crossSectionWidth, centerStart)
                .uv(3, 0, centerStart)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.UP, edgeMin, min, min, max, min)
                .uv(0, crossSectionWidth, 1)
                .uv(1, 0, 1)
                .uv(2, 0, centerStart)
                .uv(3, crossSectionWidth, centerStart)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        emitter
                .square(Direction.DOWN, edgeMin, min, min, max, min)
                .uv(0, crossSectionWidth, 1)
                .uv(1, 0, 1)
                .uv(2, 0, centerStart)
                .uv(3, crossSectionWidth, centerStart)
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
        this.emitCapQuad(emitter, Direction.WEST, min, min, max, max, edgeMin);
        this.meshes.put(Direction.WEST, meshBuilder.immutableCopy());
        meshBuilder.clear();
    }

    private void emitCapQuad(QuadEmitter emitter, Direction direction, float minX, float minY, float maxX, float maxY, float depth) {
        emitter
                .square(direction, minX, minY, maxX, maxY, depth)
                .uv(0, this.capU(minX), this.capV(minY))
                .uv(1, this.capU(minX), this.capV(maxY))
                .uv(2, this.capU(maxX), this.capV(maxY))
                .uv(3, this.capU(maxX), this.capV(minY))
                .materialBake(this.sprite, MutableQuadView.BAKE_ROTATE_NONE)
                .color(-1, -1, -1, -1).emit();
    }

    private float capU(float value) {
        return (value - (0.5f - this.radius)) * 16.0f;
    }

    private float capV(float value) {
        return value * 16.0f;
    }

    private float centerStart() {
        return (0.5f - this.radius) * 16.0f;
    }

    private float centerEnd() {
        return (0.5f + this.radius) * 16.0f;
    }

    private float crossSectionWidth() {
        return this.centerEnd() - this.centerStart();
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cull) {
        if (blockView.getBlockEntity(pos) instanceof Connected connected) {
            Direction facing = state.getValue(BlockStateProperties.FACING);
            if (!connected.isConnected(facing)) {
                this.meshes.get(facing).outputTo(emitter);
            }
        } else {
            Constant.LOGGER.warn("Walkway center model loaded for block that's not a Connected entity");
        }
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.sprite;
    }

    @Override
    public int materialFlags() {
        return BakedQuad.FLAG_TRANSLUCENT;
    }
}
