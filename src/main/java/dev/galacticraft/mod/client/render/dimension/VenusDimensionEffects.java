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

import dev.galacticraft.mod.particle.GCParticleTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public final class VenusDimensionEffects {
    public static final VenusDimensionEffects INSTANCE = new VenusDimensionEffects();
    private int rainSoundTime;

    private VenusDimensionEffects() {
    }

    public void tickRain(@NotNull ClientLevel level, Camera camera, long ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        int radius = minecraft.options.weatherRadius().get();
        float rainLevel = level.getRainLevel(1.0F);
        float rainStrength = rainLevel / (radius > 5 ? 1.0F : 2.0F);
        if (!(rainStrength <= 0.0F)) {
            RandomSource random = RandomSource.create(ticks * 312987231L);
            BlockPos cameraPos = BlockPos.containing(camera.position());
            BlockPos below = null;
            int particleAmount = (int) (100.0F * rainStrength * rainStrength) / (minecraft.options.particles().get() == ParticleStatus.DECREASED ? 2 : 1);

            for (int j = 0; j < particleAmount; ++j) {
                int localX = random.nextInt((radius * 2) + 1) - radius;
                int localZ = random.nextInt((radius * 2) + 1) - radius;
                BlockPos height = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, cameraPos.offset(localX, 0, localZ));
                if (height.getY() > level.getMinY() && height.getY() <= cameraPos.getY() + 10 && height.getY() >= cameraPos.getY() - 10) {
                    if (level.getPrecipitationAt(height) == Biome.Precipitation.RAIN) {
                        below = height.below();
                        if (minecraft.options.particles().get() == ParticleStatus.MINIMAL) {
                            break;
                        }

                        double xOffset = random.nextDouble();
                        double zOffset = random.nextDouble();
                        BlockState blockState = level.getBlockState(below);
                        FluidState fluidState = level.getFluidState(below);
                        VoxelShape shape = blockState.getCollisionShape(level, below);
                        double baseYOff = shape.max(Direction.Axis.Y, xOffset, zOffset);
                        double fluidHeight = fluidState.getHeight(level, below);
                        double yOffset = Math.max(baseYOff, fluidHeight);
                        SimpleParticleType simpleParticleType = fluidState.is(FluidTags.LAVA) || blockState.is(Blocks.MAGMA_BLOCK) || CampfireBlock.isLitCampfire(blockState)
                                ? ParticleTypes.SMOKE
                                : GCParticleTypes.SPLASH_VENUS;
                        level.addParticle(simpleParticleType, (double) below.getX() + xOffset, (double) below.getY() + yOffset, (double) below.getZ() + zOffset, 0.0, 0.0, 0.0);
                    }
                }
            }

            if (getSoundInterval(rainLevel) > 0) {
                if (below != null && random.nextInt(getSoundInterval(rainLevel)) < this.rainSoundTime++) {
                    playWeatherSounds(level, below, cameraPos, random);
                }
            } else if (below != null && 0 < rainSoundTime++) {
                playWeatherSounds(level, below, cameraPos, random);
            }
        }

    }

    public void playWeatherSounds(ClientLevel level, BlockPos below, BlockPos cameraPos, RandomSource random) {
        this.rainSoundTime = 0;
        if (below.getY() > cameraPos.getY() + 1
                && level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, cameraPos).getY() > Mth.floor((float) cameraPos.getY())) {
            level.playLocalSound(below, SoundEvents.LAVA_EXTINGUISH, SoundSource.WEATHER, 0.025F, 0.6F + random.nextFloat() * 0.2F, false);
        } else {
            level.playLocalSound(below, SoundEvents.LAVA_EXTINGUISH, SoundSource.WEATHER, 0.04F, 0.8F + random.nextFloat() * 0.06F + random.nextFloat() * 0.06F, false);
        }
    }

    public int getSoundInterval(float rainStrength) {
        int result = 80 - (int) (rainStrength * 88F);
        return result > 0 ? result : 0;
    }
}
