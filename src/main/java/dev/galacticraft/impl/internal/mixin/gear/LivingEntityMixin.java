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

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.galacticraft.api.accessor.GearInventoryProvider;
import dev.galacticraft.api.entity.attribute.GcApiEntityAttributes;
import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.api.item.Accessory;
import dev.galacticraft.impl.internal.fabric.GalacticraftAPI;
import dev.galacticraft.impl.network.s2c.GearInvPayload;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.block.special.CryogenicChamberBlock;
import dev.galacticraft.mod.content.block.special.CryogenicChamberPart;
import dev.galacticraft.mod.content.entity.vehicle.LanderEntity;
import dev.galacticraft.mod.content.item.InfiniteOxygenTankItem;
import dev.galacticraft.mod.tag.GCFluidTags;
import dev.galacticraft.mod.tag.GCItemTags;
import dev.galacticraft.mod.world.inventory.GearInventory;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

import static dev.galacticraft.mod.content.entity.damage.GCDamageTypes.SUFFOCATION;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements GearInventoryProvider {

    @Unique
    @SuppressWarnings("WrongEntityDataParameterClass")
    private static final EntityDataAccessor<Boolean> DATA_HAS_MASK_ID = SynchedEntityData.defineId(
            LivingEntity.class, EntityDataSerializers.BOOLEAN
    );

    @Unique
    @SuppressWarnings("WrongEntityDataParameterClass")
    private static final EntityDataAccessor<Boolean> DATA_HAS_GEAR_ID = SynchedEntityData.defineId(
            LivingEntity.class, EntityDataSerializers.BOOLEAN
    );

    @Unique
    @SuppressWarnings("WrongEntityDataParameterClass")
    private static final EntityDataAccessor<String> DATA_TANK_1_SIZE_ID = SynchedEntityData.defineId(
            LivingEntity.class, EntityDataSerializers.STRING
    );

    @Unique
    @SuppressWarnings("WrongEntityDataParameterClass")
    private static final EntityDataAccessor<String> DATA_TANK_2_SIZE_ID = SynchedEntityData.defineId(
            LivingEntity.class, EntityDataSerializers.STRING
    );

    public LivingEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Unique private int lastHurtBySuffocationTimestamp;

    @Shadow
    protected abstract int increaseAirSupply(int air);

    @Shadow
    protected abstract int decreaseAirSupply(int air);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void gc$defineOxygenSetupData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(DATA_HAS_MASK_ID, false);
        builder.define(DATA_HAS_GEAR_ID, false);
        builder.define(DATA_TANK_1_SIZE_ID, "");
        builder.define(DATA_TANK_2_SIZE_ID, "");
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), cancellable = true)
    protected void galacticraft$readOxygenSetupData(ValueInput saveInput, CallbackInfo ci) {
        this.entityData.set(DATA_HAS_MASK_ID, saveInput.getBooleanOr(Constant.Nbt.HAS_MASK, false));
        this.entityData.set(DATA_HAS_GEAR_ID, saveInput.getBooleanOr(Constant.Nbt.HAS_GEAR, false));
        this.entityData.set(DATA_TANK_1_SIZE_ID, saveInput.getStringOr(Constant.Nbt.OXYGEN_TANK_1, ""));
        this.entityData.set(DATA_TANK_2_SIZE_ID, saveInput.getStringOr(Constant.Nbt.OXYGEN_TANK_2, ""));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), cancellable = true)
    protected void galacticraft$addOxygenSetupData(ValueOutput saveOutput, CallbackInfo ci) {
        saveOutput.putBoolean(Constant.Nbt.HAS_MASK, this.galacticraft$hasMask());
        saveOutput.putBoolean(Constant.Nbt.HAS_GEAR, this.galacticraft$hasGear());
        saveOutput.putString(Constant.Nbt.OXYGEN_TANK_1, this.galacticraft$tankSize(0));
        saveOutput.putString(Constant.Nbt.OXYGEN_TANK_2, this.galacticraft$tankSize(1));
    }

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;increaseAirSupply(I)I", ordinal = 1))
    private int galacticraft$pauseAirRecoveryInVacuum(int recovered) {
        LivingEntity entity = (LivingEntity) (Object) this;
        return galacticraft$needsBreathingEquipment(entity) ? this.getAirSupply() : recovered;
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void galacticraft$checkAtmosphericOxygen(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(this.level() instanceof ServerLevel level) || !entity.isAlive()) return;
        if (!galacticraft$needsBreathingEquipment(entity) || this.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) {
            this.lastHurtBySuffocationTimestamp = this.tickCount;
            return;
        }

        if (galacticraft$consumeTankOxygen(entity.galacticraft$oxygenConsumptionRate())) {
            this.setAirSupply(this.increaseAirSupply(this.getAirSupply()));
            this.lastHurtBySuffocationTimestamp = this.tickCount;
            return;
        }

        int air = this.decreaseAirSupply(this.getAirSupply());
        this.setAirSupply(air <= -20 ? 0 : air);
        if (air <= -20 || this.tickCount - this.lastHurtBySuffocationTimestamp > 20) {
            this.lastHurtBySuffocationTimestamp = this.tickCount;
            entity.hurtServer(level, this.damageSources().source(SUFFOCATION), air <= -20 ? 2.0F : 1.0F);
        }
    }

    @Unique
    private boolean galacticraft$needsBreathingEquipment(LivingEntity entity) {
        if (entity.galacticraft$oxygenConsumptionRate() == 0
                || entity instanceof Player player && player.getAbilities().invulnerable
                || entity.getVehicle() instanceof LanderEntity || entity.isInCryoSleep()) return false;

        var eyePos = net.minecraft.core.BlockPos.containing(entity.getEyePosition());
        var fluid = entity.level().getFluidState(eyePos);
        if (fluid.is(GCFluidTags.NON_BREATHABLE) && !fluid.is(net.minecraft.tags.FluidTags.WATER)
                && entity.getEyeY() < eyePos.getY() + fluid.getHeight(entity.level(), eyePos)) return true;

        var attribute = entity.getAttribute(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE);
        return (attribute == null || attribute.getValue() < 0.99D) && !entity.level().isBreathable(eyePos);
    }

    @Inject(method = "decreaseAirSupply", at = @At("HEAD"), cancellable = true)
    private void galacticraft$breatheUnderwater(int air, CallbackInfoReturnable<Integer> cir) {
        long rate = ((LivingEntity) (Object) this).galacticraft$oxygenConsumptionRate();
        if (rate != 0 && this.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && galacticraft$consumeTankOxygen(rate)) {
            cir.setReturnValue(this.increaseAirSupply(air));
        }
    }

    @Unique
    private boolean galacticraft$consumeTankOxygen(long rate) {
        if (!this.galacticraft$hasMaskAndGear()) return false;

        ContainerStorage tanks = ContainerStorage.of(this.galacticraft$getOxygenTanks(), null);
        for (int i = 0; i < tanks.getSlotCount(); i++) {
            var slot = tanks.getSlot(i);
            if (slot.getResource().getItem() instanceof InfiniteOxygenTankItem) return true;
            Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(slot).find(FluidStorage.ITEM);
            if (storage != null) {
                try (Transaction transaction = Transaction.openOuter()) {
                    if (storage.extract(FluidVariant.of(Gases.OXYGEN), rate, transaction) > 0) {
                        transaction.commit();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Inject(method = "tick", at = @At(value = "RETURN"))
    private void tickAccessories(CallbackInfo ci) {
        LivingEntity thisEntity = ((LivingEntity) (Object) this);
        for (int i = 0; i < this.galacticraft$getAccessories().getContainerSize(); i++) {
            ItemStack stack = this.galacticraft$getAccessories().getItem(i);
            if (stack.getItem() instanceof Accessory accessory) {
                accessory.tick(thisEntity);
            }
        }
    }

    @Inject(method = "dropEquipment", at = @At(value = "RETURN"))
    private void galacticraft_dropGearInventory(ServerLevel level, CallbackInfo ci) {
        if (!level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
            Container gearInv = this.galacticraft$getGearInv();
            for (int i = 0; i < gearInv.getContainerSize(); ++i) {
                ItemStack itemStack = gearInv.getItem(i);
                gearInv.setItem(i, ItemStack.EMPTY);
                if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                    //noinspection ConstantConditions
                    if (((Object) this) instanceof Player player) {
                        player.drop(itemStack, true, false);
                    } else {
                        this.spawnAtLocation(level, itemStack);
                    }
                }
            }
        }
    }

    @Inject(method = "canFreeze", at = @At(value = "HEAD"), cancellable = true)
    private void galacticraft_canFreezeThermalPadding(CallbackInfoReturnable<Boolean> cir) {
        Container inv = this.galacticraft$getThermalArmor();
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            if (inv.getItem(slot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }

    @Override
    public void galacticraft$onEquipAccessory(ItemStack previous, ItemStack incoming) {
        if ((incoming.isEmpty() && previous.isEmpty()) || ItemStack.isSameItemSameComponents(previous, incoming) || this.firstTick) {
            return;
        }
        if (!this.level().isClientSide() && !this.isSpectator() && !this.isSilent() && incoming.getItem() instanceof Accessory accessory) {
            this.level().playSeededSound(null, this.getX(), this.getY(), this.getZ(), accessory.getEquipSound(), this.getSoundSource(), 1.0f, 1.0f, this.random.nextLong());
        }
    }

    @Override
    public SimpleContainer galacticraft_createGearInventory() {
        SimpleContainer inv = new GearInventory(this::syncGearToClients);
        this.syncGearToClients(inv);
        return inv;
    }

    @Unique
    private void syncGearToClients(Container inventory) {
        if (this.level().isClientSide()) {
            return;
        }

        this.entityData.set(DATA_HAS_MASK_ID, inventory.getItem(0).is(GCItemTags.OXYGEN_MASKS));
        this.entityData.set(DATA_HAS_GEAR_ID, inventory.getItem(1).is(GCItemTags.OXYGEN_GEAR));

        Container tankInv = this.galacticraft$getOxygenTanks();
        if (tankInv != null) {
            if (tankInv.getContainerSize() > 0) {
                ItemStack itemStack = tankInv.getItem(0);
                String tankSize = "";
                if (itemStack.is(GCItemTags.OXYGEN_TANKS)) {
                    tankSize = itemStack.getItem().builtInRegistryHolder().key().identifier().getPath();
                }
                this.entityData.set(DATA_TANK_1_SIZE_ID, tankSize);
            }

            if (tankInv.getContainerSize() > 1) {
                ItemStack itemStack = tankInv.getItem(1);
                String tankSize = "";
                if (itemStack.is(GCItemTags.OXYGEN_TANKS)) {
                    tankSize = itemStack.getItem().builtInRegistryHolder().key().identifier().getPath();
                }
                this.entityData.set(DATA_TANK_2_SIZE_ID, tankSize);
            }
        }

        ItemStack[] stacks = new ItemStack[inventory.getContainerSize()];
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            stacks[i] = inventory.getItem(i);
        }
        LivingEntity entity = (LivingEntity) (Object) this;

        if (!(entity instanceof ServerPlayer player) || player.connection != null) {
            GearInvPayload payload = new GearInvPayload(entity.getId(), stacks);

            Collection<ServerPlayer> tracking = PlayerLookup.tracking(entity);
            if (entity instanceof ServerPlayer player && !tracking.contains(player)) {
                ServerPlayNetworking.send(player, payload);
            }
            for (ServerPlayer remote : tracking) {
                ServerPlayNetworking.send(remote, payload);
            }
        }
    }

    @Override
    public Container galacticraft$getGearInv() {
        return GalacticraftAPI.EMPTY_INV;
    }

    @Override
    public Container galacticraft$getOxygenTanks() {
        return GalacticraftAPI.EMPTY_INV;
    }

    @Override
    public Container galacticraft$getThermalArmor() {
        return GalacticraftAPI.EMPTY_INV;
    }

    @Override
    public Container galacticraft$getAccessories() {
        return GalacticraftAPI.EMPTY_INV;
    }

    @Override
    public boolean galacticraft$hasMask() {
        return this.entityData.get(DATA_HAS_MASK_ID);
    }

    @Override
    public boolean galacticraft$hasGear() {
        return this.entityData.get(DATA_HAS_GEAR_ID);
    }

    @Override
    public String galacticraft$tankSize(int i) {
        switch (i) {
            case 0:
                return this.entityData.get(DATA_TANK_1_SIZE_ID);
            case 1:
                return this.entityData.get(DATA_TANK_2_SIZE_ID);
            default:
                return "";
        }
    }

    @Override
    public long galacticraft$oxygenConsumptionRate() {
        return Galacticraft.CONFIG.playerOxygenConsumptionRate();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
    private void galacticraft_writeGearInventory(ValueOutput saveOutput, CallbackInfo ci) {
        this.galacticraft$saveGear(saveOutput);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void galacticraft_readGearInventory(ValueInput saveInput, CallbackInfo ci) {
        this.galacticraft$loadGear(saveInput);
    }

}