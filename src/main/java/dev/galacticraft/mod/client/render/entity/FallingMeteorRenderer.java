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

package dev.galacticraft.mod.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.content.block.environment.FallenMeteorBlock;
import dev.galacticraft.mod.content.entity.FallingMeteorEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.FallingBlockRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

import static dev.galacticraft.mod.content.GCBlocks.FALLEN_METEOR;

@Environment(EnvType.CLIENT)
public class FallingMeteorRenderer extends EntityRenderer<FallingMeteorEntity, FallingMeteorRenderer.State> {
    private static final BlockState METEOR_BLOCK_STATE = FALLEN_METEOR.defaultBlockState().setValue(FallenMeteorBlock.HEAT, 5);

    public FallingMeteorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 1.0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FallingMeteorEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.scale = entity.getSize() * 0.5F;
        state.pitch = entity.getViewXRot(partialTick);
        state.yaw = entity.getViewYRot(partialTick);
        var moving = state.movingBlockRenderState;
        moving.randomSeedPos = entity.blockPosition();
        moving.blockPos = entity.blockPosition();
        moving.blockState = METEOR_BLOCK_STATE;
        if (entity.level() instanceof ClientLevel clientLevel) {
            moving.biome = clientLevel.getBiome(moving.blockPos);
            moving.cardinalLighting = clientLevel.cardinalLighting();
            moving.lightEngine = clientLevel.getLightEngine();
        }
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotationDegrees(state.yaw));
        matrices.mulPose(Axis.XP.rotationDegrees(state.pitch));
        matrices.scale(state.scale, state.scale, state.scale);
        matrices.translate(-0.5, -0.25, -0.5);
        collector.submitMovingBlock(matrices, state.movingBlockRenderState, state.outlineColor);
        matrices.popPose();
        super.submit(state, matrices, collector, camera);
    }

    public static final class State extends FallingBlockRenderState {
        float scale;
        float pitch;
        float yaw;
    }
}
