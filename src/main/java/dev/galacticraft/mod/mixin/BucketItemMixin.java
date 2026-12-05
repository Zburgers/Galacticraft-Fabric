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

package dev.galacticraft.mod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.galacticraft.mod.api.block.FluidLoggable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(BucketItem.class)
abstract class BucketItemMixin {
    @Shadow @Final protected Fluid content;
    @Shadow protected abstract void playEmptySound(LivingEntity user, LevelAccessor level, BlockPos pos);

    @Inject(method = "emptyContents", at = @At("HEAD"), cancellable = true)
    private void galacticraft$fillFluidLoggable(LivingEntity user, Level level, BlockPos pos,
                                               BlockHitResult hit, CallbackInfoReturnable<Boolean> cir) {
        var state = level.getBlockState(pos);
        if (this.content instanceof FlowingFluid fluid && (user == null || !user.isShiftKeyDown())
                && state.getBlock() instanceof FluidLoggable container
                && container.canPlaceLiquid(user, level, pos, state, fluid)
                && container.placeLiquid(level, pos, state, fluid.getSource(false))) {
            this.playEmptySound(user, level, pos);
            cir.setReturnValue(true);
        }
    }

    @WrapOperation(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/BucketItem;emptyContents(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;)Z"))
    private boolean galacticraft$targetFluidLoggable(BucketItem bucket, LivingEntity user, Level level, BlockPos pos,
                                                    BlockHitResult hit, Operation<Boolean> original) {
        BlockPos clicked = hit.getBlockPos();
        if (this.content instanceof FlowingFluid && !user.isShiftKeyDown()
                && level.getBlockState(clicked).getBlock() instanceof FluidLoggable) {
            pos = clicked;
        }
        return original.call(bucket, user, level, pos, hit);
    }

    @WrapOperation(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/BucketPickup;getPickupSound()Ljava/util/Optional;"))
    private Optional<SoundEvent> galacticraft$useFluidPickupSound(BucketPickup pickup, Operation<Optional<SoundEvent>> original,
                                                                 @Local(ordinal = 0) BlockState clicked) {
        return pickup instanceof FluidLoggable ? clicked.getFluidState().getType().getPickupSound() : original.call(pickup);
    }
}
