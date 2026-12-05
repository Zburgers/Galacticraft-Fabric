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

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlockRegistry;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCRegistry;
import dev.galacticraft.mod.tag.GCBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.util.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class GCBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public GCBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    public static final Map<DyeColor, TagKey<Block>> DYED_BLOCK_TAGS = Util.make(new EnumMap<>(DyeColor.class), map -> {
        map.put(DyeColor.WHITE, ConventionalBlockTags.WHITE_DYED);
        map.put(DyeColor.ORANGE, ConventionalBlockTags.ORANGE_DYED);
        map.put(DyeColor.MAGENTA, ConventionalBlockTags.MAGENTA_DYED);
        map.put(DyeColor.LIGHT_BLUE, ConventionalBlockTags.LIGHT_BLUE_DYED);
        map.put(DyeColor.YELLOW, ConventionalBlockTags.YELLOW_DYED);
        map.put(DyeColor.LIME, ConventionalBlockTags.LIME_DYED);
        map.put(DyeColor.PINK, ConventionalBlockTags.PINK_DYED);
        map.put(DyeColor.GRAY, ConventionalBlockTags.GRAY_DYED);
        map.put(DyeColor.LIGHT_GRAY, ConventionalBlockTags.LIGHT_GRAY_DYED);
        map.put(DyeColor.CYAN, ConventionalBlockTags.CYAN_DYED);
        map.put(DyeColor.PURPLE, ConventionalBlockTags.PURPLE_DYED);
        map.put(DyeColor.BLUE, ConventionalBlockTags.BLUE_DYED);
        map.put(DyeColor.BROWN, ConventionalBlockTags.BROWN_DYED);
        map.put(DyeColor.GREEN, ConventionalBlockTags.GREEN_DYED);
        map.put(DyeColor.RED, ConventionalBlockTags.RED_DYED);
        map.put(DyeColor.BLACK, ConventionalBlockTags.BLACK_DYED);
    });

    protected<T extends Block> void addColorSet(GCRegistry.ColorSet<T> set, @Nullable TagKey<Block> blockTag) {
        for (Map.Entry<DyeColor, TagKey<Block>> entry : DYED_BLOCK_TAGS.entrySet()) {
            this.builder(entry.getValue()).add(set.get(entry.getKey()).builtInRegistryHolder().key());
            if (blockTag != null) {
                this.builder(blockTag).add(set.get(entry.getKey()).builtInRegistryHolder().key());
            }
        }
    }

    protected<T extends Block> void addColorSet(GCRegistry.ColorSet<T> set) {
        this.addColorSet(set, null);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.builder(GCBlockTags.SEALABLE)
                .add(GCBlocks.AIR_LOCK_SEAL.builtInRegistryHolder().key())
                .add(GCBlocks.ROCKET_WORKBENCH.builtInRegistryHolder().key())
                .add(GCBlocks.CRYOGENIC_CHAMBER.builtInRegistryHolder().key())
                .add(GCBlocks.CRYOGENIC_CHAMBER_PART.builtInRegistryHolder().key());
        this.builder(GCBlockTags.UNSEALABLE)
                .forceAddTag(BlockTags.LEAVES)
                .add(Blocks.MANGROVE_ROOTS.builtInRegistryHolder().key())
                .addAll(Blocks.COPPER_GRATE.asList().stream().map(block -> block.builtInRegistryHolder().key()))
                .add(Blocks.SPAWNER.builtInRegistryHolder().key())
                .add(Blocks.TRIAL_SPAWNER.builtInRegistryHolder().key())
                .add(Blocks.VAULT.builtInRegistryHolder().key())
                .add(GCBlocks.BOSS_SPAWNER.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_CHEESE_LEAVES.builtInRegistryHolder().key());

        this.builder(GCBlockTags.FOOTPRINTS)
                .add(GCBlocks.MOON_TURF.builtInRegistryHolder().key());

        this.builder(GCBlockTags.INFINIBURN_MOON)
                .add(GCBlocks.MOON_BASALT_BRICK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.INFINIBURN_VENUS);
        this.builder(GCBlockTags.INFINIBURN_ASTEROID);
        this.builder(GCBlockTags.INFINIBURN_SATELLITE);
        this.builder(GCBlockTags.BASE_STONE_MOON)
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.MOON_CARVER_REPLACEABLES)
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_SURFACE_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_BASALT.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_DIRT.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_TURF.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.OLIVINE_CAVE_REPLACEABLES)
                .add(GCBlocks.LUNASLATE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.OLIVINE_CAVE_INTERNALS)
                .add(GCBlocks.OLIVINE_BLOCK.builtInRegistryHolder().key())
                .add(GCBlocks.OLIVINE_CLUSTER.builtInRegistryHolder().key())
                .add(GCBlocks.BUDDING_OLIVINE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.MOON_CRATER_CARVER_REPLACEABLES)
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_SURFACE_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_BASALT.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_DIRT.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_TURF.builtInRegistryHolder().key())
                .add(GCBlocks.DENSE_ICE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE.builtInRegistryHolder().key());

        this.builder(GCBlockTags.MOON_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.LUNASLATE_ORE_REPLACEABLES)
                .add(GCBlocks.LUNASLATE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.MOON_BASALT_ORE_REPLACEABLES)
                .add(GCBlocks.MOON_BASALT.builtInRegistryHolder().key());
        this.builder(GCBlockTags.MARS_STONE_ORE_REPLACEABLES)
                .add(GCBlocks.MARS_STONE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ASTEROID_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.ASTEROID_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_1.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_2.builtInRegistryHolder().key());
        this.builder(GCBlockTags.SOFT_VENUS_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.SOFT_VENUS_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.HARD_VENUS_ROCK_ORE_REPLACEABLES)
                .add(GCBlocks.HARD_VENUS_ROCK.builtInRegistryHolder().key());

        this.builder(GCBlockTags.ORE_BEARING_GROUND_MOON_ROCK)
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORE_BEARING_GROUND_LUNASLATE)
                .add(GCBlocks.LUNASLATE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORE_BEARING_GROUND_MOON_BASALT)
                .add(GCBlocks.MOON_BASALT.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORE_BEARING_GROUND_MARS_STONE)
                .add(GCBlocks.MARS_STONE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORE_BEARING_GROUND_ASTEROID_ROCK)
                .add(GCBlocks.ASTEROID_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORE_BEARING_GROUND_SOFT_VENUS_ROCK)
                .add(GCBlocks.SOFT_VENUS_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORE_BEARING_GROUND_HARD_VENUS_ROCK)
                .add(GCBlocks.HARD_VENUS_ROCK.builtInRegistryHolder().key());

        this.builder(ConventionalBlockTags.ORES_IN_GROUND_STONE)
                .add(GCBlocks.SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ALUMINUM_ORE.builtInRegistryHolder().key());
        this.builder(ConventionalBlockTags.ORES_IN_GROUND_DEEPSLATE)
                .add(GCBlocks.DEEPSLATE_SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_ALUMINUM_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_MOON_ROCK)
                .add(GCBlocks.MOON_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_CHEESE_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNAR_SAPPHIRE_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_LUNASLATE)
                .add(GCBlocks.LUNASLATE_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE_TIN_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_MOON_BASALT)
                .add(GCBlocks.OLIVINE_BASALT.builtInRegistryHolder().key())
                .add(GCBlocks.RICH_OLIVINE_BASALT.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_MARS_STONE)
                .add(GCBlocks.MARS_IRON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DESH_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_ASTEROID_ROCK)
                .add(GCBlocks.ASTEROID_IRON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ILMENITE_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_SOFT_VENUS_ROCK)
                .add(GCBlocks.VENUS_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.SOLAR_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ORES_IN_GROUND_HARD_VENUS_ROCK)
                .add(GCBlocks.GALENA_ORE.builtInRegistryHolder().key());

        // Ores that drop more than one item on average without fortune
        this.builder(ConventionalBlockTags.ORE_RATES_DENSE)
                .add(GCBlocks.MOON_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_CHEESE_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.OLIVINE_BASALT.builtInRegistryHolder().key());

        // Ores that drop one item on average without fortune
        this.builder(ConventionalBlockTags.ORE_RATES_SINGULAR)
                .add(GCBlocks.MARS_IRON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_IRON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNAR_SAPPHIRE_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.RICH_OLIVINE_BASALT.builtInRegistryHolder().key())
                .add(GCBlocks.FALLEN_METEOR.builtInRegistryHolder().key())
                .add(GCBlocks.DESH_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ILMENITE_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.GALENA_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.SOLAR_ORE.builtInRegistryHolder().key());

        // ORE TAGS
        this.builder(BlockTags.IRON_ORES)
                .add(GCBlocks.MARS_IRON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_IRON_ORE.builtInRegistryHolder().key());
        this.builder(BlockTags.COPPER_ORES)
                .add(GCBlocks.MOON_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_COPPER_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_COPPER_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.SILICON_ORES)
                .add(GCBlocks.SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_SILICON_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_SILICON_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.TIN_ORES)
                .add(GCBlocks.TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_TIN_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_TIN_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ALUMINUM_ORES)
                .add(GCBlocks.ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.DEEPSLATE_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ALUMINUM_ORE.builtInRegistryHolder().key())
                .add(GCBlocks.VENUS_ALUMINUM_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.CHEESE_ORES)
                .add(GCBlocks.MOON_CHEESE_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.LUNAR_SAPPHIRE_ORES)
                .add(GCBlocks.LUNAR_SAPPHIRE_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.OLIVINE_ORES)
                .add(GCBlocks.OLIVINE_BASALT.builtInRegistryHolder().key())
                .add(GCBlocks.RICH_OLIVINE_BASALT.builtInRegistryHolder().key());
        this.builder(GCBlockTags.METEORIC_IRON_ORES)
                .add(GCBlocks.FALLEN_METEOR.builtInRegistryHolder().key());
        this.builder(GCBlockTags.DESH_ORES)
                .add(GCBlocks.DESH_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.TITANIUM_ORES)
                .add(GCBlocks.ILMENITE_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.LEAD_ORES)
                .add(GCBlocks.GALENA_ORE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.SOLAR_ORES)
                .add(GCBlocks.SOLAR_ORE.builtInRegistryHolder().key());
        this.builder(ConventionalBlockTags.ORES)
                .addTag(GCBlockTags.SILICON_ORES)
                .addTag(GCBlockTags.TIN_ORES)
                .addTag(GCBlockTags.ALUMINUM_ORES)
                .addTag(GCBlockTags.CHEESE_ORES)
                .addTag(GCBlockTags.LUNAR_SAPPHIRE_ORES)
                .addTag(GCBlockTags.OLIVINE_ORES)
                .addTag(GCBlockTags.METEORIC_IRON_ORES)
                .addTag(GCBlockTags.DESH_ORES)
                .addTag(GCBlockTags.TITANIUM_ORES)
                .addTag(GCBlockTags.LEAD_ORES)
                .addTag(GCBlockTags.SOLAR_ORES);

        // STORAGE BLOCK TAGS
        this.builder(GCBlockTags.TIN_BLOCKS)
                .add(GCBlocks.TIN_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.ALUMINUM_BLOCKS)
                .add(GCBlocks.ALUMINUM_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.METEORIC_IRON_BLOCKS)
                .add(GCBlocks.METEORIC_IRON_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.DESH_BLOCKS)
                .add(GCBlocks.DESH_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.TITANIUM_BLOCKS)
                .add(GCBlocks.TITANIUM_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.LEAD_BLOCKS)
                .add(GCBlocks.LEAD_BLOCK.builtInRegistryHolder().key());

        this.builder(GCBlockTags.SILICON_BLOCKS)
                .add(GCBlocks.SILICON_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.CHEESE_BLOCKS)
                .add(GCBlocks.MOON_CHEESE_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.LUNAR_SAPPHIRE_BLOCKS)
                .add(GCBlocks.LUNAR_SAPPHIRE_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.OLIVINE_BLOCKS)
                .add(GCBlocks.OLIVINE_BLOCK.builtInRegistryHolder().key())
                .add(GCBlocks.BUDDING_OLIVINE.builtInRegistryHolder().key());

        this.builder(GCBlockTags.RAW_TIN_BLOCKS)
                .add(GCBlocks.RAW_TIN_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.RAW_ALUMINUM_BLOCKS)
                .add(GCBlocks.RAW_ALUMINUM_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.RAW_METEORIC_IRON_BLOCKS)
                .add(GCBlocks.RAW_METEORIC_IRON_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.RAW_DESH_BLOCKS)
                .add(GCBlocks.RAW_DESH_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.RAW_TITANIUM_BLOCKS)
                .add(GCBlocks.RAW_TITANIUM_BLOCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.RAW_LEAD_BLOCKS)
                .add(GCBlocks.RAW_LEAD_BLOCK.builtInRegistryHolder().key());

        this.builder(ConventionalBlockTags.STORAGE_BLOCKS)
                .addTag(GCBlockTags.TIN_BLOCKS)
                .addTag(GCBlockTags.ALUMINUM_BLOCKS)
                .addTag(GCBlockTags.METEORIC_IRON_BLOCKS)
                .addTag(GCBlockTags.DESH_BLOCKS)
                .addTag(GCBlockTags.TITANIUM_BLOCKS)
                .addTag(GCBlockTags.LEAD_BLOCKS)
                .addTag(GCBlockTags.SILICON_BLOCKS)
                .addTag(GCBlockTags.CHEESE_BLOCKS)
                .addTag(GCBlockTags.LUNAR_SAPPHIRE_BLOCKS)
                .addTag(GCBlockTags.OLIVINE_BLOCKS)
                .addTag(GCBlockTags.RAW_TIN_BLOCKS)
                .addTag(GCBlockTags.RAW_ALUMINUM_BLOCKS)
                .addTag(GCBlockTags.RAW_METEORIC_IRON_BLOCKS)
                .addTag(GCBlockTags.RAW_DESH_BLOCKS)
                .addTag(GCBlockTags.RAW_TITANIUM_BLOCKS)
                .addTag(GCBlockTags.RAW_LEAD_BLOCKS);

        this.builder(ConventionalBlockTags.STONES)
                .add(GCBlocks.MOON_SURFACE_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.LUNASLATE.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_SURFACE_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_SUB_SURFACE_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.MARS_STONE.builtInRegistryHolder().key())
                .add(GCBlocks.SOFT_VENUS_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.HARD_VENUS_ROCK.builtInRegistryHolder().key());

        this.builder(GCBlockTags.MOON_COBBLESTONES)
                .add(GCBlocks.COBBLED_MOON_ROCK.builtInRegistryHolder().key());
        this.builder(GCBlockTags.LUNASLATE_COBBLESTONES)
                .add(GCBlocks.COBBLED_LUNASLATE.builtInRegistryHolder().key());
        this.builder(GCBlockTags.MARS_COBBLESTONES)
                .add(GCBlocks.MARS_COBBLESTONE.builtInRegistryHolder().key());
        this.builder(ConventionalBlockTags.COBBLESTONES)
                .addTag(GCBlockTags.MOON_COBBLESTONES)
                .addTag(GCBlockTags.LUNASLATE_COBBLESTONES)
                .addTag(GCBlockTags.MARS_COBBLESTONES);

        this.builder(GCBlockTags.ASTEROID_ROCKS)
                .add(GCBlocks.ASTEROID_ROCK.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_1.builtInRegistryHolder().key())
                .add(GCBlocks.ASTEROID_ROCK_2.builtInRegistryHolder().key());

        this.builder(BlockTags.ICE)
                .add(GCBlocks.DENSE_ICE.builtInRegistryHolder().key());

        this.builder(ConventionalBlockTags.CLUSTERS)
                .add(GCBlocks.OLIVINE_CLUSTER.builtInRegistryHolder().key());

        this.builder(ConventionalBlockTags.PLAYER_WORKSTATIONS_CRAFTING_TABLES)
                .add(GCBlocks.MAGNETIC_CRAFTING_TABLE.builtInRegistryHolder().key());

        this.builder(ConventionalBlockTags.VILLAGER_JOB_SITES)
                .add(GCBlocks.LUNAR_CARTOGRAPHY_TABLE.builtInRegistryHolder().key());

        this.builder(GCBlockTags.MACHINES).add(
                GCBlocks.CIRCUIT_FABRICATOR.builtInRegistryHolder().key(),
                GCBlocks.COMPRESSOR.builtInRegistryHolder().key(),
                GCBlocks.ELECTRIC_COMPRESSOR.builtInRegistryHolder().key(),
                GCBlocks.COAL_GENERATOR.builtInRegistryHolder().key(),
                GCBlocks.BASIC_SOLAR_PANEL.builtInRegistryHolder().key(),
                GCBlocks.ADVANCED_SOLAR_PANEL.builtInRegistryHolder().key(),
                GCBlocks.ENERGY_STORAGE_MODULE.builtInRegistryHolder().key(),
                GCBlocks.ELECTRIC_FURNACE.builtInRegistryHolder().key(),
                GCBlocks.ELECTRIC_ARC_FURNACE.builtInRegistryHolder().key(),
                GCBlocks.REFINERY.builtInRegistryHolder().key(),
                GCBlocks.FUEL_LOADER.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_COLLECTOR.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_SEALER.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_DECOMPRESSOR.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_DETECTOR.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_COMPRESSOR.builtInRegistryHolder().key(),
                GCBlocks.OXYGEN_STORAGE_MODULE.builtInRegistryHolder().key(),
                GCBlocks.FOOD_CANNER.builtInRegistryHolder().key(),
                GCBlocks.ROCKET_WORKBENCH.builtInRegistryHolder().key()
        );

        this.builder(GCBlockTags.GLASS_FLUID_PIPES).add(GCBlocks.GLASS_FLUID_PIPE.builtInRegistryHolder().key()).addTag(GCBlockTags.STAINED_GLASS_FLUID_PIPES);
        this.builder(GCBlockTags.SEALABLE_FLUID_PIPES).add(GCBlocks.SEALABLE_FLUID_PIPE.builtInRegistryHolder().key()).addTag(GCBlockTags.STAINED_SEALABLE_FLUID_PIPES);
        for (Map.Entry<DyeColor, TagKey<Block>> entry : DYED_BLOCK_TAGS.entrySet()) {
            PipeColor color = PipeColor.fromDye(entry.getKey());
            Block glassPipe = GCBlocks.GLASS_FLUID_PIPES.get(color);
            Block sealablePipe = GCBlocks.SEALABLE_FLUID_PIPES.get(color);
            this.builder(entry.getValue()).add(glassPipe.builtInRegistryHolder().key(), sealablePipe.builtInRegistryHolder().key());
            this.builder(GCBlockTags.STAINED_GLASS_FLUID_PIPES).add(glassPipe.builtInRegistryHolder().key());
            this.builder(GCBlockTags.STAINED_SEALABLE_FLUID_PIPES).add(sealablePipe.builtInRegistryHolder().key());
        }

        this.addColorSet(GCBlocks.FLAGS, GCBlockTags.FLAGS);

        this.builder(BlockTags.CLIMBABLE)
                .add(GCBlocks.TIN_LADDER.builtInRegistryHolder().key())
                .add(GCBlocks.CAVERNOUS_VINES.builtInRegistryHolder().key())
                .add(GCBlocks.CAVERNOUS_VINES_PLANT.builtInRegistryHolder().key());

        this.builder(BlockTags.WALL_POST_OVERRIDE)
                .add(GCBlocks.GLOWSTONE_TORCH.builtInRegistryHolder().key())
                .add(GCBlocks.UNLIT_TORCH.builtInRegistryHolder().key())
                .add(GCBlocks.UNLIT_SOUL_TORCH.builtInRegistryHolder().key());

        this.builder(BlockTags.DRAGON_IMMUNE)
                .add(GCBlocks.AIR_LOCK_SEAL.builtInRegistryHolder().key());

        this.builder(BlockTags.WITHER_IMMUNE)
                .add(GCBlocks.AIR_LOCK_SEAL.builtInRegistryHolder().key());

        this.builder(BlockTags.ENDERMAN_HOLDABLE)
                .add(GCBlocks.MOON_TURF.builtInRegistryHolder().key())
                .add(GCBlocks.FALLEN_METEOR.builtInRegistryHolder().key());

        // Cheese Candle Tags
        this.builder(BlockTags.CANDLE_CAKES).add(
                GCBlocks.CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.WHITE_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.ORANGE_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.MAGENTA_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.YELLOW_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.LIME_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.PINK_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.GRAY_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.CYAN_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.PURPLE_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.BLUE_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.BROWN_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.GREEN_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.RED_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key(),
                GCBlocks.BLACK_CANDLE_MOON_CHEESE_WHEEL.builtInRegistryHolder().key()
        );

        var stairs = List.of(
                GCBlocks.MOON_SURFACE_ROCK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.MOON_ROCK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.MOON_ROCK_BRICK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.CRACKED_MOON_ROCK_BRICK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.POLISHED_MOON_ROCK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.LUNASLATE_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.COBBLED_MOON_ROCK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.COBBLED_LUNASLATE_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.MOON_BASALT_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.MOON_BASALT_BRICK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.CRACKED_MOON_BASALT_BRICK_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.MARS_STONE_STAIRS.builtInRegistryHolder().key(),
                GCBlocks.MARS_COBBLESTONE_STAIRS.builtInRegistryHolder().key()
        );

        var slabs = List.of(
                GCBlocks.MOON_SURFACE_ROCK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.MOON_ROCK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.MOON_ROCK_BRICK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.CRACKED_MOON_ROCK_BRICK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.POLISHED_MOON_ROCK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.LUNASLATE_SLAB.builtInRegistryHolder().key(),
                GCBlocks.COBBLED_MOON_ROCK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.COBBLED_LUNASLATE_SLAB.builtInRegistryHolder().key(),
                GCBlocks.MOON_BASALT_SLAB.builtInRegistryHolder().key(),
                GCBlocks.MOON_BASALT_BRICK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.CRACKED_MOON_BASALT_BRICK_SLAB.builtInRegistryHolder().key(),
                GCBlocks.MARS_STONE_SLAB.builtInRegistryHolder().key(),
                GCBlocks.MARS_COBBLESTONE_SLAB.builtInRegistryHolder().key()
        );

        var walls = List.of(
                GCBlocks.MOON_SURFACE_ROCK_WALL.builtInRegistryHolder().key(),
                GCBlocks.MOON_ROCK_WALL.builtInRegistryHolder().key(),
                GCBlocks.MOON_ROCK_BRICK_WALL.builtInRegistryHolder().key(),
                GCBlocks.CRACKED_MOON_ROCK_BRICK_WALL.builtInRegistryHolder().key(),
                GCBlocks.POLISHED_MOON_ROCK_WALL.builtInRegistryHolder().key(),
                GCBlocks.LUNASLATE_WALL.builtInRegistryHolder().key(),
                GCBlocks.COBBLED_MOON_ROCK_WALL.builtInRegistryHolder().key(),
                GCBlocks.COBBLED_LUNASLATE_WALL.builtInRegistryHolder().key(),
                GCBlocks.MOON_BASALT_WALL.builtInRegistryHolder().key(),
                GCBlocks.MOON_BASALT_BRICK_WALL.builtInRegistryHolder().key(),
                GCBlocks.CRACKED_MOON_BASALT_BRICK_WALL.builtInRegistryHolder().key(),
                GCBlocks.MARS_STONE_WALL.builtInRegistryHolder().key(),
                GCBlocks.MARS_COBBLESTONE_WALL.builtInRegistryHolder().key()
        );

        List<GCBlockRegistry.DecorationSet> decorations = GCBlocks.BLOCKS.getDecorations();

        Map<String, TagKey<Block>> decoTags = new HashMap<>();

        decoTags.put("aluminum_decoration", GCBlockTags.ALUMINUM_DECORATION_BLOCKS);
        decoTags.put("bronze_decoration", GCBlockTags.BRONZE_DECORATION_BLOCKS);
        decoTags.put("copper_decoration", GCBlockTags.COPPER_DECORATION_BLOCKS);
        decoTags.put("iron_decoration", GCBlockTags.IRON_DECORATION_BLOCKS);
        decoTags.put("meteoric_iron_decoration", GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS);
        decoTags.put("steel_decoration", GCBlockTags.STEEL_DECORATION_BLOCKS);
        decoTags.put("tin_decoration", GCBlockTags.TIN_DECORATION_BLOCKS);
        decoTags.put("titanium_decoration", GCBlockTags.TITANIUM_DECORATION_BLOCKS);
        decoTags.put("dark_decoration", GCBlockTags.DARK_DECORATION_BLOCKS);

        var stairsBuilder = this.builder(GCBlockTags.STAIRS).addAll(stairs.stream());
        var slabBuilder = this.builder(GCBlockTags.SLABS).addAll(slabs.stream());
        var wallBuilder = this.builder(GCBlockTags.WALLS).addAll(walls.stream());

        String decoSetId;
        for (GCBlockRegistry.DecorationSet decorationSet : decorations) {
            stairsBuilder.add(decorationSet.stairs().builtInRegistryHolder().key(), decorationSet.detailedStairs().builtInRegistryHolder().key());
            slabBuilder.add(decorationSet.slab().builtInRegistryHolder().key(), decorationSet.detailedSlab().builtInRegistryHolder().key());
            wallBuilder.add(decorationSet.wall().builtInRegistryHolder().key(), decorationSet.detailedWall().builtInRegistryHolder().key());

            decoSetId = decorationSet.block().getDescriptionId();
            decoSetId = decoSetId.substring(decoSetId.lastIndexOf(".") + 1);
            this.builder(decoTags.get(decoSetId))
                    .add(decorationSet.block().builtInRegistryHolder().key(), decorationSet.stairs().builtInRegistryHolder().key(), decorationSet.slab().builtInRegistryHolder().key(), decorationSet.wall().builtInRegistryHolder().key())
                    .add(decorationSet.detailedBlock().builtInRegistryHolder().key(), decorationSet.detailedStairs().builtInRegistryHolder().key(), decorationSet.detailedSlab().builtInRegistryHolder().key(), decorationSet.detailedWall().builtInRegistryHolder().key());
        }

        this.builder(BlockTags.STAIRS).addTag(GCBlockTags.STAIRS);
        this.builder(BlockTags.SLABS).addTag(GCBlockTags.SLABS);
        this.builder(BlockTags.WALLS).addTag(GCBlockTags.WALLS);

        this.builder(GCBlockTags.DECORATION_BLOCKS)
                .addTag(GCBlockTags.ALUMINUM_DECORATION_BLOCKS)
                .addTag(GCBlockTags.BRONZE_DECORATION_BLOCKS)
                .addTag(GCBlockTags.COPPER_DECORATION_BLOCKS)
                .addTag(GCBlockTags.IRON_DECORATION_BLOCKS)
                .addTag(GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS)
                .addTag(GCBlockTags.STEEL_DECORATION_BLOCKS)
                .addTag(GCBlockTags.TIN_DECORATION_BLOCKS)
                .addTag(GCBlockTags.TITANIUM_DECORATION_BLOCKS)
                .addTag(GCBlockTags.DARK_DECORATION_BLOCKS);

        this.builder(GCBlockTags.METEORIC_IRON_DECORATION_BLOCKS)
                .add(GCBlocks.METEORIC_IRON_DOOR.builtInRegistryHolder().key());

        this.builder(BlockTags.MINEABLE_WITH_PICKAXE)
                .forceAddTag(GCBlockTags.MACHINES)
                .addAll(stairs.stream())
                .addAll(slabs.stream())
                .addAll(walls.stream())
                .addAll(Arrays.stream(PipeColor.byRainbowOrder()).map(GCBlocks.GLASS_FLUID_PIPES::get).map(block -> block.builtInRegistryHolder().key()))
                .addAll(Arrays.stream(PipeColor.byRainbowOrder()).map(GCBlocks.SEALABLE_FLUID_PIPES::get).map(block -> block.builtInRegistryHolder().key()))
                .addAll(GCBlocks.FLAGS.colorMap().values().stream().map(block -> block.builtInRegistryHolder().key()))
                .add(
                        GCBlocks.MARS_IRON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_IRON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.LUNASLATE_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MARS_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.VENUS_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.SILICON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.DEEPSLATE_SILICON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_SILICON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.DEEPSLATE_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.LUNASLATE_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MARS_TIN_ORE.builtInRegistryHolder().key(), GCBlocks.VENUS_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.DEEPSLATE_ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.VENUS_ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_CHEESE_ORE.builtInRegistryHolder().key(),
                        GCBlocks.LUNAR_SAPPHIRE_ORE.builtInRegistryHolder().key(),
                        GCBlocks.OLIVINE_BASALT.builtInRegistryHolder().key(),
                        GCBlocks.RICH_OLIVINE_BASALT.builtInRegistryHolder().key(),
                        GCBlocks.FALLEN_METEOR.builtInRegistryHolder().key(),
                        GCBlocks.DESH_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ILMENITE_ORE.builtInRegistryHolder().key(),
                        GCBlocks.GALENA_ORE.builtInRegistryHolder().key(),
                        GCBlocks.SOLAR_ORE.builtInRegistryHolder().key(),

                        GCBlocks.OLIVINE_CLUSTER.builtInRegistryHolder().key(),
                        GCBlocks.TIN_LADDER.builtInRegistryHolder().key(),
                        GCBlocks.FUELING_PAD.builtInRegistryHolder().key(),
                        GCBlocks.ROCKET_LAUNCH_PAD.builtInRegistryHolder().key(),
                        GCBlocks.MAGNETIC_CRAFTING_TABLE.builtInRegistryHolder().key(),
                        GCBlocks.GLOWSTONE_LANTERN.builtInRegistryHolder().key(),
                        GCBlocks.UNLIT_LANTERN.builtInRegistryHolder().key(),
                        GCBlocks.UNLIT_SOUL_LANTERN.builtInRegistryHolder().key(),
                        GCBlocks.IRON_GRATING.builtInRegistryHolder().key(),
                        GCBlocks.WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.WIRE_WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.HEAVY_WIRE_WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.FLUID_PIPE_WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.CRYOGENIC_CHAMBER.builtInRegistryHolder().key(),
                        GCBlocks.CRYOGENIC_CHAMBER_PART.builtInRegistryHolder().key(),
                        GCBlocks.SOLAR_PANEL_PART.builtInRegistryHolder().key(),
                        GCBlocks.AIR_LOCK_FRAME.builtInRegistryHolder().key(),
                        GCBlocks.AIR_LOCK_CONTROLLER.builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_WIRE.builtInRegistryHolder().key(),
                        GCBlocks.HEAVY_ALUMINUM_WIRE.builtInRegistryHolder().key(),
                        GCBlocks.SEALABLE_ALUMINUM_WIRE.builtInRegistryHolder().key(),
                        GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE.builtInRegistryHolder().key(),

                        GCBlocks.SILICON_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.METEORIC_IRON_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.DESH_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.TIN_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.TITANIUM_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.LEAD_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.LUNAR_SAPPHIRE_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.OLIVINE_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.BUDDING_OLIVINE.builtInRegistryHolder().key(),
                        GCBlocks.RAW_METEORIC_IRON_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_DESH_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_ALUMINUM_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_TIN_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_TITANIUM_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_LEAD_BLOCK.builtInRegistryHolder().key(),

                        GCBlocks.MOON_TURF.builtInRegistryHolder().key(),
                        GCBlocks.MOON_DIRT.builtInRegistryHolder().key(),
                        GCBlocks.MOON_DIRT_PATH.builtInRegistryHolder().key(),
                        GCBlocks.MOON_SURFACE_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.MOON_DUNGEON_BRICK.builtInRegistryHolder().key(),
                        GCBlocks.MARS_SURFACE_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.MARS_SUB_SURFACE_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.SOFT_VENUS_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.HARD_VENUS_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.SCORCHED_VENUS_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.VOLCANIC_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.PUMICE.builtInRegistryHolder().key(),
                        GCBlocks.VAPOR_SPOUT.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_ROCK_1.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_ROCK_2.builtInRegistryHolder().key(),
                        GCBlocks.DENSE_ICE.builtInRegistryHolder().key(),

                        GCBlocks.TIN_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.COPPER_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.BRONZE_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.STEEL_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.TITANIUM_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.IRON_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.DARK_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.METEORIC_IRON_DECORATION.block().builtInRegistryHolder().key(),
                        GCBlocks.TIN_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.COPPER_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.BRONZE_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.STEEL_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.TITANIUM_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.IRON_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.METEORIC_IRON_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.DARK_DECORATION.detailedBlock().builtInRegistryHolder().key(),
                        GCBlocks.MOON_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.MOON_ROCK_BRICK.builtInRegistryHolder().key(),
                        GCBlocks.CRACKED_MOON_ROCK_BRICK.builtInRegistryHolder().key(),
                        GCBlocks.POLISHED_MOON_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.CHISELED_MOON_ROCK_BRICK.builtInRegistryHolder().key(),
                        GCBlocks.MOON_ROCK_PILLAR.builtInRegistryHolder().key(),
                        GCBlocks.LUNASLATE.builtInRegistryHolder().key(),
                        GCBlocks.COBBLED_MOON_ROCK.builtInRegistryHolder().key(),
                        GCBlocks.COBBLED_LUNASLATE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_BASALT.builtInRegistryHolder().key(),
                        GCBlocks.MOON_BASALT_BRICK.builtInRegistryHolder().key(),
                        GCBlocks.CRACKED_MOON_BASALT_BRICK.builtInRegistryHolder().key(),
                        GCBlocks.MARS_STONE.builtInRegistryHolder().key(),
                        GCBlocks.MARS_COBBLESTONE.builtInRegistryHolder().key()
                );

        this.builder(BlockTags.MINEABLE_WITH_AXE)
                .add(GCBlocks.MOON_CHEESE_BLOCK.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_CHEESE_LOG.builtInRegistryHolder().key())
                .add(GCBlocks.LUNAR_CARTOGRAPHY_TABLE.builtInRegistryHolder().key())
                .add(GCBlocks.PARACHEST.builtInRegistryHolder().key());

        this.builder(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(GCBlocks.MOON_TURF.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_DIRT.builtInRegistryHolder().key())
                .add(GCBlocks.MOON_DIRT_PATH.builtInRegistryHolder().key());

        this.builder(BlockTags.MINEABLE_WITH_HOE)
                .add(GCBlocks.MOON_CHEESE_LEAVES.builtInRegistryHolder().key())
                .add(GCBlocks.CAVERNOUS_VINES.builtInRegistryHolder().key())
                .add(GCBlocks.CAVERNOUS_VINES_PLANT.builtInRegistryHolder().key());

        this.builder(BlockTags.SWORD_EFFICIENT)
                .add(GCBlocks.CAVERNOUS_VINES.builtInRegistryHolder().key())
                .add(GCBlocks.CAVERNOUS_VINES_PLANT.builtInRegistryHolder().key());

        this.builder(BlockTags.NEEDS_STONE_TOOL)
                .forceAddTag(GCBlockTags.MACHINES)
                .add(
                        GCBlocks.IRON_GRATING.builtInRegistryHolder().key(),
                        GCBlocks.WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.WIRE_WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.HEAVY_WIRE_WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.FLUID_PIPE_WALKWAY.builtInRegistryHolder().key(),
                        GCBlocks.MARS_IRON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_IRON_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.LUNASLATE_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MARS_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.VENUS_COPPER_ORE.builtInRegistryHolder().key(),
                        GCBlocks.TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.DEEPSLATE_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.LUNASLATE_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MARS_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.VENUS_TIN_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.DEEPSLATE_ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.ASTEROID_ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.VENUS_ALUMINUM_ORE.builtInRegistryHolder().key(),
                        GCBlocks.MOON_CHEESE_ORE.builtInRegistryHolder().key(),
                        GCBlocks.GALENA_ORE.builtInRegistryHolder().key(),
                        GCBlocks.SOLAR_ORE.builtInRegistryHolder().key(),
                        GCBlocks.RAW_TIN_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.TIN_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_ALUMINUM_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.ALUMINUM_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_LEAD_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.LEAD_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.RAW_METEORIC_IRON_BLOCK.builtInRegistryHolder().key(),
                        GCBlocks.METEORIC_IRON_BLOCK.builtInRegistryHolder().key()
                );

        this.builder(BlockTags.NEEDS_IRON_TOOL).add(
                GCBlocks.SILICON_ORE.builtInRegistryHolder().key(),
                GCBlocks.DEEPSLATE_SILICON_ORE.builtInRegistryHolder().key(),
                GCBlocks.ASTEROID_SILICON_ORE.builtInRegistryHolder().key(),
                GCBlocks.FALLEN_METEOR.builtInRegistryHolder().key(),
                GCBlocks.LUNAR_SAPPHIRE_ORE.builtInRegistryHolder().key(),
                GCBlocks.SILICON_BLOCK.builtInRegistryHolder().key()
        );

        this.builder(BlockTags.NEEDS_DIAMOND_TOOL).add(
                GCBlocks.DESH_ORE.builtInRegistryHolder().key(),
                GCBlocks.ILMENITE_ORE.builtInRegistryHolder().key(),
                GCBlocks.RAW_DESH_BLOCK.builtInRegistryHolder().key(),
                GCBlocks.DESH_BLOCK.builtInRegistryHolder().key(),
                GCBlocks.RAW_TITANIUM_BLOCK.builtInRegistryHolder().key(),
                GCBlocks.TITANIUM_BLOCK.builtInRegistryHolder().key()
        );

        var replaceableTagAppender = this.builder(BlockTags.REPLACEABLE);
        provider.lookupOrThrow(Registries.BLOCK)
                .filterElements(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Constant.MOD_ID) && block.defaultBlockState().canBeReplaced())
                .listElementIds()
                .forEach(replaceableTagAppender::add);
    }

}