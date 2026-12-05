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

package dev.galacticraft.mod.content.item;

import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.rocket.RocketPrefabs;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.content.*;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class GCItems {
    private static final net.minecraft.world.item.component.Consumable FAST_FOOD =
            net.minecraft.world.item.component.Consumable.builder().consumeSeconds(0.8F).build();
    public static final GCRegistry<Item> ITEMS = new GCRegistry<>(BuiltInRegistries.ITEM);
    public static final List<ItemLike> HIDDEN_ITEMS = new ArrayList<>(1);

    // TORCHES
    public static final Item GLOWSTONE_TORCH = ITEMS.registerFactory(Constant.Block.GLOWSTONE_TORCH, key -> new StandingAndWallBlockItem(GCBlocks.GLOWSTONE_TORCH, GCBlocks.GLOWSTONE_WALL_TORCH, Direction.DOWN, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    public static final Item UNLIT_TORCH = ITEMS.registerFactory(Constant.Block.UNLIT_TORCH, key -> new StandingAndWallBlockItem(GCBlocks.UNLIT_TORCH, GCBlocks.UNLIT_WALL_TORCH, Direction.DOWN, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    public static final Item UNLIT_SOUL_TORCH = ITEMS.registerFactory(Constant.Block.UNLIT_SOUL_TORCH, key -> new StandingAndWallBlockItem(GCBlocks.UNLIT_SOUL_TORCH, GCBlocks.UNLIT_SOUL_WALL_TORCH, Direction.DOWN, new Item.Properties().setId(key).useBlockDescriptionPrefix()));

    // LANTERNS
    public static final Item GLOWSTONE_LANTERN = ITEMS.registerFactory(Constant.Block.GLOWSTONE_LANTERN, key -> new BlockItem(GCBlocks.GLOWSTONE_LANTERN, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    public static final Item UNLIT_LANTERN = ITEMS.registerFactory(Constant.Block.UNLIT_LANTERN, key -> new BlockItem(GCBlocks.UNLIT_LANTERN, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    public static final Item UNLIT_SOUL_LANTERN = ITEMS.registerFactory(Constant.Block.UNLIT_SOUL_LANTERN, key -> new BlockItem(GCBlocks.UNLIT_SOUL_LANTERN, new Item.Properties().setId(key).useBlockDescriptionPrefix()));

    // DECORATION
    public static final GCRegistry.ColorSet<Item> FLAGS =  ITEMS.registerColored(Constant.Block.FLAG,
            (color, key) -> new FlagItem(GCBlocks.FLAGS.get(color), new Item.Properties().setId(key).stacksTo(1).component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY))
    );

    // MATERIALS
    public static final Item SILICON = registerGeneric(Constant.Item.SILICON);

    public static final Item LUNAR_SAPPHIRE = registerGeneric(Constant.Item.LUNAR_SAPPHIRE);

    public static final Item OLIVINE_SHARD = registerGeneric(Constant.Item.OLIVINE_SHARD);

    public static final Item RAW_TIN = registerGeneric(Constant.Item.RAW_TIN);
    public static final Item TIN_INGOT = registerGeneric(Constant.Item.TIN_INGOT);
    public static final Item TIN_NUGGET = registerGeneric(Constant.Item.TIN_NUGGET);
    public static final Item COMPRESSED_TIN = registerGeneric(Constant.Item.COMPRESSED_TIN);

    public static final Item RAW_ALUMINUM = registerGeneric(Constant.Item.RAW_ALUMINUM);
    public static final Item ALUMINUM_INGOT = registerGeneric(Constant.Item.ALUMINUM_INGOT);
    public static final Item ALUMINUM_NUGGET = registerGeneric(Constant.Item.ALUMINUM_NUGGET);
    public static final Item COMPRESSED_ALUMINUM = registerGeneric(Constant.Item.COMPRESSED_ALUMINUM);

    public static final Item RAW_METEORIC_IRON = registerGeneric(Constant.Item.RAW_METEORIC_IRON);
    public static final Item METEORIC_IRON_INGOT = registerGeneric(Constant.Item.METEORIC_IRON_INGOT);
    public static final Item METEORIC_IRON_NUGGET = registerGeneric(Constant.Item.METEORIC_IRON_NUGGET);
    public static final Item COMPRESSED_METEORIC_IRON = registerGeneric(Constant.Item.COMPRESSED_METEORIC_IRON);

    public static final Item RAW_DESH = registerGeneric(Constant.Item.RAW_DESH);
    public static final Item DESH_INGOT = registerGeneric(Constant.Item.DESH_INGOT);
    public static final Item DESH_NUGGET = registerGeneric(Constant.Item.DESH_NUGGET);
    public static final Item COMPRESSED_DESH = registerGeneric(Constant.Item.COMPRESSED_DESH);

    public static final Item RAW_TITANIUM = registerGeneric(Constant.Item.RAW_TITANIUM);
    public static final Item TITANIUM_INGOT = registerGeneric(Constant.Item.TITANIUM_INGOT);
    public static final Item TITANIUM_NUGGET = registerGeneric(Constant.Item.TITANIUM_NUGGET);
    public static final Item COMPRESSED_TITANIUM = registerGeneric(Constant.Item.COMPRESSED_TITANIUM);

    public static final Item RAW_LEAD = registerGeneric(Constant.Item.RAW_LEAD);
    public static final Item LEAD_INGOT = registerGeneric(Constant.Item.LEAD_INGOT);
    public static final Item LEAD_NUGGET = registerGeneric(Constant.Item.LEAD_NUGGET);

    public static final Item COMPRESSED_COPPER = registerGeneric(Constant.Item.COMPRESSED_COPPER);
    public static final Item COMPRESSED_BRONZE = registerGeneric(Constant.Item.COMPRESSED_BRONZE);
    public static final Item COMPRESSED_IRON = registerGeneric(Constant.Item.COMPRESSED_IRON);
    public static final Item COMPRESSED_STEEL = registerGeneric(Constant.Item.COMPRESSED_STEEL);

    // ROCKET PLATES
    public static final Item TIER_1_HEAVY_DUTY_PLATE = registerGeneric(Constant.Item.TIER_1_HEAVY_DUTY_PLATE);
    public static final Item TIER_2_HEAVY_DUTY_PLATE = registerGeneric(Constant.Item.TIER_2_HEAVY_DUTY_PLATE);
    public static final Item TIER_3_HEAVY_DUTY_PLATE = registerGeneric(Constant.Item.TIER_3_HEAVY_DUTY_PLATE);

    public static final Item STEEL_POLE = registerGeneric(Constant.Item.STEEL_POLE);
    public static final Item DESH_STICK = registerGeneric(Constant.Item.DESH_STICK);
    public static final Item COPPER_CANISTER = registerGeneric(Constant.Item.COPPER_CANISTER);
    public static final Item TIN_CANISTER = registerGeneric(Constant.Item.TIN_CANISTER);

    public static final Item BASIC_WAFER = registerGeneric(Constant.Item.BASIC_WAFER);
    public static final Item ADVANCED_WAFER = registerGeneric(Constant.Item.ADVANCED_WAFER);
    public static final Item BLUE_SOLAR_WAFER = registerGeneric(Constant.Item.BLUE_SOLAR_WAFER);
    public static final Item SINGLE_SOLAR_MODULE = registerGeneric(Constant.Item.SINGLE_SOLAR_MODULE);
    public static final Item FULL_SOLAR_PANEL = registerGeneric(Constant.Item.FULL_SOLAR_PANEL);
    public static final Item SOLAR_DUST = registerGeneric(Constant.Item.SOLAR_DUST);
    public static final Item SOLAR_ARRAY_WAFER = registerGeneric(Constant.Item.SOLAR_ARRAY_WAFER);
    public static final Item SOLAR_ARRAY_PANEL = registerGeneric(Constant.Item.SOLAR_ARRAY_PANEL);

    public static final Item OXYGEN_CONCENTRATOR = registerGeneric(Constant.Item.OXYGEN_CONCENTRATOR);
    public static final Item OXYGEN_FAN = registerGeneric(Constant.Item.OXYGEN_FAN);
    public static final Item OXYGEN_VENT = registerGeneric(Constant.Item.OXYGEN_VENT);

    public static final Item CANVAS = registerGeneric(Constant.Item.CANVAS);
    public static final Item THERMAL_CLOTH = registerGeneric(Constant.Item.THERMAL_CLOTH);
    public static final Item ISOTHERMAL_FABRIC = registerGeneric(Constant.Item.ISOTHERMAL_FABRIC);

    public static final Item BEAM_CORE = registerGeneric(Constant.Item.BEAM_CORE);
    public static final Item SENSOR_LENS = registerGeneric(Constant.Item.SENSOR_LENS);
    public static final Item CARBON_FRAGMENTS = registerGeneric(Constant.Item.CARBON_FRAGMENTS);
    public static final Item ATMOSPHERIC_VALVE = registerGeneric(Constant.Item.ATMOSPHERIC_VALVE);
    public static final Item FLUID_MANIPULATOR = registerGeneric(Constant.Item.FLUID_MANIPULATOR);
    public static final Item AMBIENT_THERMAL_CONTROLLER = registerGeneric(Constant.Item.AMBIENT_THERMAL_CONTROLLER);
    public static final Item ORION_DRIVE = registerGeneric(Constant.Item.ORION_DRIVE);

    // FOOD
    public static final Item MOON_CHEESE_CURD = ITEMS.registerFactory(Constant.Item.MOON_CHEESE_CURD, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.MOON_CHEESE_CURD)));
    public static final Item MOON_CHEESE_WHEEL = ITEMS.registerFactory(Constant.Item.MOON_CHEESE_WHEEL, key -> new BlockItem(GCBlocks.MOON_CHEESE_WHEEL, new Item.Properties().setId(key).useBlockDescriptionPrefix())); // Special case
    public static final Item MOON_CHEESE_SLICE = ITEMS.registerFactory(Constant.Item.MOON_CHEESE_SLICE, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.MOON_CHEESE_SLICE)));
    public static final Item CRACKER = ITEMS.registerFactory(Constant.Item.CRACKER, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.CRACKER, FAST_FOOD)));
    public static final Item CHEESE_CRACKER = ITEMS.registerFactory(Constant.Item.CHEESE_CRACKER, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.CHEESE_CRACKER, FAST_FOOD)));
    public static final Item GROUND_BEEF = ITEMS.registerFactory(Constant.Item.GROUND_BEEF, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.GROUND_BEEF)));
    public static final Item BEEF_PATTY = ITEMS.registerFactory(Constant.Item.BEEF_PATTY, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.BEEF_PATTY)));
    public static final Item BURGER_BUN = ITEMS.registerFactory(Constant.Item.BURGER_BUN, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.BURGER_BUN)));
    public static final Item CHEESEBURGER = ITEMS.registerFactory(Constant.Item.CHEESEBURGER, key -> new Item(new Item.Properties().setId(key).food(GCFoodComponent.CHEESEBURGER)));
    public static final Item MOON_TANGLE_FRUIT = ITEMS.registerFactory(Constant.Item.MOON_TANGLE_FRUIT, key -> new MoonTangleFruitItem(new Item.Properties().setId(key).food(GCFoodComponent.MOON_TANGLE_FRUIT)));

    // THROWABLE METEOR CHUNKS
    public static final Item THROWABLE_METEOR_CHUNK = ITEMS.registerFactory(Constant.Item.THROWABLE_METEOR_CHUNK, key -> new ThrowableMeteorChunkItem(new Item.Properties().setId(key).stacksTo(16)));
    public static final Item HOT_THROWABLE_METEOR_CHUNK = ITEMS.registerFactory(Constant.Item.HOT_THROWABLE_METEOR_CHUNK, key -> new HotThrowableMeteorChunkItem(new Item.Properties().setId(key).stacksTo(16)));

    // TOOLS + WEAPONS
    public static final Item HEAVY_DUTY_SWORD = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_SWORD, key -> new BrittleSwordItem(new Item.Properties().setId(key).sword(GCTiers.STEEL, 3, -2.4F)));
    public static final Item HEAVY_DUTY_SHOVEL = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_SHOVEL, key -> new ShovelItem(GCTiers.STEEL, -1.5F, -3.0F, new Item.Properties().setId(key)));
    public static final Item HEAVY_DUTY_PICKAXE = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_PICKAXE, key -> new Item(new Item.Properties().setId(key).pickaxe(GCTiers.STEEL, 1, -2.8F)));
    public static final Item HEAVY_DUTY_AXE = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_AXE, key -> new AxeItem(GCTiers.STEEL, 6.0F, -3.1F, new Item.Properties().setId(key)));
    public static final Item HEAVY_DUTY_HOE = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_HOE, key -> new HoeItem(GCTiers.STEEL, -2, -1.0F, new Item.Properties().setId(key)));

    public static final Item DESH_SWORD = ITEMS.registerFactory(Constant.Item.DESH_SWORD, key -> new Item(new Item.Properties().setId(key).sword(GCTiers.DESH, 3, -2.4F)));
    public static final Item DESH_SHOVEL = ITEMS.registerFactory(Constant.Item.DESH_SHOVEL, key -> new ShovelItem(GCTiers.DESH, -1.5F, -3.0F, new Item.Properties().setId(key)));
    public static final Item DESH_PICKAXE = ITEMS.registerFactory(Constant.Item.DESH_PICKAXE, key -> new Item(new Item.Properties().setId(key).pickaxe(GCTiers.DESH, 1.0F, -2.8F)));
    public static final Item DESH_AXE = ITEMS.registerFactory(Constant.Item.DESH_AXE, key -> new AxeItem(GCTiers.DESH, 6.0F, -3.1F, new Item.Properties().setId(key)));
    public static final Item DESH_HOE = ITEMS.registerFactory(Constant.Item.DESH_HOE, key -> new HoeItem(GCTiers.DESH, -3.0F, -1.0F, new Item.Properties().setId(key)));

    public static final Item TITANIUM_SWORD = ITEMS.registerFactory(Constant.Item.TITANIUM_SWORD, key -> new BrittleSwordItem(new Item.Properties().setId(key).sword(GCTiers.TITANIUM, 3, -2.4F)));
    public static final Item TITANIUM_SHOVEL = ITEMS.registerFactory(Constant.Item.TITANIUM_SHOVEL, key -> new ShovelItem(GCTiers.TITANIUM, -1.5F, -3.0F, new Item.Properties().setId(key)));
    public static final Item TITANIUM_PICKAXE = ITEMS.registerFactory(Constant.Item.TITANIUM_PICKAXE, key -> new Item(new Item.Properties().setId(key).pickaxe(GCTiers.TITANIUM, 1.0F, -2.8F)));
    public static final Item TITANIUM_AXE = ITEMS.registerFactory(Constant.Item.TITANIUM_AXE, key -> new AxeItem(GCTiers.TITANIUM, 6.0F, -3.1F, new Item.Properties().setId(key)));
    public static final Item TITANIUM_HOE = ITEMS.registerFactory(Constant.Item.TITANIUM_HOE, key -> new HoeItem(GCTiers.TITANIUM, -3.0F, -1.0F, new Item.Properties().setId(key)));

    public static final Item STANDARD_WRENCH = ITEMS.registerFactory(Constant.Item.STANDARD_WRENCH, key -> new StandardWrenchItem(new Item.Properties().setId(key).durability(256)));

    public static final Item FLUID_CANISTER = ITEMS.registerFactory(Constant.Item.FLUID_CANISTER, key -> new FluidCanisterItem(new Item.Properties().setId(key).stacksTo(1), Galacticraft.CONFIG.fluidCanisterCapacity()));

    // ARMOR
    public static final Item HEAVY_DUTY_HELMET = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_HELMET, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.HEAVY_DUTY, ArmorType.HELMET));
    public static final Item HEAVY_DUTY_CHESTPLATE = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_CHESTPLATE, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.HEAVY_DUTY, ArmorType.CHESTPLATE));
    public static final Item HEAVY_DUTY_LEGGINGS = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_LEGGINGS, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.HEAVY_DUTY, ArmorType.LEGGINGS));
    public static final Item HEAVY_DUTY_BOOTS = ITEMS.registerFactory(Constant.Item.HEAVY_DUTY_BOOTS, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.HEAVY_DUTY, ArmorType.BOOTS));

    public static final Item DESH_HELMET = ITEMS.registerFactory(Constant.Item.DESH_HELMET, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.DESH, ArmorType.HELMET));
    public static final Item DESH_CHESTPLATE = ITEMS.registerFactory(Constant.Item.DESH_CHESTPLATE, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.DESH, ArmorType.CHESTPLATE));
    public static final Item DESH_LEGGINGS = ITEMS.registerFactory(Constant.Item.DESH_LEGGINGS, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.DESH, ArmorType.LEGGINGS));
    public static final Item DESH_BOOTS = ITEMS.registerFactory(Constant.Item.DESH_BOOTS, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.DESH, ArmorType.BOOTS));

    public static final Item TITANIUM_HELMET = ITEMS.registerFactory(Constant.Item.TITANIUM_HELMET, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.TITANIUM, ArmorType.HELMET));
    public static final Item TITANIUM_CHESTPLATE = ITEMS.registerFactory(Constant.Item.TITANIUM_CHESTPLATE, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.TITANIUM, ArmorType.CHESTPLATE));
    public static final Item TITANIUM_LEGGINGS = ITEMS.registerFactory(Constant.Item.TITANIUM_LEGGINGS, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.TITANIUM, ArmorType.LEGGINGS));
    public static final Item TITANIUM_BOOTS = ITEMS.registerFactory(Constant.Item.TITANIUM_BOOTS, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.TITANIUM, ArmorType.BOOTS));

    public static final Item SENSOR_GLASSES = ITEMS.registerFactory(Constant.Item.SENSOR_GLASSES, key -> armor(new Item.Properties().setId(key), GCArmorMaterials.SENSOR_GLASSES, ArmorType.HELMET));

    // THERMAL PADDING
    public static final Item THERMAL_PADDING_HELMET = ITEMS.registerFactory(Constant.Item.THERMAL_PADDING_HELMET, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Item THERMAL_PADDING_CHESTPIECE = ITEMS.registerFactory(Constant.Item.THERMAL_PADDING_CHESTPIECE, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Item THERMAL_PADDING_LEGGINGS = ITEMS.registerFactory(Constant.Item.THERMAL_PADDING_LEGGINGS, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Item THERMAL_PADDING_BOOTS = ITEMS.registerFactory(Constant.Item.THERMAL_PADDING_BOOTS, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));

    public static final Item ISOTHERMAL_PADDING_HELMET = ITEMS.registerFactory(Constant.Item.ISOTHERMAL_PADDING_HELMET, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Item ISOTHERMAL_PADDING_CHESTPIECE = ITEMS.registerFactory(Constant.Item.ISOTHERMAL_PADDING_CHESTPIECE, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Item ISOTHERMAL_PADDING_LEGGINGS = ITEMS.registerFactory(Constant.Item.ISOTHERMAL_PADDING_LEGGINGS, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Item ISOTHERMAL_PADDING_BOOTS = ITEMS.registerFactory(Constant.Item.ISOTHERMAL_PADDING_BOOTS, key -> new AccessoryItem(new Item.Properties().setId(key), SoundEvents.ARMOR_EQUIP_LEATHER));

    // BATTERIES
    public static final BatteryItem BATTERY = ITEMS.registerFactory(Constant.Item.BATTERY, key -> new BatteryItem(new Item.Properties().setId(key).stacksTo(1), 15000, 500));
    public static final Item INFINITE_BATTERY = ITEMS.registerFactory(Constant.Item.INFINITE_BATTERY, key -> new InfiniteBatteryItem(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.EPIC)));

    // GALACTICRAFT INVENTORY
    public static final Item SMALL_OXYGEN_TANK = ITEMS.registerFactory(Constant.Item.SMALL_OXYGEN_TANK, key -> new OxygenTankItem(new Item.Properties().setId(key), (int) Galacticraft.CONFIG.smallOxygenTankCapacity()));
    public static final Item MEDIUM_OXYGEN_TANK = ITEMS.registerFactory(Constant.Item.MEDIUM_OXYGEN_TANK, key -> new OxygenTankItem(new Item.Properties().setId(key), (int) Galacticraft.CONFIG.mediumOxygenTankCapacity()));
    public static final Item LARGE_OXYGEN_TANK = ITEMS.registerFactory(Constant.Item.LARGE_OXYGEN_TANK, key -> new OxygenTankItem(new Item.Properties().setId(key), (int) Galacticraft.CONFIG.largeOxygenTankCapacity()));
    public static final Item INFINITE_OXYGEN_TANK = ITEMS.registerFactory(Constant.Item.INFINITE_OXYGEN_TANK, key -> new InfiniteOxygenTankItem(new Item.Properties().setId(key).rarity(Rarity.EPIC)));

    public static final Item OXYGEN_MASK = ITEMS.registerFactory(Constant.Item.OXYGEN_MASK, key -> new AccessoryItem(new Item.Properties().setId(key)));
    public static final Item OXYGEN_GEAR = ITEMS.registerFactory(Constant.Item.OXYGEN_GEAR, key -> new AccessoryItem(new Item.Properties().setId(key)));

    public static final Item FREQUENCY_MODULE = ITEMS.registerFactory(Constant.Item.FREQUENCY_MODULE, key -> new AccessoryItem(new Item.Properties().setId(key)));
    public static final Item SHIELD_CONTROLLER = ITEMS.registerFactory(Constant.Item.SHIELD_CONTROLLER, key -> new AccessoryItem(new Item.Properties().setId(key)));

    public static final ParachuteItem PARACHUTE = ITEMS.registerFactory(Constant.Item.PARACHUTE, key -> new ParachuteItem(null, new Item.Properties().setId(key).stacksTo(1)));
    public static final GCRegistry.ColorSet<ParachuteItem> DYED_PARACHUTES = ITEMS.registerColored(Constant.Item.PARACHUTE, (color, key) -> new ParachuteItem(color, new Item.Properties().setId(key).stacksTo(1)));

    public static final Item EMERGENCY_KIT = ITEMS.registerFactory(Constant.Item.EMERGENCY_KIT, key -> new EmergencyKitItem(new Item.Properties().setId(key).stacksTo(1)));

    // SMITHING TEMPLATES
    public static final Item TITANTIUM_UPGRADE_SMITHING_TEMPLATE = ITEMS.registerFactory(Constant.Item.TITANTIUM_UPGRADE_SMITHING_TEMPLATE, key -> new SmithingTemplateItem(
            Component.translatable(Translations.Misc.UPGRADE_TITANIUM_APPLIES_TO).withStyle(Constant.Text.BLUE_STYLE),
            Component.translatable(Translations.Misc.UPGRADE_TITANIUM_INGREDIENTS).withStyle(Constant.Text.BLUE_STYLE),
            Component.translatable(Translations.Misc.UPGRADE_TITANIUM_BASE_SLOT_DESCRIPTION),
            Component.translatable(Translations.Misc.UPGRADE_TITANIUM_ADDITIONS_SLOT_DESCRIPTON),
            List.of(Identifier.withDefaultNamespace("item/empty_armor_slot_helmet"),
                    Identifier.withDefaultNamespace("item/empty_armor_slot_chestplate"),
                    Identifier.withDefaultNamespace("item/empty_armor_slot_leggings"),
                    Identifier.withDefaultNamespace("item/empty_armor_slot_boots"),
                    Identifier.withDefaultNamespace("item/empty_slot_hoe"),
                    Identifier.withDefaultNamespace("item/empty_slot_axe"),
                    Identifier.withDefaultNamespace("item/empty_slot_sword"),
                    Identifier.withDefaultNamespace("item/empty_slot_shovel"),
                    Identifier.withDefaultNamespace("item/empty_slot_pickaxe")),
            List.of(Identifier.withDefaultNamespace("item/empty_slot_ingot")),
            new Item.Properties().setId(key)
    ));

    // VEHICLES
    public static final Item ROCKET = ITEMS.registerFactory(Constant.Item.ROCKET, key -> new RocketItem(new Item.Properties().setId(key)
            .component(GCDataComponents.ROCKET_DATA, RocketPrefabs.TIER_1)
            .stacksTo(1)));
    public static final Item BUGGY = ITEMS.registerFactory(Constant.Item.BUGGY, key -> new BuggyItem(new Item.Properties().setId(key).stacksTo(1)));

    // ROCKET PARTS
    public static final Item NOSE_CONE = registerGeneric(Constant.Item.NOSE_CONE);
    public static final Item HEAVY_NOSE_CONE = registerGeneric(Constant.Item.HEAVY_NOSE_CONE);
    public static final Item ROCKET_FIN = registerGeneric(Constant.Item.ROCKET_FIN);
    public static final Item HEAVY_ROCKET_FIN = registerGeneric(Constant.Item.HEAVY_ROCKET_FIN);
    public static final Item ROCKET_ENGINE = registerGeneric(Constant.Item.ROCKET_ENGINE);
    public static final Item HEAVY_ROCKET_ENGINE = registerGeneric(Constant.Item.HEAVY_ROCKET_ENGINE);
    public static final Item ROCKET_BOOSTER = registerGeneric(Constant.Item.ROCKET_BOOSTER);

    // BUGGY PARTS
    public static final Item BUGGY_WHEEL = registerGeneric(Constant.Item.BUGGY_WHEEL);
    public static final Item BUGGY_SEAT = registerGeneric(Constant.Item.BUGGY_SEAT);
    public static final Item BUGGY_STORAGE = registerGeneric(Constant.Item.BUGGY_STORAGE);

    // SCHEMATICS
    public static final Item BASIC_ROCKET_CONE_SCHEMATIC = ITEMS.registerFactory(Constant.Item.BASIC_ROCKET_CONE_SCHEMATIC, key -> new RocketPartSchematic(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE), GCRocketParts.TIER_1_CONE));
    public static final Item BASIC_ROCKET_BODY_SCHEMATIC = ITEMS.registerFactory(Constant.Item.BASIC_ROCKET_BODY_SCHEMATIC, key -> new RocketPartSchematic(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE), GCRocketParts.TIER_1_BODY));
    public static final Item BASIC_ROCKET_FINS_SCHEMATIC = ITEMS.registerFactory(Constant.Item.BASIC_ROCKET_FINS_SCHEMATIC, key -> new RocketPartSchematic(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE), GCRocketParts.TIER_1_FIN));
    public static final Item BASIC_ROCKET_ENGINE_SCHEMATIC = ITEMS.registerFactory(Constant.Item.BASIC_ROCKET_ENGINE_SCHEMATIC, key -> new RocketPartSchematic(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE), GCRocketParts.TIER_1_ENGINE));

    public static final Item TIER_2_ROCKET_SCHEMATIC = ITEMS.registerFactory(Constant.Item.TIER_2_ROCKET_SCHEMATIC, key -> new SchematicItem(new Item.Properties().setId(key)));
    public static final Item CARGO_ROCKET_SCHEMATIC = ITEMS.registerFactory(Constant.Item.CARGO_ROCKET_SCHEMATIC, key -> new SchematicItem(new Item.Properties().setId(key)));
    public static final Item MOON_BUGGY_SCHEMATIC = ITEMS.registerFactory(Constant.Item.MOON_BUGGY_SCHEMATIC, key -> new SchematicItem(new Item.Properties().setId(key)));
    public static final Item TIER_3_ROCKET_SCHEMATIC = ITEMS.registerFactory(Constant.Item.TIER_3_ROCKET_SCHEMATIC, key -> new SchematicItem(new Item.Properties().setId(key)));
    public static final Item ASTRO_MINER_SCHEMATIC = ITEMS.registerFactory(Constant.Item.ASTRO_MINER_SCHEMATIC, key -> new SchematicItem(new Item.Properties().setId(key)));

    // LEGACY MUSIC DISCS
    public static final Item LEGACY_MUSIC_DISC_MARS = ITEMS.registerFactory(Constant.Item.LEGACY_MUSIC_DISC_MARS, key -> new Item(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(GCJukeboxSongs.MARS)));
    public static final Item LEGACY_MUSIC_DISC_MIMAS = ITEMS.registerFactory(Constant.Item.LEGACY_MUSIC_DISC_MIMAS, key -> new Item(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(GCJukeboxSongs.MIMAS)));
    public static final Item LEGACY_MUSIC_DISC_ORBIT = ITEMS.registerFactory(Constant.Item.LEGACY_MUSIC_DISC_ORBIT, key -> new Item(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(GCJukeboxSongs.ORBIT)));
    public static final Item LEGACY_MUSIC_DISC_SPACERACE = ITEMS.registerFactory(Constant.Item.LEGACY_MUSIC_DISC_SPACERACE, key -> new Item(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(GCJukeboxSongs.SPACERACE)));

    // FLUID BUCKETS
    public static final Item CRUDE_OIL_BUCKET = ITEMS.registerFactory(Constant.Item.CRUDE_OIL_BUCKET, key -> new BucketItem(GCFluids.CRUDE_OIL, new Item.Properties().setId(key).craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final Item FUEL_BUCKET = ITEMS.registerFactory(Constant.Item.FUEL_BUCKET, key -> new BucketItem(GCFluids.FUEL, new Item.Properties().setId(key).craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final Item SULFURIC_ACID_BUCKET = ITEMS.registerFactory(Constant.Item.SULFURIC_ACID_BUCKET, key -> new BucketItem(GCFluids.SULFURIC_ACID, new Item.Properties().setId(key).craftRemainder(Items.BUCKET).stacksTo(1)));

    // CANNED FOOD
    public static final CannedFoodItem EMPTY_CAN = ITEMS.registerFactory(Constant.Item.EMPTY_CAN, key -> new CannedFoodItem(new Item.Properties().setId(key)));
    public static final CannedFoodItem CANNED_FOOD = ITEMS.registerFactory(Constant.Item.CANNED_FOOD, key -> new CannedFoodItem(new Item.Properties().setId(key).food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).build()).stacksTo(1)));

    // SPAWN EGGS
    public static final Item MOON_VILLAGER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.MOON_VILLAGER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.MOON_VILLAGER)));
    public static final Item EVOLVED_ZOMBIE_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_ZOMBIE, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_ZOMBIE)));
    public static final Item EVOLVED_CREEPER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_CREEPER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_CREEPER)));
    public static final Item EVOLVED_SKELETON_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_SKELETON, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_SKELETON)));
    public static final Item EVOLVED_SPIDER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_SPIDER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_SPIDER)));
    public static final Item EVOLVED_ENDERMAN_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_ENDERMAN, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_ENDERMAN)));
    public static final Item EVOLVED_WITCH_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_WITCH, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_WITCH)));
    public static final Item EVOLVED_PILLAGER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_PILLAGER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_PILLAGER)));
    public static final Item EVOLVED_EVOKER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_EVOKER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_EVOKER)));
    public static final Item EVOLVED_VINDICATOR_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.EVOLVED_VINDICATOR, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.EVOLVED_VINDICATOR)));
    public static final Item GAZER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.GAZER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.GAZER)));
    public static final Item RUMBLER_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.RUMBLER, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.RUMBLER)));
    public static final Item COMET_CUBE_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.COMET_CUBE, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.COMET_CUBE)));
    public static final Item OLI_GRUB_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.OLI_GRUB, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.OLI_GRUB)));
    public static final Item GREY_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.GREY, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.GREY)));
    public static final Item ARCH_GREY_SPAWN_EGG = ITEMS.registerFactory(Constant.SpawnEgg.ARCH_GREY, key -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(GCEntityTypes.ARCH_GREY)));

    private static Item armor(Item.Properties properties, ArmorMaterial material, ArmorType type) {
        return new Item(properties.stacksTo(1)
                .attributes(material.createAttributes(type))
                .enchantable(material.enchantmentValue())
                .repairable(material.repairIngredient())
                .component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
                        .setEquipSound(material.equipSound()).setAsset(material.assetId()).build()));
    }

    private static Item registerGeneric(String id) {
        return ITEMS.registerFactory(id, key -> new Item(new Item.Properties().setId(key)));
    }

    public static void register() {
        DispenserBlock.registerBehavior(FUEL_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET));
        DispenserBlock.registerBehavior(CRUDE_OIL_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET));
        DispenserBlock.registerBehavior(SULFURIC_ACID_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET));

        DispenserBlock.registerBehavior(MOON_VILLAGER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_ZOMBIE_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_CREEPER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_SKELETON_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_SPIDER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_ENDERMAN_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_WITCH_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_PILLAGER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_EVOKER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(EVOLVED_VINDICATOR_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(GAZER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(RUMBLER_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(COMET_CUBE_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(OLI_GRUB_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(GREY_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
        DispenserBlock.registerBehavior(ARCH_GREY_SPAWN_EGG, DispenserBlock.DISPENSER_REGISTRY.get(Items.CREEPER_SPAWN_EGG));
    }
}
