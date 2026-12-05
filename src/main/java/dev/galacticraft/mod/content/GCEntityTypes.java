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

package dev.galacticraft.mod.content;

import dev.galacticraft.api.entity.attribute.GcApiEntityAttributes;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Constant.Entity;
import dev.galacticraft.mod.content.entity.*;
import dev.galacticraft.mod.content.entity.boss.SkeletonBoss;
import dev.galacticraft.mod.content.entity.evolved.*;
import dev.galacticraft.mod.content.entity.moon.*;
import dev.galacticraft.mod.content.entity.vehicle.Buggy;
import dev.galacticraft.mod.content.entity.vehicle.LanderEntity;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class GCEntityTypes {
    public static final GCRegistry<EntityType<?>> ENTITIES = new GCRegistry<>(BuiltInRegistries.ENTITY_TYPE);
    public static final EntityType<MoonVillagerEntity> MOON_VILLAGER = ENTITIES.registerFactory(Entity.MOON_VILLAGER, key -> EntityType.Builder.of(MoonVillagerEntity::new, MobCategory.MISC)
            .noLootTable()
            .sized(0.6F, 2.5F)
            .eyeHeight(1.72F)
            .clientTrackingRange(10)
            .build(key));
    public static final EntityType<EvolvedZombieEntity> EVOLVED_ZOMBIE = ENTITIES.registerFactory(Entity.EVOLVED_ZOMBIE, key -> EntityType.Builder.of(EvolvedZombieEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.74F)
            .passengerAttachments(2.0125F)
            .ridingOffset(-0.7F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedCreeperEntity> EVOLVED_CREEPER = ENTITIES.registerFactory(Entity.EVOLVED_CREEPER, key -> EntityType.Builder.of(EvolvedCreeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedSkeletonEntity> EVOLVED_SKELETON = ENTITIES.registerFactory(Entity.EVOLVED_SKELETON, key -> EntityType.Builder.of(EvolvedSkeletonEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.99F)
            .eyeHeight(1.74F)
            .ridingOffset(-0.7F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedSpiderEntity> EVOLVED_SPIDER = ENTITIES.registerFactory(Entity.EVOLVED_SPIDER, key -> EntityType.Builder.of(EvolvedSpiderEntity::new, MobCategory.MONSTER)
            .sized(1.4F, 0.9F)
            .eyeHeight(0.65F)
            .passengerAttachments(0.765F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedEndermanEntity> EVOLVED_ENDERMAN = ENTITIES.registerFactory(Entity.EVOLVED_ENDERMAN, key -> EntityType.Builder.of(EvolvedEndermanEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 2.9F)
            .eyeHeight(2.55F)
            .passengerAttachments(2.80625F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedWitchEntity> EVOLVED_WITCH = ENTITIES.registerFactory(Entity.EVOLVED_WITCH, key -> EntityType.Builder.of(EvolvedWitchEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.62F)
            .passengerAttachments(2.2625F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedPillagerEntity> EVOLVED_PILLAGER = ENTITIES.registerFactory(Entity.EVOLVED_PILLAGER, key -> EntityType.Builder.of(EvolvedPillagerEntity::new, MobCategory.MONSTER)
            // .canSpawnFarFromPlayer()
            .sized(0.6F, 1.95F)
            .passengerAttachments(2.0F)
            .ridingOffset(-0.6F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedEvokerEntity> EVOLVED_EVOKER = ENTITIES.registerFactory(Entity.EVOLVED_EVOKER, key -> EntityType.Builder.of(EvolvedEvokerEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .passengerAttachments(2.0F)
            .ridingOffset(-0.6F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<EvolvedVindicatorEntity> EVOLVED_VINDICATOR = ENTITIES.registerFactory(Entity.EVOLVED_VINDICATOR, key -> EntityType.Builder.of(EvolvedVindicatorEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .passengerAttachments(2.0F)
            .ridingOffset(-0.6F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<GazerEntity> GAZER = ENTITIES.registerFactory(Entity.GAZER, key -> EntityType.Builder.of(GazerEntity::new, MobCategory.MONSTER)
            .sized(1.5F, 2.625F)
            .eyeHeight(1.6F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<RumblerEntity> RUMBLER = ENTITIES.registerFactory(Entity.RUMBLER, key -> EntityType.Builder.of(RumblerEntity::new, MobCategory.MONSTER)
            .sized(1.5F, 1.5F)
            .eyeHeight(0.8F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<CometCubeEntity> COMET_CUBE = ENTITIES.registerFactory(Entity.COMET_CUBE, key -> EntityType.Builder.of(CometCubeEntity::new, MobCategory.MONSTER)
            .sized(0.75F, 0.75F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<OliGrubEntity> OLI_GRUB = ENTITIES.registerFactory(Entity.OLI_GRUB, key -> EntityType.Builder.of(OliGrubEntity::new, MobCategory.CREATURE)
            .sized(0.75F, 0.375F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<GreyEntity> GREY = ENTITIES.registerFactory(Entity.GREY, key -> EntityType.Builder.of(GreyEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 1.55F)
            .eyeHeight(1.25F)
            .clientTrackingRange(8)
            .build(key));
    public static final EntityType<ArchGreyEntity> ARCH_GREY = ENTITIES.registerFactory(Entity.ARCH_GREY, key -> EntityType.Builder.of(ArchGreyEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 1.55F)
            .eyeHeight(1.25F)
            .clientTrackingRange(8)
            .build(key));

    public static final EntityType<FallingMeteorEntity> FALLING_METEOR = ENTITIES.registerFactory(Entity.FALLING_METEOR, key -> EntityType.Builder.of(FallingMeteorEntity::new, MobCategory.AMBIENT)
            .clientTrackingRange(16)
            .updateInterval(5)
            .sized(1.0f, 1.0f)
            .eyeHeight(0.5f)
            .build(key));

    public static final EntityType<BubbleEntity> BUBBLE = ENTITIES.registerFactory(Entity.BUBBLE, key -> EntityType.Builder.of(BubbleEntity::new, MobCategory.MISC)
            .noLootTable()
            .fireImmune()
            .sized(0, 0)
            .noSave()
            .noSummon()
            .build(key));
    public static final EntityType<RocketEntity> ROCKET = ENTITIES.registerFactory(Entity.ROCKET, key -> EntityType.Builder.of(RocketEntity::new, MobCategory.MISC)
            .noLootTable()
            .clientTrackingRange(32)
            .updateInterval(2)
            .alwaysUpdateVelocity(false)
            .sized(2.3F, 5.25F)
            .eyeHeight(2.525F)
            .build(key)); //PLAYER VALUES
    public static final EntityType<LanderEntity> LANDER = ENTITIES.registerFactory(Entity.LANDER, key -> EntityType.Builder.<LanderEntity>of(LanderEntity::new, MobCategory.MISC)
            .noLootTable()
            .clientTrackingRange(32)
            .sized(2.5F, 4F)
            .eyeHeight(2.625F)
            .fireImmune()
            .noSummon()
            .build(key));
    public static final EntityType<Buggy> BUGGY = ENTITIES.registerFactory(Entity.BUGGY, key -> EntityType.Builder.of(Buggy::new, MobCategory.MISC)
            .noLootTable()
            .clientTrackingRange(150)
            .updateInterval(5)
            .alwaysUpdateVelocity(true)
            .sized(1.4F, 0.6F)
            .fireImmune()
            .build(key));
    public static final EntityType<ParachestEntity> PARACHEST = ENTITIES.registerFactory(Entity.PARACHEST, key -> EntityType.Builder.<ParachestEntity>of(ParachestEntity::new, MobCategory.MISC)
            .noLootTable()
            .clientTrackingRange(150)
            .updateInterval(5)
            .sized(1.0F, 1.0F)
            .build(key));

    public static final EntityType<ThrowableMeteorChunkEntity> THROWABLE_METEOR_CHUNK = ENTITIES.registerFactory(Constant.Item.THROWABLE_METEOR_CHUNK, key -> EntityType.Builder.<ThrowableMeteorChunkEntity>of(ThrowableMeteorChunkEntity::new, MobCategory.MISC)
            .noLootTable()
            .sized(0.25F, 0.25F)
            .build(key));
    // Bosses
    public static final EntityType<SkeletonBoss> SKELETON_BOSS = ENTITIES.registerFactory(Entity.EVOLVED_SKELETON_BOSS, key -> EntityType.Builder.of(SkeletonBoss::new, MobCategory.MONSTER)
            .sized(1.5F, 4.0F)
            .fireImmune()
            .clientTrackingRange(80)
            .updateInterval(3)
            .alwaysUpdateVelocity(true)
            .build(key));

    public static void register() {
        FabricDefaultAttributeRegistry.register(MOON_VILLAGER, MoonVillagerEntity.createMobAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_ZOMBIE, EvolvedZombieEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 25.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_CREEPER, EvolvedCreeperEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 25.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_SKELETON, EvolvedSkeletonEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 25.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_SPIDER, EvolvedSpiderEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 20.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_ENDERMAN, EvolvedEndermanEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 50.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_WITCH, EvolvedWitchEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 32.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_PILLAGER, EvolvedPillagerEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 30.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_EVOKER, EvolvedEvokerEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 30.0D));
        FabricDefaultAttributeRegistry.register(EVOLVED_VINDICATOR, EvolvedVindicatorEntity.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D).add(Attributes.MAX_HEALTH, 30.0D));
        FabricDefaultAttributeRegistry.register(GAZER, GazerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RUMBLER, RumblerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(COMET_CUBE, CometCubeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(OLI_GRUB, OliGrubEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GREY, GreyEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ARCH_GREY, ArchGreyEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SKELETON_BOSS, SkeletonBoss.createAttributes().add(GcApiEntityAttributes.CAN_BREATHE_IN_SPACE, 1.0D));
    }
}
