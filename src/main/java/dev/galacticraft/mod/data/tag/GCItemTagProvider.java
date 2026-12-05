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

package dev.galacticraft.mod.data.tag;

import net.minecraft.core.registries.Registries;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCRegistry.ColorSet;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.tag.GCBlockTags;
import dev.galacticraft.mod.tag.GCItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.util.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class GCItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public GCItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture, FabricTagsProvider.BlockTagsProvider blockTags) {
        super(output, completableFuture, blockTags);
    }

    public static final Map<DyeColor, TagKey<Item>> DYED_ITEM_TAGS = Util.make(new EnumMap<>(DyeColor.class), map -> {
        map.put(DyeColor.WHITE, ConventionalItemTags.WHITE_DYED);
        map.put(DyeColor.ORANGE, ConventionalItemTags.ORANGE_DYED);
        map.put(DyeColor.MAGENTA, ConventionalItemTags.MAGENTA_DYED);
        map.put(DyeColor.LIGHT_BLUE, ConventionalItemTags.LIGHT_BLUE_DYED);
        map.put(DyeColor.YELLOW, ConventionalItemTags.YELLOW_DYED);
        map.put(DyeColor.LIME, ConventionalItemTags.LIME_DYED);
        map.put(DyeColor.PINK, ConventionalItemTags.PINK_DYED);
        map.put(DyeColor.GRAY, ConventionalItemTags.GRAY_DYED);
        map.put(DyeColor.LIGHT_GRAY, ConventionalItemTags.LIGHT_GRAY_DYED);
        map.put(DyeColor.CYAN, ConventionalItemTags.CYAN_DYED);
        map.put(DyeColor.PURPLE, ConventionalItemTags.PURPLE_DYED);
        map.put(DyeColor.BLUE, ConventionalItemTags.BLUE_DYED);
        map.put(DyeColor.BROWN, ConventionalItemTags.BROWN_DYED);
        map.put(DyeColor.GREEN, ConventionalItemTags.GREEN_DYED);
        map.put(DyeColor.RED, ConventionalItemTags.RED_DYED);
        map.put(DyeColor.BLACK, ConventionalItemTags.BLACK_DYED);
    });

    protected<T extends ItemLike> void addColorSet(ColorSet<T> set, @Nullable TagKey<Item> itemTag) {
        for (Map.Entry<DyeColor, TagKey<Item>> entry : DYED_ITEM_TAGS.entrySet()) {
            this.builder(entry.getValue()).add(set.get(entry.getKey()).asItem().builtInRegistryHolder().key());
            if (itemTag != null) {
                this.builder(itemTag).add(set.get(entry.getKey()).asItem().builtInRegistryHolder().key());
            }
        }
    }

    protected<T extends ItemLike> void addColorSet(ColorSet<T> set) {
        this.addColorSet(set, null);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.builder(GCItemTags.WRENCHES)
                .add(GCItems.STANDARD_WRENCH.builtInRegistryHolder().key());
        this.builder(GCItemTags.CUTS_CHEESE)
                .addTag(ItemTags.SWORDS)
                .addOptionalTag(GCItemTags.KNIVES);

        this.builder(ItemTags.AXES)
                .add(GCItems.HEAVY_DUTY_AXE.builtInRegistryHolder().key())
                .add(GCItems.DESH_AXE.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_AXE.builtInRegistryHolder().key());
        this.builder(ItemTags.HOES)
                .add(GCItems.HEAVY_DUTY_HOE.builtInRegistryHolder().key())
                .add(GCItems.DESH_HOE.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_HOE.builtInRegistryHolder().key());
        this.builder(ItemTags.PICKAXES)
                .add(GCItems.HEAVY_DUTY_PICKAXE.builtInRegistryHolder().key())
                .add(GCItems.DESH_PICKAXE.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_PICKAXE.builtInRegistryHolder().key());
        this.builder(ItemTags.SHOVELS)
                .add(GCItems.HEAVY_DUTY_SHOVEL.builtInRegistryHolder().key())
                .add(GCItems.DESH_SHOVEL.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_SHOVEL.builtInRegistryHolder().key());
        this.builder(ItemTags.SWORDS)
                .add(GCItems.HEAVY_DUTY_SWORD.builtInRegistryHolder().key())
                .add(GCItems.DESH_SWORD.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_SWORD.builtInRegistryHolder().key());
        this.builder(ItemTags.CLUSTER_MAX_HARVESTABLES)
                .add(GCItems.HEAVY_DUTY_PICKAXE.builtInRegistryHolder().key())
                .add(GCItems.DESH_PICKAXE.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_PICKAXE.builtInRegistryHolder().key());
        this.builder(ItemTags.HEAD_ARMOR)
                .add(GCItems.HEAVY_DUTY_HELMET.builtInRegistryHolder().key())
                .add(GCItems.DESH_HELMET.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_HELMET.builtInRegistryHolder().key());
        this.builder(ItemTags.CHEST_ARMOR)
                .add(GCItems.HEAVY_DUTY_CHESTPLATE.builtInRegistryHolder().key())
                .add(GCItems.DESH_CHESTPLATE.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_CHESTPLATE.builtInRegistryHolder().key());
        this.builder(ItemTags.LEG_ARMOR)
                .add(GCItems.HEAVY_DUTY_LEGGINGS.builtInRegistryHolder().key())
                .add(GCItems.DESH_LEGGINGS.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_LEGGINGS.builtInRegistryHolder().key());
        this.builder(ItemTags.FOOT_ARMOR)
                .add(GCItems.HEAVY_DUTY_BOOTS.builtInRegistryHolder().key())
                .add(GCItems.DESH_BOOTS.builtInRegistryHolder().key())
                .add(GCItems.TITANIUM_BOOTS.builtInRegistryHolder().key());

        this.builder(GCItemTags.ACID_RESISTANT)
                .add(Items.DIAMOND.builtInRegistryHolder().key())
                .add(Items.DIAMOND_BLOCK.builtInRegistryHolder().key())
                .add(Items.DIAMOND_AXE.builtInRegistryHolder().key())
                .add(Items.DIAMOND_HOE.builtInRegistryHolder().key())
                .add(Items.DIAMOND_PICKAXE.builtInRegistryHolder().key())
                .add(Items.DIAMOND_SHOVEL.builtInRegistryHolder().key())
                .add(Items.DIAMOND_SWORD.builtInRegistryHolder().key())
                .add(Items.DIAMOND_HELMET.builtInRegistryHolder().key())
                .add(Items.DIAMOND_CHESTPLATE.builtInRegistryHolder().key())
                .add(Items.DIAMOND_LEGGINGS.builtInRegistryHolder().key())
                .add(Items.DIAMOND_BOOTS.builtInRegistryHolder().key())
                .add(Items.DIAMOND_HORSE_ARMOR.builtInRegistryHolder().key());

        // Thermal armor
        this.builder(ItemTags.FREEZE_IMMUNE_WEARABLES)
                .add(GCItems.THERMAL_PADDING_BOOTS.builtInRegistryHolder().key())
                .add(GCItems.THERMAL_PADDING_LEGGINGS.builtInRegistryHolder().key())
                .add(GCItems.THERMAL_PADDING_CHESTPIECE.builtInRegistryHolder().key())
                .add(GCItems.THERMAL_PADDING_HELMET.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_BOOTS.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_LEGGINGS.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_CHESTPIECE.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_HELMET.builtInRegistryHolder().key());
        this.builder(GCItemTags.THERMAL_HEAD)
                .add(GCItems.THERMAL_PADDING_HELMET.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_HELMET.builtInRegistryHolder().key());
        this.builder(GCItemTags.THERMAL_CHEST)
                .add(GCItems.THERMAL_PADDING_CHESTPIECE.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_CHESTPIECE.builtInRegistryHolder().key());
        this.builder(GCItemTags.THERMAL_PANTS)
                .add(GCItems.THERMAL_PADDING_LEGGINGS.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_LEGGINGS.builtInRegistryHolder().key());
        this.builder(GCItemTags.THERMAL_BOOTS)
                .add(GCItems.THERMAL_PADDING_BOOTS.builtInRegistryHolder().key())
                .add(GCItems.ISOTHERMAL_PADDING_BOOTS.builtInRegistryHolder().key());

        // Fluid pipes
        this.copy(GCBlockTags.GLASS_FLUID_PIPES, GCItemTags.GLASS_FLUID_PIPES);
        this.copy(GCBlockTags.STAINED_GLASS_FLUID_PIPES, GCItemTags.STAINED_GLASS_FLUID_PIPES);
        this.copy(GCBlockTags.SEALABLE_FLUID_PIPES, GCItemTags.SEALABLE_FLUID_PIPES);
        this.copy(GCBlockTags.STAINED_SEALABLE_FLUID_PIPES, GCItemTags.STAINED_SEALABLE_FLUID_PIPES);
        for (Map.Entry<DyeColor, TagKey<Item>> entry : DYED_ITEM_TAGS.entrySet()) {
            PipeColor color = PipeColor.fromDye(entry.getKey());
            this.builder(entry.getValue()).add(GCBlocks.GLASS_FLUID_PIPES.get(color).asItem().builtInRegistryHolder().key(), GCBlocks.SEALABLE_FLUID_PIPES.get(color).asItem().builtInRegistryHolder().key());
        }

        this.copy(GCBlockTags.FLAGS, GCItemTags.FLAGS);
        this.addColorSet(GCItems.FLAGS);

        // Oxygen equipment
        this.builder(GCItemTags.OXYGEN_MASKS)
                .add(GCItems.OXYGEN_MASK.builtInRegistryHolder().key());
        this.builder(GCItemTags.OXYGEN_GEAR)
                .add(GCItems.OXYGEN_GEAR.builtInRegistryHolder().key());
        this.builder(GCItemTags.OXYGEN_TANKS)
                .add(GCItems.SMALL_OXYGEN_TANK.builtInRegistryHolder().key())
                .add(GCItems.MEDIUM_OXYGEN_TANK.builtInRegistryHolder().key())
                .add(GCItems.LARGE_OXYGEN_TANK.builtInRegistryHolder().key())
                .add(GCItems.INFINITE_OXYGEN_TANK.builtInRegistryHolder().key());

        // Other accessories
        this.builder(GCItemTags.PARACHUTES)
                .add(GCItems.PARACHUTE.builtInRegistryHolder().key());
        this.addColorSet(GCItems.DYED_PARACHUTES, GCItemTags.PARACHUTES);
        this.builder(GCItemTags.FREQUENCY_MODULES)
                .add(GCItems.FREQUENCY_MODULE.builtInRegistryHolder().key());
        this.builder(GCItemTags.SHIELD_CONTROLLERS)
                .add(GCItems.SHIELD_CONTROLLER.builtInRegistryHolder().key());
        this.builder(GCItemTags.ACCESSORIES)
                .addTag(GCItemTags.FREQUENCY_MODULES)
                .addTag(GCItemTags.PARACHUTES)
                .addTag(GCItemTags.SHIELD_CONTROLLERS);

        this.builder(GCItemTags.BATTERIES)
                .add(GCItems.BATTERY.builtInRegistryHolder().key())
                .add(GCItems.INFINITE_BATTERY.builtInRegistryHolder().key());

        // ORE TAGS
        this.copy(GCBlockTags.ORE_BEARING_GROUND_MOON_ROCK, GCItemTags.ORE_BEARING_GROUND_MOON_ROCK);
        this.copy(GCBlockTags.ORE_BEARING_GROUND_MOON_BASALT, GCItemTags.ORE_BEARING_GROUND_MOON_BASALT);
        this.copy(GCBlockTags.ORE_BEARING_GROUND_LUNASLATE, GCItemTags.ORE_BEARING_GROUND_LUNASLATE);
        this.copy(GCBlockTags.ORE_BEARING_GROUND_MARS_STONE, GCItemTags.ORE_BEARING_GROUND_MARS_STONE);
        this.copy(GCBlockTags.ORE_BEARING_GROUND_ASTEROID_ROCK, GCItemTags.ORE_BEARING_GROUND_ASTEROID_ROCK);
        this.copy(GCBlockTags.ORE_BEARING_GROUND_SOFT_VENUS_ROCK, GCItemTags.ORE_BEARING_GROUND_SOFT_VENUS_ROCK);
        this.copy(GCBlockTags.ORE_BEARING_GROUND_HARD_VENUS_ROCK, GCItemTags.ORE_BEARING_GROUND_HARD_VENUS_ROCK);

        this.copy(ConventionalBlockTags.ORES_IN_GROUND_STONE, ConventionalItemTags.ORES_IN_GROUND_STONE);
        this.copy(ConventionalBlockTags.ORES_IN_GROUND_DEEPSLATE, ConventionalItemTags.ORES_IN_GROUND_DEEPSLATE);
        this.copy(GCBlockTags.ORES_IN_GROUND_MOON_ROCK, GCItemTags.ORES_IN_GROUND_MOON_ROCK);
        this.copy(GCBlockTags.ORES_IN_GROUND_MOON_BASALT, GCItemTags.ORES_IN_GROUND_MOON_BASALT);
        this.copy(GCBlockTags.ORES_IN_GROUND_LUNASLATE, GCItemTags.ORES_IN_GROUND_LUNASLATE);
        this.copy(GCBlockTags.ORES_IN_GROUND_MARS_STONE, GCItemTags.ORES_IN_GROUND_MARS_STONE);
        this.copy(GCBlockTags.ORES_IN_GROUND_ASTEROID_ROCK, GCItemTags.ORES_IN_GROUND_ASTEROID_ROCK);
        this.copy(GCBlockTags.ORES_IN_GROUND_SOFT_VENUS_ROCK, GCItemTags.ORES_IN_GROUND_SOFT_VENUS_ROCK);
        this.copy(GCBlockTags.ORES_IN_GROUND_HARD_VENUS_ROCK, GCItemTags.ORES_IN_GROUND_HARD_VENUS_ROCK);

        this.copy(ConventionalBlockTags.ORE_RATES_DENSE, ConventionalItemTags.ORE_RATES_DENSE);
        this.copy(ConventionalBlockTags.ORE_RATES_SINGULAR, ConventionalItemTags.ORE_RATES_SINGULAR);

        this.copy(BlockTags.IRON_ORES, ItemTags.IRON_ORES);
        this.copy(BlockTags.COPPER_ORES, ItemTags.COPPER_ORES);
        this.copy(GCBlockTags.SILICON_ORES, GCItemTags.SILICON_ORES);
        this.copy(GCBlockTags.TIN_ORES, GCItemTags.TIN_ORES);
        this.copy(GCBlockTags.ALUMINUM_ORES, GCItemTags.ALUMINUM_ORES);
        this.copy(GCBlockTags.CHEESE_ORES, GCItemTags.CHEESE_ORES);
        this.copy(GCBlockTags.LUNAR_SAPPHIRE_ORES, GCItemTags.LUNAR_SAPPHIRE_ORES);
        this.copy(GCBlockTags.OLIVINE_ORES, GCItemTags.OLIVINE_ORES);
        this.copy(GCBlockTags.METEORIC_IRON_ORES, GCItemTags.METEORIC_IRON_ORES);
        this.copy(GCBlockTags.DESH_ORES, GCItemTags.DESH_ORES);
        this.copy(GCBlockTags.TITANIUM_ORES, GCItemTags.TITANIUM_ORES);
        this.copy(GCBlockTags.LEAD_ORES, GCItemTags.LEAD_ORES);
        this.copy(GCBlockTags.SOLAR_ORES, GCItemTags.SOLAR_ORES);

        this.copy(ConventionalBlockTags.ORES, ConventionalItemTags.ORES);

        // STORAGE BLOCK TAGS
        this.copy(GCBlockTags.TIN_BLOCKS, GCItemTags.TIN_BLOCKS);
        this.copy(GCBlockTags.ALUMINUM_BLOCKS, GCItemTags.ALUMINUM_BLOCKS);
        this.copy(GCBlockTags.METEORIC_IRON_BLOCKS, GCItemTags.METEORIC_IRON_BLOCKS);
        this.copy(GCBlockTags.DESH_BLOCKS, GCItemTags.DESH_BLOCKS);
        this.copy(GCBlockTags.TITANIUM_BLOCKS, GCItemTags.TITANIUM_BLOCKS);
        this.copy(GCBlockTags.LEAD_BLOCKS, GCItemTags.LEAD_BLOCKS);

        this.copy(GCBlockTags.SILICON_BLOCKS, GCItemTags.SILICON_BLOCKS);
        this.copy(GCBlockTags.CHEESE_BLOCKS, GCItemTags.CHEESE_BLOCKS);
        this.copy(GCBlockTags.LUNAR_SAPPHIRE_BLOCKS, GCItemTags.LUNAR_SAPPHIRE_BLOCKS);
        this.copy(GCBlockTags.OLIVINE_BLOCKS, GCItemTags.OLIVINE_BLOCKS);

        this.copy(GCBlockTags.RAW_TIN_BLOCKS, GCItemTags.RAW_TIN_BLOCKS);
        this.copy(GCBlockTags.RAW_ALUMINUM_BLOCKS, GCItemTags.RAW_ALUMINUM_BLOCKS);
        this.copy(GCBlockTags.RAW_METEORIC_IRON_BLOCKS, GCItemTags.RAW_METEORIC_IRON_BLOCKS);
        this.copy(GCBlockTags.RAW_DESH_BLOCKS, GCItemTags.RAW_DESH_BLOCKS);
        this.copy(GCBlockTags.RAW_TITANIUM_BLOCKS, GCItemTags.RAW_TITANIUM_BLOCKS);
        this.copy(GCBlockTags.RAW_LEAD_BLOCKS, GCItemTags.RAW_LEAD_BLOCKS);

        this.copy(ConventionalBlockTags.STORAGE_BLOCKS, ConventionalItemTags.STORAGE_BLOCKS);

        this.copy(ConventionalBlockTags.CLUSTERS, ConventionalItemTags.CLUSTERS);

        this.builder(GCItemTags.SILICONS)
                .add(GCItems.SILICON.builtInRegistryHolder().key());

        this.builder(GCItemTags.LUNAR_SAPPHIRES)
                .add(GCItems.LUNAR_SAPPHIRE.builtInRegistryHolder().key());
        this.builder(GCItemTags.OLIVINE_SHARDS)
                .add(GCItems.OLIVINE_SHARD.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.GEMS)
                .addTag(GCItemTags.LUNAR_SAPPHIRES)
                .addTag(GCItemTags.OLIVINE_SHARDS);

        this.builder(GCItemTags.TIN_INGOTS)
                .add(GCItems.TIN_INGOT.builtInRegistryHolder().key());
        this.builder(GCItemTags.ALUMINUM_INGOTS)
                .add(GCItems.ALUMINUM_INGOT.builtInRegistryHolder().key());
        this.builder(GCItemTags.METEORIC_IRON_INGOTS)
                .add(GCItems.METEORIC_IRON_INGOT.builtInRegistryHolder().key());
        this.builder(GCItemTags.DESH_INGOTS)
                .add(GCItems.DESH_INGOT.builtInRegistryHolder().key());
        this.builder(GCItemTags.TITANIUM_INGOTS)
                .add(GCItems.TITANIUM_INGOT.builtInRegistryHolder().key());
        this.builder(GCItemTags.LEAD_INGOTS)
                .add(GCItems.LEAD_INGOT.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.INGOTS)
                .addTag(GCItemTags.TIN_INGOTS)
                .addTag(GCItemTags.ALUMINUM_INGOTS)
                .addTag(GCItemTags.METEORIC_IRON_INGOTS)
                .addTag(GCItemTags.DESH_INGOTS)
                .addTag(GCItemTags.TITANIUM_INGOTS)
                .addTag(GCItemTags.LEAD_INGOTS);

        this.builder(GCItemTags.TIN_RAW_MATERIALS)
                .add(GCItems.RAW_TIN.builtInRegistryHolder().key());
        this.builder(GCItemTags.ALUMINUM_RAW_MATERIALS)
                .add(GCItems.RAW_ALUMINUM.builtInRegistryHolder().key());
        this.builder(GCItemTags.METEORIC_IRON_RAW_MATERIALS)
                .add(GCItems.RAW_METEORIC_IRON.builtInRegistryHolder().key());
        this.builder(GCItemTags.DESH_RAW_MATERIALS)
                .add(GCItems.RAW_DESH.builtInRegistryHolder().key());
        this.builder(GCItemTags.TITANIUM_RAW_MATERIALS)
                .add(GCItems.RAW_TITANIUM.builtInRegistryHolder().key());
        this.builder(GCItemTags.LEAD_RAW_MATERIALS)
                .add(GCItems.RAW_LEAD.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.RAW_MATERIALS)
                .addTag(GCItemTags.TIN_RAW_MATERIALS)
                .addTag(GCItemTags.ALUMINUM_RAW_MATERIALS)
                .addTag(GCItemTags.METEORIC_IRON_RAW_MATERIALS)
                .addTag(GCItemTags.DESH_RAW_MATERIALS)
                .addTag(GCItemTags.TITANIUM_RAW_MATERIALS)
                .addTag(GCItemTags.LEAD_RAW_MATERIALS);

        this.builder(GCItemTags.TIN_NUGGETS)
                .add(GCItems.TIN_NUGGET.builtInRegistryHolder().key());
        this.builder(GCItemTags.ALUMINUM_NUGGETS)
                .add(GCItems.ALUMINUM_NUGGET.builtInRegistryHolder().key());
        this.builder(GCItemTags.METEORIC_IRON_NUGGETS)
                .add(GCItems.METEORIC_IRON_NUGGET.builtInRegistryHolder().key());
        this.builder(GCItemTags.DESH_NUGGETS)
                .add(GCItems.DESH_NUGGET.builtInRegistryHolder().key());
        this.builder(GCItemTags.TITANIUM_NUGGETS)
                .add(GCItems.TITANIUM_NUGGET.builtInRegistryHolder().key());
        this.builder(GCItemTags.LEAD_NUGGETS)
                .add(GCItems.LEAD_NUGGET.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.NUGGETS)
                .addTag(GCItemTags.TIN_NUGGETS)
                .addTag(GCItemTags.ALUMINUM_NUGGETS)
                .addTag(GCItemTags.METEORIC_IRON_NUGGETS)
                .addTag(GCItemTags.DESH_NUGGETS)
                .addTag(GCItemTags.TITANIUM_NUGGETS)
                .addTag(GCItemTags.LEAD_NUGGETS);

        this.builder(GCItemTags.COPPER_PLATES)
                .add(GCItems.COMPRESSED_COPPER.builtInRegistryHolder().key());
        this.builder(GCItemTags.IRON_PLATES)
                .add(GCItems.COMPRESSED_IRON.builtInRegistryHolder().key());
        this.builder(GCItemTags.TIN_PLATES)
                .add(GCItems.COMPRESSED_TIN.builtInRegistryHolder().key());
        this.builder(GCItemTags.ALUMINUM_PLATES)
                .add(GCItems.COMPRESSED_ALUMINUM.builtInRegistryHolder().key());
        this.builder(GCItemTags.BRONZE_PLATES)
                .add(GCItems.COMPRESSED_BRONZE.builtInRegistryHolder().key());
        this.builder(GCItemTags.STEEL_PLATES)
                .add(GCItems.COMPRESSED_STEEL.builtInRegistryHolder().key());
        this.builder(GCItemTags.METEORIC_IRON_PLATES)
                .add(GCItems.COMPRESSED_METEORIC_IRON.builtInRegistryHolder().key());
        this.builder(GCItemTags.DESH_PLATES)
                .add(GCItems.COMPRESSED_DESH.builtInRegistryHolder().key());
        this.builder(GCItemTags.TITANIUM_PLATES)
                .add(GCItems.COMPRESSED_TITANIUM.builtInRegistryHolder().key());
        this.builder(GCItemTags.TIER_1_HEAVY_DUTY_PLATES)
                .add(GCItems.TIER_1_HEAVY_DUTY_PLATE.builtInRegistryHolder().key());
        this.builder(GCItemTags.TIER_2_HEAVY_DUTY_PLATES)
                .add(GCItems.TIER_2_HEAVY_DUTY_PLATE.builtInRegistryHolder().key());
        this.builder(GCItemTags.TIER_3_HEAVY_DUTY_PLATES)
                .add(GCItems.TIER_3_HEAVY_DUTY_PLATE.builtInRegistryHolder().key());
        this.builder(GCItemTags.HEAVY_DUTY_PLATES)
                .addTag(GCItemTags.TIER_1_HEAVY_DUTY_PLATES)
                .addTag(GCItemTags.TIER_2_HEAVY_DUTY_PLATES)
                .addTag(GCItemTags.TIER_3_HEAVY_DUTY_PLATES);
        this.builder(GCItemTags.PLATES)
                .addTag(GCItemTags.COPPER_PLATES)
                .addTag(GCItemTags.IRON_PLATES)
                .addTag(GCItemTags.TIN_PLATES)
                .addTag(GCItemTags.ALUMINUM_PLATES)
                .addTag(GCItemTags.BRONZE_PLATES)
                .addTag(GCItemTags.STEEL_PLATES)
                .addTag(GCItemTags.METEORIC_IRON_PLATES)
                .addTag(GCItemTags.DESH_PLATES)
                .addTag(GCItemTags.TITANIUM_PLATES)
                .addTag(GCItemTags.HEAVY_DUTY_PLATES);

        this.builder(GCItemTags.STEEL_RODS)
                .add(GCItems.STEEL_POLE.builtInRegistryHolder().key());
        this.builder(GCItemTags.DESH_RODS)
                .add(GCItems.DESH_STICK.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.RODS)
                .addTag(GCItemTags.STEEL_RODS)
                .addTag(GCItemTags.DESH_RODS);

        this.builder(GCItemTags.TIN_CANISTERS)
                .add(GCItems.TIN_CANISTER.builtInRegistryHolder().key());
        this.builder(GCItemTags.COPPER_CANISTERS)
                .add(GCItems.COPPER_CANISTER.builtInRegistryHolder().key());
        this.builder(GCItemTags.CANISTERS)
                .addTag(GCItemTags.TIN_CANISTERS)
                .addTag(GCItemTags.COPPER_CANISTERS);

        this.builder(GCItemTags.SOLAR_DUSTS)
                .add(GCItems.SOLAR_DUST.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.DUSTS)
                .addTag(GCItemTags.SOLAR_DUSTS);

        this.builder(ConventionalItemTags.BREAD_FOODS)
                .add(GCItems.BURGER_BUN.builtInRegistryHolder().key());
        this.builder(ItemTags.MEAT)
                .add(GCItems.GROUND_BEEF.builtInRegistryHolder().key())
                .add(GCItems.BEEF_PATTY.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.RAW_MEAT_FOODS)
                .add(GCItems.GROUND_BEEF.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.COOKED_MEAT_FOODS)
                .add(GCItems.BEEF_PATTY.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.EDIBLE_WHEN_PLACED_FOODS)
                .add(GCBlocks.MOON_CHEESE_WHEEL.asItem().builtInRegistryHolder().key());
        this.builder(GCItemTags.CHEESE_FOODS)
                .add(GCItems.MOON_CHEESE_CURD.builtInRegistryHolder().key())
                .add(GCItems.MOON_CHEESE_SLICE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_CHEESE_WHEEL.asItem().builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.FOODS)
                .addTag(GCItemTags.CHEESE_FOODS)
                .addTag(GCItemTags.CANNED_FOODS)
                .add(GCItems.CHEESEBURGER.builtInRegistryHolder().key())
                .add(GCItems.MOON_TANGLE_FRUIT.builtInRegistryHolder().key());

        this.builder(GCItemTags.CANNED_FOODS)
                .add(GCItems.CANNED_FOOD.builtInRegistryHolder().key());
        this.builder(GCItemTags.UNCANNABLE_FOODS)
                .forceAddTag(ConventionalItemTags.DRINKS);

        this.builder(GCItemTags.BURGER_BUN_SEEDS)
                .forceAddTag(ConventionalItemTags.PUMPKIN_SEEDS)
                .addOptionalTag(GCItemTags.SESAME_SEEDS)
                .addOptionalTag(GCItemTags.POPPY_SEEDS)
                .addOptionalTag(GCItemTags.SUNFLOWER_SEEDS)
                .addOptionalTag(GCItemTags.CHIA_SEEDS)
                .addOptionalTag(GCItemTags.FLAX_SEEDS);

        this.builder(ItemTags.WOLF_FOOD)
                .add(GCItems.MOON_CHEESE_CURD.builtInRegistryHolder().key())
                .add(GCItems.MOON_CHEESE_SLICE.builtInRegistryHolder().key());

        this.builder(GCItemTags.ROCKET_STORAGE_UPGRADE_ITEMS)
                .forceAddTag(ConventionalItemTags.WOODEN_CHESTS)
                .forceAddTag(ConventionalItemTags.WOODEN_BARRELS);

        this.builder(ConventionalItemTags.MUSIC_DISCS)
                .add(GCItems.LEGACY_MUSIC_DISC_MARS.builtInRegistryHolder().key())
                .add(GCItems.LEGACY_MUSIC_DISC_MIMAS.builtInRegistryHolder().key())
                .add(GCItems.LEGACY_MUSIC_DISC_ORBIT.builtInRegistryHolder().key())
                .add(GCItems.LEGACY_MUSIC_DISC_SPACERACE.builtInRegistryHolder().key());
        this.builder(GCItemTags.EVOLVED_CREEPER_DROP_MUSIC_DISCS)
                .add(GCItems.LEGACY_MUSIC_DISC_MARS.builtInRegistryHolder().key())
                .add(GCItems.LEGACY_MUSIC_DISC_MIMAS.builtInRegistryHolder().key())
                .add(GCItems.LEGACY_MUSIC_DISC_ORBIT.builtInRegistryHolder().key())
                .add(GCItems.LEGACY_MUSIC_DISC_SPACERACE.builtInRegistryHolder().key());

        this.builder(GCItemTags.OIL_BUCKETS).add(GCItems.CRUDE_OIL_BUCKET.builtInRegistryHolder().key());
        this.builder(GCItemTags.FUEL_BUCKETS).add(GCItems.FUEL_BUCKET.builtInRegistryHolder().key());
        this.builder(GCItemTags.SULFURIC_ACID_BUCKETS).add(GCItems.SULFURIC_ACID_BUCKET.builtInRegistryHolder().key());
        this.builder(ConventionalItemTags.BUCKETS)
                .addTag(GCItemTags.OIL_BUCKETS)
                .addTag(GCItemTags.FUEL_BUCKETS)
                .addTag(GCItemTags.SULFURIC_ACID_BUCKETS);

        this.copy(GCBlockTags.STAIRS, GCItemTags.STAIRS);
        this.copy(GCBlockTags.SLABS, GCItemTags.SLABS);
        this.copy(GCBlockTags.WALLS, GCItemTags.WALLS);
        this.builder(TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("stairs"))).addTag(GCItemTags.STAIRS);
        this.builder(TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("slabs"))).addTag(GCItemTags.SLABS);
        this.builder(ItemTags.WALLS).addTag(GCItemTags.WALLS);

        this.copy(ConventionalBlockTags.STONES, ConventionalItemTags.STONES);

        this.copy(GCBlockTags.MOON_COBBLESTONES, GCItemTags.MOON_COBBLESTONES);
        this.copy(GCBlockTags.LUNASLATE_COBBLESTONES, GCItemTags.LUNASLATE_COBBLESTONES);
        this.copy(GCBlockTags.MARS_COBBLESTONES, GCItemTags.MARS_COBBLESTONES);
        this.copy(ConventionalBlockTags.COBBLESTONES, ConventionalItemTags.COBBLESTONES);

        this.copy(GCBlockTags.ASTEROID_ROCKS, GCItemTags.ASTEROID_ROCKS);

        this.copy(GCBlockTags.DECORATION_BLOCKS, GCItemTags.DECORATION_BLOCKS);
        this.copy(GCBlockTags.ALUMINUM_DECORATION_BLOCKS, GCItemTags.ALUMINUM_DECORATION_BLOCKS);
        this.copy(GCBlockTags.BRONZE_DECORATION_BLOCKS, GCItemTags.BRONZE_DECORATION_BLOCKS);
        this.copy(GCBlockTags.COPPER_DECORATION_BLOCKS, GCItemTags.COPPER_DECORATION_BLOCKS);
        this.copy(GCBlockTags.DARK_DECORATION_BLOCKS, GCItemTags.DARK_DECORATION_BLOCKS);
        this.copy(GCBlockTags.IRON_DECORATION_BLOCKS, GCItemTags.IRON_DECORATION_BLOCKS);
        this.copy(GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS, GCItemTags.METEORIC_IRON_DECORATION_BLOCKS);
        this.copy(GCBlockTags.STEEL_DECORATION_BLOCKS, GCItemTags.STEEL_DECORATION_BLOCKS);
        this.copy(GCBlockTags.TIN_DECORATION_BLOCKS, GCItemTags.TIN_DECORATION_BLOCKS);
        this.copy(GCBlockTags.TITANIUM_DECORATION_BLOCKS, GCItemTags.TITANIUM_DECORATION_BLOCKS);

        this.builder(ItemTags.STONE_TOOL_MATERIALS)
                .add(GCBlocks.COBBLED_MOON_ROCK.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.COBBLED_LUNASLATE.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.MARS_COBBLESTONE.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_1.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_2.asItem().builtInRegistryHolder().key());
        this.builder(ItemTags.STONE_CRAFTING_MATERIALS)
                .add(GCBlocks.COBBLED_MOON_ROCK.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.COBBLED_LUNASLATE.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.MARS_COBBLESTONE.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_1.asItem().builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_2.asItem().builtInRegistryHolder().key());

        this.copy(ConventionalBlockTags.PLAYER_WORKSTATIONS_CRAFTING_TABLES, ConventionalItemTags.PLAYER_WORKSTATIONS_CRAFTING_TABLES);

        this.copy(ConventionalBlockTags.VILLAGER_JOB_SITES, ConventionalItemTags.VILLAGER_JOB_SITES);
    }

}
