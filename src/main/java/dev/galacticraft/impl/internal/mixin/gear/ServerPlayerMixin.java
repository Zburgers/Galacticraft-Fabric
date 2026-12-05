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

package dev.galacticraft.impl.internal.mixin.gear;

import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import dev.galacticraft.api.accessor.GearInventoryProvider;
import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.impl.internal.inventory.MappedInventory;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.accessor.ShoulderParrotGear;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.GCAccessorySlots;
import dev.galacticraft.mod.world.inventory.GearInventory;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.galacticraft.mod.content.GCAccessorySlots.*;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements GearInventoryProvider, ShoulderParrotGear {
    @Shadow public abstract CompoundTag getShoulderEntityLeft();
    @Shadow public abstract CompoundTag getShoulderEntityRight();
    @Shadow protected abstract void setShoulderEntityLeft(CompoundTag tag);
    @Shadow protected abstract void setShoulderEntityRight(CompoundTag tag);
    @Shadow private void respawnEntityOnShoulder(CompoundTag tag) {
        throw new AssertionError();
    }

    private final @Unique SimpleContainer gearInv = this.galacticraft_createGearInventory();
    private final @Unique Container tankInv = MappedInventory.create(this.gearInv, OXYGEN_TANK_1_SLOT, OXYGEN_TANK_2_SLOT);
    private final @Unique Container thermalArmorInv = MappedInventory.create(this.gearInv, THERMAL_ARMOR_SLOT_START, THERMAL_ARMOR_SLOT_START + 1, THERMAL_ARMOR_SLOT_START + 2, THERMAL_ARMOR_SLOT_START + 3);
    private final @Unique Container accessoryInv = MappedInventory.create(this.gearInv, OXYGEN_MASK_SLOT, OXYGEN_GEAR_SLOT, ACCESSORY_SLOT_START, ACCESSORY_SLOT_START + 1, ACCESSORY_SLOT_START + 2, ACCESSORY_SLOT_START + 3);

    ServerPlayerMixin() {
        super(null, null);
    }

    @Inject(method = "setShoulderEntityLeft", at = @At("TAIL"))
    private void galacticraft$syncLeftShoulderGear(CompoundTag tag, CallbackInfo ci) {
        this.galacticraft$setShoulderGear(true, ShoulderParrotGear.encode(tag));
    }

    @Inject(method = "setShoulderEntityRight", at = @At("TAIL"))
    private void galacticraft$syncRightShoulderGear(CompoundTag tag, CallbackInfo ci) {
        this.galacticraft$setShoulderGear(false, ShoulderParrotGear.encode(tag));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void galacticraft_parrotOxygenCheck(CallbackInfo ci) {
        CompoundTag left = this.getShoulderEntityLeft();
        CompoundTag right = this.getShoulderEntityRight();
        if ((left.isEmpty() && right.isEmpty())
                || this.level().isBreathable(this.blockPosition().relative(Direction.UP, (int) Math.floor(this.getEyeHeight())))) {
            return;
        }

        long rate = Galacticraft.CONFIG.parrotOxygenConsumptionRate();
        if (!left.isEmpty()) {
            this.setShoulderEntityLeft(this.galacticraft$consumeShoulderOxygen(left, rate));
        }
        if (!right.isEmpty()) {
            this.setShoulderEntityRight(this.galacticraft$consumeShoulderOxygen(right, rate));
        }
    }

    @Unique
    private CompoundTag galacticraft$consumeShoulderOxygen(CompoundTag parrot, long rate) {
        if (rate <= 0) {
            return parrot;
        }
        GearInventory gear = new GearInventory();
        gear.load(TagValueInput.create(ProblemReporter.DISCARDING, this.registryAccess(), parrot));
        Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(
                ContainerStorage.of(gear, null).getSlot(GCAccessorySlots.OXYGEN_TANK_1_SLOT)).find(FluidStorage.ITEM);
        if (storage == null) {
            return parrot;
        }

        try (Transaction transaction = Transaction.openOuter()) {
            if (storage.extract(FluidVariant.of(Gases.OXYGEN), rate, transaction) > 0) {
                transaction.commit();
                TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, this.registryAccess());
                gear.save(output);
                parrot.merge(output.buildResult());
                return parrot;
            }
        }
        this.respawnEntityOnShoulder(parrot);
        return new CompoundTag();
    }

    @Override
    public SimpleContainer galacticraft$getGearInv() {
        return this.gearInv;
    }

    @Override
    public Container galacticraft$getOxygenTanks() {
        return this.tankInv;
    }

    @Override
    public Container galacticraft$getThermalArmor() {
        return this.thermalArmorInv;
    }

    @Override
    public Container galacticraft$getAccessories() {
        return this.accessoryInv;
    }

}