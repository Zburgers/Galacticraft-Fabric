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

import dev.galacticraft.api.entity.IgnoreShift;
import dev.galacticraft.api.rocket.RocketData;
import dev.galacticraft.mod.accessor.ServerPlayerAccessor;
import dev.galacticraft.mod.content.block.special.CryogenicChamberBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends LivingEntityMixin implements ServerPlayerAccessor {
    @Unique
    private @Nullable RocketData rocketData = null;

    @Unique
    private boolean celestialActive = false;

    @Unique
    private boolean isRideTick = false;

    /**
     * Dimension found in the player's NBT when the player was loaded.
     *
     * <p>We keep this temporarily so the JOIN event can determine whether the
     * world no longer exists without trying to teleport while NBT is still being
     * deserialized.</p>
     */
    @Unique
    private @Nullable Identifier galacticraft$savedLoginDimension = null;

    public ServerPlayerMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean galacticraft$isCelestialScreenActive() {
        return this.celestialActive;
    }

    @Override
    public void galacticraft$closeCelestialScreen() {
        this.celestialActive = false;
        this.rocketData = null;
    }

    @Override
    public @Nullable RocketData galacticraft$getCelestialScreenState() {
        return this.rocketData;
    }

    @Override
    public void galacticraft$openCelestialScreen(@Nullable RocketData data) {
        this.celestialActive = true;
        this.rocketData = data;
    }

    @Override
    public @Nullable Identifier galacticraft$getSavedLoginDimension() {
        return this.galacticraft$savedLoginDimension;
    }

    @Override
    public void galacticraft$clearSavedLoginDimension() {
        this.galacticraft$savedLoginDimension = null;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void writeCelestialData(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("CelestialActive", this.celestialActive);
        output.storeNullable("CelestialState", RocketData.CODEC, this.rocketData);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void readCelestialData(ValueInput input, CallbackInfo ci) {
        this.celestialActive = input.getBooleanOr("CelestialActive", false);
        this.rocketData = input.read("CelestialState", RocketData.CODEC).orElse(null);
        this.galacticraft$savedLoginDimension = input.read("Dimension", Identifier.CODEC).orElse(null);
    }

    @Inject(method = "rideTick", at = @At("HEAD"))
    private void rideTickStart(CallbackInfo ci) {
        this.isRideTick = true;
    }

    @Inject(method = "rideTick", at = @At("TAIL"))
    private void rideTickEnd(CallbackInfo ci) {
        this.isRideTick = false;
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
    private void canStopRiding(CallbackInfo ci) {
        Entity vehicle = getVehicle();

        if (isRideTick
                && vehicle instanceof IgnoreShift ignoreShift
                && ignoreShift.shouldIgnoreShiftExit()) {
            ci.cancel();
        }
    }

    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(
            method = "startSleepInBed",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeSystem;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/core/BlockPos;)Ljava/lang/Object;"))
    private Object galacticraft$allowCryogenicSleep(Object original) {
        if (!this.isInCryoSleep()) return original;
        return new net.minecraft.world.attribute.BedRule(net.minecraft.world.attribute.BedRule.Rule.ALWAYS,
                net.minecraft.world.attribute.BedRule.Rule.NEVER, false, java.util.Optional.empty());
    }

    @Inject(method = "bedBlocked", at = @At("HEAD"), cancellable = true)
    private void checkIfCryoBedBlocked(
            BlockPos sleepingPos,
            Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        BlockPos basePos = sleepingPos.below();

        if (this.level()
                .getBlockState(basePos)
                .getBlock() instanceof CryogenicChamberBlock) {
            cir.setReturnValue(
                    !this.gc$freeAt(basePos.relative(direction))
                            || !this.gc$freeAt(sleepingPos.relative(direction))
            );
        }
    }

    @Unique
    private boolean gc$freeAt(BlockPos blockPos) {
        return !this.level()
                .getBlockState(blockPos)
                .isSuffocating(this.level(), blockPos);
    }
}