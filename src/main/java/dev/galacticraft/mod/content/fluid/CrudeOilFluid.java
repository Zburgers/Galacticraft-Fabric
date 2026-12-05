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

package dev.galacticraft.mod.content.fluid;

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.particle.GCParticleTypes;
import dev.galacticraft.mod.tag.GCFluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;

public abstract class CrudeOilFluid extends GCFluid {
    protected CrudeOilFluid() {
        super(false, true, 2, 1, 30, 100);
    }

    @Override
    public Fluid getFlowing() {
        return GCFluids.FLOWING_CRUDE_OIL;
    }

    @Override
    public Fluid getSource() {
        return GCFluids.CRUDE_OIL;
    }

    @Override
    public ParticleOptions getDripParticle() {
        return GCParticleTypes.DRIPPING_CRUDE_OIL;
    }

    @Override
    protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects) {
        if (!(level instanceof ServerLevel) || !(entity instanceof LivingEntity living)
                || entity instanceof Player player && player.isCreative()) {
            return;
        }
        // Keep the original block-relative threshold for animals standing on a fluidlogged grating.
        if (level.getFluidState(entity.blockPosition().above(Mth.floor(entity.getEyeHeight()))).is(GCFluidTags.OIL)) {
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60));
        }
    }

    @Override
    public Item getBucket() {
        return GCItems.CRUDE_OIL_BUCKET;
    }

    @Override
    protected LiquidBlock getBlock() {
        return GCBlocks.CRUDE_OIL;
    }

    public static class Still extends CrudeOilFluid {
        @Override
        public boolean isStill() {
            return true;
        }
    }

    public static class Flowing extends CrudeOilFluid {
        @Override
        public boolean isStill() {
            return false;
        }
    }
}
