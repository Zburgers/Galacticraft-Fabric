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

import dev.galacticraft.machinelib.api.block.SimpleMachineBlock;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.api.block.entity.PipeColor;
import dev.galacticraft.mod.content.GCBlockRegistry.DecorationSet;
import dev.galacticraft.mod.content.block.boss.BossSpawner;
import dev.galacticraft.mod.content.block.decoration.*;
import dev.galacticraft.mod.content.block.environment.*;
import dev.galacticraft.mod.content.block.machine.*;
import dev.galacticraft.mod.content.block.special.*;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier1.AluminumWireBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier1.SealableAluminumWireBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier2.HeavyAluminumWireBlock;
import dev.galacticraft.mod.content.block.special.aluminumwire.tier2.HeavySealableAluminumWireBlock;
import dev.galacticraft.mod.content.block.special.fluidpipe.GlassFluidPipeBlock;
import dev.galacticraft.mod.content.block.special.fluidpipe.SealableFluidPipeBlock;
import dev.galacticraft.mod.content.block.special.launchpad.FuelPadBlock;
import dev.galacticraft.mod.content.block.special.launchpad.LaunchPadBlock;
import dev.galacticraft.mod.content.block.special.walkway.GlassFluidPipeWalkwayBlock;
import dev.galacticraft.mod.content.block.special.walkway.HeavyWireWalkwayBlock;
import dev.galacticraft.mod.content.block.special.walkway.WalkwayBlock;
import dev.galacticraft.mod.content.block.special.walkway.WireWalkwayBlock;
import dev.galacticraft.mod.util.MultiBlockUtil;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FlattenableBlockRegistry;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToIntFunction;

@SuppressWarnings("unused")
public class GCBlocks {
    public static final GCBlockRegistry BLOCKS = new GCBlockRegistry();

    // FLUIDS
    public static final LiquidBlock CRUDE_OIL = BLOCKS.registerFactory(Constant.Block.CRUDE_OIL,
            key -> new CrudeOilBlock(GCFluids.CRUDE_OIL, BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BLACK)
                    .noCollision().pushReaction(PushReaction.DESTROY).ignitedByLava().replaceable().liquid()
                    .strength(100.0F, 1000.0F).noLootTable()));

    public static final LiquidBlock FUEL = BLOCKS.registerFactory(Constant.Block.FUEL,
            key -> new LiquidBlock(GCFluids.FUEL, BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_YELLOW)
                    .noCollision().pushReaction(PushReaction.DESTROY).ignitedByLava().replaceable().liquid()
                    .strength(50.0F, 50.0F).noLootTable()));

    public static final LiquidBlock SULFURIC_ACID = BLOCKS.registerFactory(Constant.Block.SULFURIC_ACID,
            key -> new LiquidBlock(GCFluids.SULFURIC_ACID, BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .noCollision().pushReaction(PushReaction.DESTROY).replaceable().liquid()
                    .strength(50.0F, 50.0F).noLootTable()));

    // DECORATION BLOCKS
    public static final DecorationSet ALUMINUM_DECORATION = BLOCKS.registerDecoration(Constant.Block.ALUMINUM_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet BRONZE_DECORATION = BLOCKS.registerDecoration(Constant.Block.BRONZE_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet COPPER_DECORATION = BLOCKS.registerDecoration(Constant.Block.COPPER_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet IRON_DECORATION = BLOCKS.registerDecoration(Constant.Block.IRON_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet METEORIC_IRON_DECORATION = BLOCKS.registerDecoration(Constant.Block.METEORIC_IRON_DECORATION, BlockBehaviour.Properties.ofFullCopy(IRON_DECORATION.block()).mapColor(MapColor.RAW_IRON), 2.5F, 3.0F);
    public static final DecorationSet STEEL_DECORATION = BLOCKS.registerDecoration(Constant.Block.STEEL_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet TIN_DECORATION = BLOCKS.registerDecoration(Constant.Block.TIN_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet TITANIUM_DECORATION = BLOCKS.registerDecoration(Constant.Block.TITANIUM_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);
    public static final DecorationSet DARK_DECORATION = BLOCKS.registerDecoration(Constant.Block.DARK_DECORATION, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 3.0F).requiresCorrectToolForDrops(), 2.5F, 3.0F);

    public static final Block CANNED_FOOD = BLOCKS.registerFactory(Constant.Block.CANNED_FOOD, key -> new CannedFoodBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F, 0.5F).sound(SoundType.METAL).noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY)));
    public static final GCRegistry.ColorSet<Block> FLAGS = BLOCKS.registerColored(Constant.Block.FLAG, (color, key) -> new FlagBlock(color, BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5f, 0.5f)));

    // MOON NATURAL
    public static final Block MOON_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_SURFACE_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK_STAIRS, key -> new StairBlock(MOON_SURFACE_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_SURFACE_ROCK).setId(key)));
    public static final Block MOON_SURFACE_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_SURFACE_ROCK).setId(key)));
    public static final Block MOON_SURFACE_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_SURFACE_ROCK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_SURFACE_ROCK).setId(key)));
    public static final Block MOON_TURF = BLOCKS.registerWithItem(Constant.Block.MOON_TURF, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F, 0.5F)));
    public static final Block MOON_DIRT = BLOCKS.registerWithItem(Constant.Block.MOON_DIRT, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F, 0.5F).sound(SoundType.GRAVEL)));
    public static final Block MOON_DIRT_PATH = BLOCKS.registerWithItem(Constant.Block.MOON_DIRT_PATH, key -> new MoonDirtPathBlock(BlockBehaviour.Properties.ofFullCopy(MOON_DIRT).setId(key).strength(0.5F, 0.5F)));
    public static final Block MOON_DUNGEON_BRICK = BLOCKS.registerWithItem(Constant.Block.MOON_DUNGEON_BRICK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 2.5F).requiresCorrectToolForDrops()));

    public static final Block MOON_ROCK = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_STAIRS, key -> new StairBlock(MOON_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_ROCK).setId(key)));
    public static final Block MOON_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK).setId(key).strength(2.5F, 6.0F)));
    public static final Block MOON_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK).setId(key)));

    public static final Block MOON_ROCK_BRICK = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_ROCK_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK_STAIRS, key -> new StairBlock(MOON_ROCK_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_ROCK_BRICK).setId(key)));
    public static final Block MOON_ROCK_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK_BRICK).setId(key).strength(2.5F, 6.0F)));
    public static final Block MOON_ROCK_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_BRICK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_ROCK_BRICK).setId(key)));

    public static final Block CRACKED_MOON_ROCK_BRICK = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block CRACKED_MOON_ROCK_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK_STAIRS, key -> new StairBlock(CRACKED_MOON_ROCK_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_ROCK_BRICK).setId(key)));
    public static final Block CRACKED_MOON_ROCK_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_ROCK_BRICK).setId(key).strength(2.5F, 6.0F)));
    public static final Block CRACKED_MOON_ROCK_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_ROCK_BRICK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_ROCK_BRICK).setId(key)));

    public static final Block POLISHED_MOON_ROCK = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block POLISHED_MOON_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK_STAIRS, key -> new StairBlock(POLISHED_MOON_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(POLISHED_MOON_ROCK).setId(key)));
    public static final Block POLISHED_MOON_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_MOON_ROCK).setId(key).strength(2.5F, 6.0F)));
    public static final Block POLISHED_MOON_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.POLISHED_MOON_ROCK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(POLISHED_MOON_ROCK).setId(key)));

    public static final Block CHISELED_MOON_ROCK_BRICK = BLOCKS.registerWithItem(Constant.Block.CHISELED_MOON_ROCK_BRICK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_ROCK_PILLAR = BLOCKS.registerWithItem(Constant.Block.MOON_ROCK_PILLAR, key -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));

    public static final Block COBBLED_MOON_ROCK = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block COBBLED_MOON_ROCK_STAIRS = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK_STAIRS, key -> new StairBlock(COBBLED_MOON_ROCK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(COBBLED_MOON_ROCK).setId(key)));
    public static final Block COBBLED_MOON_ROCK_SLAB = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_MOON_ROCK).setId(key).strength(2.5F, 6.0F)));
    public static final Block COBBLED_MOON_ROCK_WALL = BLOCKS.registerWithItem(Constant.Block.COBBLED_MOON_ROCK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_MOON_ROCK).setId(key)));

    public static final Block LUNASLATE = BLOCKS.registerWithItem(Constant.Block.LUNASLATE, key -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final Block LUNASLATE_STAIRS = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_STAIRS, key -> new StairBlock(LUNASLATE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(LUNASLATE).setId(key)));
    public static final Block LUNASLATE_SLAB = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(LUNASLATE).setId(key)));
    public static final Block LUNASLATE_WALL = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(LUNASLATE).setId(key)));

    public static final Block COBBLED_LUNASLATE = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE, key -> new Block(BlockBehaviour.Properties.ofFullCopy(LUNASLATE).setId(key).strength(3.5F, 6.0F)));
    public static final Block COBBLED_LUNASLATE_STAIRS = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE_STAIRS, key -> new StairBlock(COBBLED_LUNASLATE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(COBBLED_LUNASLATE).setId(key)));
    public static final Block COBBLED_LUNASLATE_SLAB = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_LUNASLATE).setId(key)));
    public static final Block COBBLED_LUNASLATE_WALL = BLOCKS.registerWithItem(Constant.Block.COBBLED_LUNASLATE_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_LUNASLATE).setId(key)));

    public static final Block MOON_BASALT = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_BASALT_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_STAIRS, key -> new StairBlock(MOON_BASALT.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_BASALT).setId(key)));
    public static final Block MOON_BASALT_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT).setId(key).strength(2.5F, 6.0F)));
    public static final Block MOON_BASALT_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT).setId(key)));

    public static final Block MOON_BASALT_BRICK = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block MOON_BASALT_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK_STAIRS, key -> new StairBlock(MOON_BASALT_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOON_BASALT_BRICK).setId(key)));
    public static final Block MOON_BASALT_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT_BRICK).setId(key).strength(3.0F, 6.0F)));
    public static final Block MOON_BASALT_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.MOON_BASALT_BRICK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT_BRICK).setId(key)));

    public static final Block CRACKED_MOON_BASALT_BRICK = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block CRACKED_MOON_BASALT_BRICK_STAIRS = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK_STAIRS, key -> new StairBlock(CRACKED_MOON_BASALT_BRICK.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_BASALT_BRICK).setId(key)));
    public static final Block CRACKED_MOON_BASALT_BRICK_SLAB = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_BASALT_BRICK).setId(key).strength(2.5F, 6.0F)));
    public static final Block CRACKED_MOON_BASALT_BRICK_WALL = BLOCKS.registerWithItem(Constant.Block.CRACKED_MOON_BASALT_BRICK_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CRACKED_MOON_BASALT_BRICK).setId(key)));

    // MOON PLANTS
    public static final Block MOON_WEED = BLOCKS.registerWithItem(Constant.Block.MOON_WEED, key -> new MoonWeedBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(SoundType.MOSS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY).emissiveRendering(state -> true).lightLevel((state) -> 5)));
    public static final Block MOON_SHRUBS = BLOCKS.registerWithItem(Constant.Block.MOON_SHRUBS, key -> new MoonShrubsBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(SoundType.MOSS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY).emissiveRendering(state -> true).lightLevel((state) -> 3)));
    public static final Block MOON_MOSS = BLOCKS.registerWithItem(Constant.Block.MOON_MOSS, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.PLANT).sound(SoundType.MOSS).emissiveRendering(state -> true)));
    public static final Block MOON_TANGLE = BLOCKS.registerWithItem(Constant.Block.MOON_TANGLE, key -> new MoonTangleBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.PLANT).sound(SoundType.MOSS).emissiveRendering(state -> true).lightLevel((state) -> 3).pushReaction(PushReaction.DESTROY).noCollision().instabreak().replaceable().noCollision().randomTicks()));

    // MARS NATURAL
    public static final Block MARS_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MARS_SURFACE_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(2.2F).requiresCorrectToolForDrops()));
    public static final Block MARS_SUB_SURFACE_ROCK = BLOCKS.registerWithItem(Constant.Block.MARS_SUB_SURFACE_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(2.6F).requiresCorrectToolForDrops()));

    public static final Block MARS_STONE = BLOCKS.registerWithItem(Constant.Block.MARS_STONE, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block MARS_STONE_STAIRS = BLOCKS.registerWithItem(Constant.Block.MARS_STONE_STAIRS, key -> new StairBlock(MARS_STONE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARS_STONE).setId(key)));
    public static final Block MARS_STONE_SLAB = BLOCKS.registerWithItem(Constant.Block.MARS_STONE_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARS_STONE).setId(key).strength(3.5F, 6.0F)));
    public static final Block MARS_STONE_WALL = BLOCKS.registerWithItem(Constant.Block.MARS_STONE_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARS_STONE).setId(key)));

    public static final Block MARS_COBBLESTONE = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block MARS_COBBLESTONE_STAIRS = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE_STAIRS, key -> new StairBlock(MARS_COBBLESTONE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MARS_COBBLESTONE).setId(key)));
    public static final Block MARS_COBBLESTONE_SLAB = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE_SLAB, key -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MARS_COBBLESTONE).setId(key).strength(3.5F, 6.0F)));
    public static final Block MARS_COBBLESTONE_WALL = BLOCKS.registerWithItem(Constant.Block.MARS_COBBLESTONE_WALL, key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MARS_COBBLESTONE).setId(key)));

    // ASTEROID NATURAL
    public static final Block ASTEROID_ROCK = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_BLACK).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block ASTEROID_ROCK_1 = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ROCK_1, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops())); // todo naming
    public static final Block ASTEROID_ROCK_2 = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ROCK_2, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(3.0F).requiresCorrectToolForDrops()));
    public static final Block DENSE_ICE = BLOCKS.registerWithItem(Constant.Block.DENSE_ICE, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.ICE).instrument(NoteBlockInstrument.BASEDRUM).destroyTime(1.0F).requiresCorrectToolForDrops()));

    // VENUS NATURAL
    public static final Block SOFT_VENUS_ROCK = BLOCKS.registerWithItem(Constant.Block.SOFT_VENUS_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)));
    public static final Block HARD_VENUS_ROCK = BLOCKS.registerWithItem(Constant.Block.HARD_VENUS_ROCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block SCORCHED_VENUS_ROCK = BLOCKS.registerWithItem(Constant.Block.SCORCHED_VENUS_ROCK, key -> new ScorchedRockBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VOLCANIC_ROCK = BLOCKS.registerWithItem(Constant.Block.VOLCANIC_ROCK, key -> new VolcanicRockBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.2F, 0.5F).requiresCorrectToolForDrops()));
    public static final Block PUMICE = BLOCKS.registerWithItem(Constant.Block.PUMICE, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F).requiresCorrectToolForDrops()));
    public static final Block VAPOR_SPOUT = BLOCKS.registerWithItem(Constant.Block.VAPOR_SPOUT, key -> new VaporSpoutBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 2.0F).requiresCorrectToolForDrops()));

    // ORES
    public static final Block SILICON_ORE = BLOCKS.registerWithItem(Constant.Block.SILICON_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.STONE, 3.0F, 3.0F).setId(key)));
    public static final Block DEEPSLATE_SILICON_ORE = BLOCKS.registerWithItem(Constant.Block.DEEPSLATE_SILICON_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.DEEPSLATE, 4.5F, 3.0F).setId(key)));
    public static final Block TIN_ORE = BLOCKS.registerWithItem(Constant.Block.TIN_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.STONE, 3.0F, 3.0F).setId(key)));
    public static final Block DEEPSLATE_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.DEEPSLATE_TIN_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.DEEPSLATE, 4.5F, 3.0F).setId(key)));
    public static final Block ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.ALUMINUM_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.STONE, 3.0F, 3.0F).setId(key)));
    public static final Block DEEPSLATE_ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.DEEPSLATE_ALUMINUM_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(Blocks.DEEPSLATE, 3.5F, 3.0F).setId(key)));

    public static final Block MOON_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.MOON_COPPER_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block LUNASLATE_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_COPPER_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(LUNASLATE, 5.0F, 5.0F).setId(key)));
    public static final Block MOON_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.MOON_TIN_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block LUNASLATE_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.LUNASLATE_TIN_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(LUNASLATE, 5.0F, 5.0F).setId(key)));
    public static final Block MOON_CHEESE_ORE = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block LUNAR_SAPPHIRE_ORE = BLOCKS.registerWithItem(Constant.Block.LUNAR_SAPPHIRE_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MOON_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block FALLEN_METEOR = BLOCKS.registerWithItem(Constant.Block.FALLEN_METEOR, key -> new FallenMeteorBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(2.0F, 6.0F).randomTicks().noOcclusion().sound(SoundType.BASALT).requiresCorrectToolForDrops()));

    public static final Block MARS_IRON_ORE = BLOCKS.registerWithItem(Constant.Block.MARS_IRON_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 3.5F, 3.0F).setId(key)));
    public static final Block MARS_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.MARS_COPPER_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 5.0F, 5.0F).setId(key)));
    public static final Block MARS_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.MARS_TIN_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 5.0F, 5.0F).setId(key)));
    public static final Block DESH_ORE = BLOCKS.registerWithItem(Constant.Block.DESH_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(MARS_STONE, 3.0F, 5.0F).setId(key)));

    public static final Block ASTEROID_IRON_ORE = BLOCKS.registerWithItem(Constant.Block.ASTEROID_IRON_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.5F, 3.0F).setId(key)));
    public static final Block ASTEROID_ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.ASTEROID_ALUMINUM_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.5F, 3.0F).setId(key)));
    public static final Block ILMENITE_ORE = BLOCKS.registerWithItem(Constant.Block.ILMENITE_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block ASTEROID_SILICON_ORE = BLOCKS.registerWithItem(Constant.Block.ASTEROID_SILICON_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(ASTEROID_ROCK, 3.5F, 3.0F).setId(key)));

    public static final Block VENUS_COPPER_ORE = BLOCKS.registerWithItem(Constant.Block.VENUS_COPPER_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 5.0F, 5.0F).setId(key)));
    public static final Block VENUS_TIN_ORE = BLOCKS.registerWithItem(Constant.Block.VENUS_TIN_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 5.0F, 5.0F).setId(key)));
    public static final Block VENUS_ALUMINUM_ORE = BLOCKS.registerWithItem(Constant.Block.VENUS_ALUMINUM_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 3.5F, 3.0F).setId(key)));
    public static final Block GALENA_ORE = BLOCKS.registerWithItem(Constant.Block.GALENA_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(HARD_VENUS_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block SOLAR_ORE = BLOCKS.registerWithItem(Constant.Block.SOLAR_ORE, key -> new DropExperienceBlock(ConstantInt.of(0), oreSettings(SOFT_VENUS_ROCK, 3.0F, 5.0F).setId(key)));
    public static final Block BUDDING_OLIVINE = BLOCKS.registerWithItem(Constant.Block.BUDDING_OLIVINE, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.5F, 1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));
    public static final Block OLIVINE_CLUSTER = BLOCKS.registerWithItem(Constant.Block.OLIVINE_CLUSTER, key -> new OlivineClusterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER).setId(key).mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final Block OLIVINE_BASALT = BLOCKS.registerWithItem(Constant.Block.OLIVINE_BASALT, key -> new Block(BlockBehaviour.Properties.ofFullCopy(MOON_BASALT).setId(key).strength(3.5F, 6.0F)));
    public static final Block RICH_OLIVINE_BASALT = BLOCKS.registerWithItem(Constant.Block.RICH_OLIVINE_BASALT, key -> new Block(BlockBehaviour.Properties.ofFullCopy(OLIVINE_BASALT).setId(key)));

    // COMPACT MINERAL BLOCKS
    public static final Block SILICON_BLOCK = BLOCKS.registerWithItem(Constant.Block.SILICON_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_BLUE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block METEORIC_IRON_BLOCK = BLOCKS.registerWithItem(Constant.Block.METEORIC_IRON_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.RAW_IRON).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block DESH_BLOCK = BLOCKS.registerWithItem(Constant.Block.DESH_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block ALUMINUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.ALUMINUM_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_WHITE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block TIN_BLOCK = BLOCKS.registerWithItem(Constant.Block.TIN_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.GLOW_LICHEN).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block TITANIUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.TITANIUM_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.CLAY).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block LEAD_BLOCK = BLOCKS.registerWithItem(Constant.Block.LEAD_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_BLUE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block LUNAR_SAPPHIRE_BLOCK = BLOCKS.registerWithItem(Constant.Block.LUNAR_SAPPHIRE_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BLUE).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block OLIVINE_BLOCK = BLOCKS.registerWithItem(Constant.Block.OLIVINE_BLOCK, key -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.5F, 1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));
    public static final Block RAW_METEORIC_IRON_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_METEORIC_IRON_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BROWN).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_DESH_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_DESH_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_ALUMINUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_ALUMINUM_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_ORANGE).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_TIN_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_TIN_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.GLOW_LICHEN).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_TITANIUM_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_TITANIUM_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.CLAY).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final Block RAW_LEAD_BLOCK = BLOCKS.registerWithItem(Constant.Block.RAW_LEAD_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.TERRACOTTA_BLUE).strength(5.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // CHEESE BLOCKS
    public static final Block MOON_CHEESE_BLOCK = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_BLOCK, key -> new Block(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_YELLOW).strength(0.5F).sound(SoundType.WOOL)));
    public static final Block MOON_CHEESE_LOG = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_LOG, key -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_YELLOW).strength(0.5F).sound(SoundType.WOOL)));
    public static final Block MOON_CHEESE_LEAVES = BLOCKS.registerWithItem(Constant.Block.MOON_CHEESE_LEAVES, key -> new TintedParticleLeavesBlock(0.0F, BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_YELLOW).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion().isSuffocating(GCBlocks::never).isViewBlocking(GCBlocks::never).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(GCBlocks::never)));

    public static final Block MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.MOON_CHEESE_WHEEL, key -> new MoonCheeseWheel(BlockBehaviour.Properties.of().setId(key).forceSolidOn().strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
    public static final Block CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.CANDLE, BlockBehaviour.Properties.ofFullCopy(MOON_CHEESE_WHEEL).setId(key).lightLevel(litBlockEmission(3))));
    public static final Block WHITE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.WHITE_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.WHITE), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block ORANGE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.ORANGE_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.ORANGE), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block MAGENTA_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.MAGENTA_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.MAGENTA), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.LIGHT_BLUE), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block YELLOW_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.YELLOW_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.YELLOW), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block LIME_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.LIME_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.LIME), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block PINK_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.PINK_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.PINK), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block GRAY_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.GRAY_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.GRAY), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.LIGHT_GRAY), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block CYAN_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.CYAN_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.CYAN), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block PURPLE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.PURPLE_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.PURPLE), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block BLUE_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.BLUE_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.BLUE), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block BROWN_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.BROWN_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.BROWN), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block GREEN_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.GREEN_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.GREEN), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block RED_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.RED_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.RED), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));
    public static final Block BLACK_CANDLE_MOON_CHEESE_WHEEL = BLOCKS.registerFactory(Constant.Block.BLACK_CANDLE_MOON_CHEESE_WHEEL, key -> new CandleMoonCheeseWheel(Blocks.DYED_CANDLE.pick(DyeColor.BLACK), BlockBehaviour.Properties.ofFullCopy(CANDLE_MOON_CHEESE_WHEEL).setId(key)));

    // MOON VILLAGER SPECIAL
    public static final Block LUNAR_CARTOGRAPHY_TABLE = BLOCKS.registerWithItem(Constant.Block.LUNAR_CARTOGRAPHY_TABLE, key -> new LunarCartographyTableBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.WOOD).ignitedByLava().instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD)));

    public static final Block METEORIC_IRON_DOOR = BLOCKS.registerWithItem(Constant.Block.METEORIC_IRON_DOOR, key -> new DoorBlock(BlockSetType.IRON, BlockBehaviour.Properties.of().setId(key).strength(5.0F, 6.0F).noOcclusion().sound(SoundType.METAL).requiresCorrectToolForDrops()));

    // SPECIAL
    public static final Block ROCKET_LAUNCH_PAD = BLOCKS.registerWithItem(Constant.Block.ROCKET_LAUNCH_PAD, key -> new LaunchPadBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 10.0F).requiresCorrectToolForDrops()));
    public static final Block FUELING_PAD = BLOCKS.registerWithItem(Constant.Block.FUELING_PAD, key -> new FuelPadBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 10.0F).requiresCorrectToolForDrops()));
    public static final Block MAGNETIC_CRAFTING_TABLE = BLOCKS.registerWithItem(Constant.Block.MAGNETIC_CRAFTING_TABLE, key -> new MagneticCraftingTableBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).instrument(NoteBlockInstrument.BASEDRUM).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block ROCKET_WORKBENCH = BLOCKS.registerWithItem(Constant.Block.ROCKET_WORKBENCH, key -> new RocketWorkbench(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).strength(3.5F).requiresCorrectToolForDrops()));
    public static final Block PARACHEST = BLOCKS.registerWithItem(Constant.Block.PARACHEST, key -> new ParachestBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).setId(key)));
    public static final Block ALUMINUM_WIRE = BLOCKS.registerWithItem(Constant.Block.ALUMINUM_WIRE, key -> new AluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(DyeColor.WHITE)).setId(key).forceSolidOn()));
    public static final Block HEAVY_ALUMINUM_WIRE = BLOCKS.registerWithItem(Constant.Block.HEAVY_ALUMINUM_WIRE, key -> new HeavyAluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(DyeColor.WHITE)).setId(key).forceSolidOn()));
    public static final Block SEALABLE_ALUMINUM_WIRE = BLOCKS.registerWithItem(Constant.Block.SEALABLE_ALUMINUM_WIRE, key -> new SealableAluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(TIN_DECORATION.block()).setId(key)));
    public static final Block HEAVY_SEALABLE_ALUMINUM_WIRE = BLOCKS.registerWithItem(Constant.Block.HEAVY_SEALABLE_ALUMINUM_WIRE, key -> new HeavySealableAluminumWireBlock(BlockBehaviour.Properties.ofFullCopy(TIN_DECORATION.block()).setId(key)));

    // GLASS FLUID PIPES
    public static final Block GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.of().setId(key).instrument(NoteBlockInstrument.HAT).sound(SoundType.GLASS).requiresCorrectToolForDrops().forceSolidOn(), PipeColor.CLEAR));
    public static final Block WHITE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.WHITE_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.WHITE));
    public static final Block ORANGE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.ORANGE_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.ORANGE));
    public static final Block MAGENTA_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.MAGENTA_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.MAGENTA));
    public static final Block LIGHT_BLUE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_BLUE_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.LIGHT_BLUE));
    public static final Block YELLOW_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.YELLOW_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.YELLOW));
    public static final Block LIME_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIME_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.LIME));
    public static final Block PINK_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PINK_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.PINK));
    public static final Block GRAY_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GRAY_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.GRAY));
    public static final Block LIGHT_GRAY_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_GRAY_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.LIGHT_GRAY));
    public static final Block CYAN_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.CYAN_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.CYAN));
    public static final Block PURPLE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PURPLE_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.PURPLE));
    public static final Block BLUE_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLUE_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.BLUE));
    public static final Block BROWN_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BROWN_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.BROWN));
    public static final Block GREEN_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GREEN_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.GREEN));
    public static final Block RED_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.RED_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.RED));
    public static final Block BLACK_GLASS_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLACK_GLASS_FLUID_PIPE, key -> new GlassFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(GLASS_FLUID_PIPE).setId(key), PipeColor.BLACK));

    public static final Map<PipeColor, Block> GLASS_FLUID_PIPES = Util.make(new EnumMap<>(PipeColor.class), map -> {
        map.put(PipeColor.CLEAR, GLASS_FLUID_PIPE);
        map.put(PipeColor.WHITE, WHITE_GLASS_FLUID_PIPE);
        map.put(PipeColor.ORANGE, ORANGE_GLASS_FLUID_PIPE);
        map.put(PipeColor.MAGENTA, MAGENTA_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIGHT_BLUE, LIGHT_BLUE_GLASS_FLUID_PIPE);
        map.put(PipeColor.YELLOW, YELLOW_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIME, LIME_GLASS_FLUID_PIPE);
        map.put(PipeColor.PINK, PINK_GLASS_FLUID_PIPE);
        map.put(PipeColor.GRAY, GRAY_GLASS_FLUID_PIPE);
        map.put(PipeColor.LIGHT_GRAY, LIGHT_GRAY_GLASS_FLUID_PIPE);
        map.put(PipeColor.CYAN, CYAN_GLASS_FLUID_PIPE);
        map.put(PipeColor.PURPLE, PURPLE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BLUE, BLUE_GLASS_FLUID_PIPE);
        map.put(PipeColor.BROWN, BROWN_GLASS_FLUID_PIPE);
        map.put(PipeColor.GREEN, GREEN_GLASS_FLUID_PIPE);
        map.put(PipeColor.RED, RED_GLASS_FLUID_PIPE);
        map.put(PipeColor.BLACK, BLACK_GLASS_FLUID_PIPE);
    });

    // SEALABLE FLUID PIPES
    public static final Block SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(TIN_DECORATION.block()).setId(key), PipeColor.CLEAR));
    public static final Block WHITE_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.WHITE_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.WHITE));
    public static final Block ORANGE_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.ORANGE_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.ORANGE));
    public static final Block MAGENTA_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.MAGENTA_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.MAGENTA));
    public static final Block LIGHT_BLUE_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_BLUE_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.LIGHT_BLUE));
    public static final Block YELLOW_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.YELLOW_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.YELLOW));
    public static final Block LIME_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIME_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.LIME));
    public static final Block PINK_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PINK_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.PINK));
    public static final Block GRAY_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GRAY_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.GRAY));
    public static final Block LIGHT_GRAY_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.LIGHT_GRAY_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.LIGHT_GRAY));
    public static final Block CYAN_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.CYAN_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.CYAN));
    public static final Block PURPLE_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.PURPLE_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.PURPLE));
    public static final Block BLUE_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLUE_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.BLUE));
    public static final Block BROWN_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BROWN_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.BROWN));
    public static final Block GREEN_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.GREEN_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.GREEN));
    public static final Block RED_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.RED_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.RED));
    public static final Block BLACK_SEALABLE_FLUID_PIPE = BLOCKS.registerWithItem(Constant.Block.BLACK_SEALABLE_FLUID_PIPE, key -> new SealableFluidPipeBlock(BlockBehaviour.Properties.ofFullCopy(SEALABLE_FLUID_PIPE).setId(key), PipeColor.BLACK));

    public static final Map<PipeColor, Block> SEALABLE_FLUID_PIPES = Util.make(new EnumMap<>(PipeColor.class), map -> {
        map.put(PipeColor.CLEAR, SEALABLE_FLUID_PIPE);
        map.put(PipeColor.WHITE, WHITE_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.ORANGE, ORANGE_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.MAGENTA, MAGENTA_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.LIGHT_BLUE, LIGHT_BLUE_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.YELLOW, YELLOW_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.LIME, LIME_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.PINK, PINK_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.GRAY, GRAY_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.LIGHT_GRAY, LIGHT_GRAY_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.CYAN, CYAN_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.PURPLE, PURPLE_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.BLUE, BLUE_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.BROWN, BROWN_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.GREEN, GREEN_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.RED, RED_SEALABLE_FLUID_PIPE);
        map.put(PipeColor.BLACK, BLACK_SEALABLE_FLUID_PIPE);
    });

    // MISC DECOR
    public static final Block WALKWAY = BLOCKS.registerWithItem(Constant.Block.WALKWAY, key -> new WalkwayBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).strength(5.0f, 5.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block FLUID_PIPE_WALKWAY = BLOCKS.registerWithItem(Constant.Block.FLUID_PIPE_WALKWAY, key -> new GlassFluidPipeWalkwayBlock(BlockBehaviour.Properties.ofFullCopy(WALKWAY).setId(key), PipeColor.CLEAR));
    public static final Block WIRE_WALKWAY = BLOCKS.registerWithItem(Constant.Block.WIRE_WALKWAY, key -> new WireWalkwayBlock(BlockBehaviour.Properties.ofFullCopy(WALKWAY).setId(key)));
    public static final Block HEAVY_WIRE_WALKWAY = BLOCKS.registerWithItem(Constant.Block.HEAVY_WIRE_WALKWAY, key -> new HeavyWireWalkwayBlock(BlockBehaviour.Properties.ofFullCopy(WALKWAY).setId(key)));
    public static final Block TIN_LADDER = BLOCKS.registerWithItem(Constant.Block.TIN_LADDER, key -> new TinLadderBlock(BlockBehaviour.Properties.of().setId(key).forceSolidOff().noOcclusion().pushReaction(PushReaction.DESTROY).strength(1.0f, 1.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block IRON_GRATING = BLOCKS.registerWithItem(Constant.Block.IRON_GRATING, key -> new IronGratingBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.STONE).strength(2.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));

    // VACUUM GLASS
    public static final Block VACUUM_GLASS = BLOCKS.registerWithItem(Constant.Block.VACUUM_GLASS, key -> new VacuumGlassBlock(BlockBehaviour.Properties.of().setId(key).noOcclusion().sound(SoundType.GLASS)));
    public static final Block CLEAR_VACUUM_GLASS = BLOCKS.registerWithItem(Constant.Block.CLEAR_VACUUM_GLASS, key -> new VacuumGlassBlock(BlockBehaviour.Properties.of().setId(key).noOcclusion().sound(SoundType.GLASS)));
    public static final Block STRONG_VACUUM_GLASS = BLOCKS.registerWithItem(Constant.Block.STRONG_VACUUM_GLASS, key -> new VacuumGlassBlock(BlockBehaviour.Properties.of().setId(key).noOcclusion().sound(SoundType.GLASS)));

    // MOON GLASSES
    public static final Block OLIVINE_GLASS = BLOCKS.registerWithItem(Constant.Block.OLIVINE_GLASS, key -> new StainedGlassBlock(DyeColor.LIME, BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).setId(key).noOcclusion().sound(SoundType.AMETHYST)));

    public static final Block OLIVINE_GLASS_PANE = BLOCKS.registerWithItem(Constant.Block.OLIVINE_GLASS_PANE, key -> new StainedGlassPaneBlock(DyeColor.LIME, BlockBehaviour.Properties.ofFullCopy(OLIVINE_GLASS).setId(key)));

    public static final Block MOON_GLASS = BLOCKS.registerWithItem(Constant.Block.MOON_GLASS, key -> new StainedGlassBlock(DyeColor.WHITE, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).setId(key)));

    public static final Block MOON_GLASS_PANE = BLOCKS.registerWithItem(Constant.Block.MOON_GLASS_PANE, key -> new StainedGlassPaneBlock(DyeColor.WHITE, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).setId(key)));

    // MISC WORLD GEN
    public static final Block CAVERNOUS_VINES = BLOCKS.registerWithItem(Constant.Block.CAVERNOUS_VINES, key -> new CavernousVinesBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GREEN).randomTicks().noCollision().lightLevel(CavernousVines.emission(8)).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY)));
    public static final Block CAVERNOUS_VINES_PLANT = BLOCKS.registerFactory(Constant.Block.CAVERNOUS_VINES_PLANT, key -> new CavernousVinesPlantBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GREEN).noCollision().lightLevel(CavernousVines.emission(8)).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY).overrideLootTable(CAVERNOUS_VINES.getLootTable())));
    public static final Block BOSS_SPAWNER = BLOCKS.registerWithItem(Constant.Block.BOSS_SPAWNER, key -> new BossSpawner(BlockBehaviour.Properties.ofFullCopy(Blocks.SPAWNER).setId(key).noLootTable().noCollision()));

    // MUTLIBLOCK PARTS
    public static final BaseEntityBlock SOLAR_PANEL_PART = BLOCKS.registerFactory(Constant.Block.SOLAR_PANEL_PART, key -> new SolarPanelPartBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BLUE).strength(-1.0F, 5.0F).noLootTable().sound(SoundType.METAL)));
    public static final BaseEntityBlock CRYOGENIC_CHAMBER_PART = BLOCKS.registerFactory(Constant.Block.CRYOGENIC_CHAMBER_PART, key -> new CryogenicChamberPart(BlockBehaviour.Properties.of().setId(key).noOcclusion().isSuffocating(GCBlocks::never).isViewBlocking(GCBlocks::never).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).noLootTable().sound(SoundType.METAL).requiresCorrectToolForDrops()));

    // MISC MACHINES
    public static final Block CRYOGENIC_CHAMBER = BLOCKS.registerWithItem(Constant.Block.CRYOGENIC_CHAMBER, key -> new CryogenicChamberBlock(BlockBehaviour.Properties.of().setId(key).noOcclusion().isSuffocating(GCBlocks::never).isViewBlocking(GCBlocks::never).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block PLAYER_TRANSPORT_TUBE = BLOCKS.registerWithItem(Constant.Block.PLAYER_TRANSPORT_TUBE, key -> new TransportTube(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).strength(3.0F, 5.0F).sound(SoundType.METAL).noCollision().forceSolidOn()));

    // MACHINES
    public static final Block CIRCUIT_FABRICATOR = BLOCKS.registerWithItem(Constant.Block.CIRCUIT_FABRICATOR, key -> new ElectricGrillBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.CIRCUIT_FABRICATOR)));
    public static final Block COMPRESSOR = BLOCKS.registerWithItem(Constant.Block.COMPRESSOR, key -> new CompressorBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(CompressorBlock.LIT) ? 13 : 0)));
    public static final Block ELECTRIC_COMPRESSOR = BLOCKS.registerWithItem(Constant.Block.ELECTRIC_COMPRESSOR, key -> new ElectricGrillBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ELECTRIC_COMPRESSOR)));
    public static final Block COAL_GENERATOR = BLOCKS.registerWithItem(Constant.Block.COAL_GENERATOR, key -> new CoalGeneratorBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(CoalGeneratorBlock.LIT) ? 13 : 0)));
    public static final Block BASIC_SOLAR_PANEL = BLOCKS.registerWithItem(Constant.Block.BASIC_SOLAR_PANEL, key -> SimpleMultiBlockMachineBlock.create(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.BASIC_SOLAR_PANEL), MultiBlockUtil.generateSolarPanelParts(), SOLAR_PANEL_PART));
    public static final Block ADVANCED_SOLAR_PANEL = BLOCKS.registerWithItem(Constant.Block.ADVANCED_SOLAR_PANEL, key -> SimpleMultiBlockMachineBlock.create(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ADVANCED_SOLAR_PANEL), MultiBlockUtil.generateSolarPanelParts(), SOLAR_PANEL_PART));
    public static final Block ENERGY_STORAGE_MODULE = BLOCKS.registerWithItem(Constant.Block.ENERGY_STORAGE_MODULE, key -> new ResourceStorageBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ENERGY_STORAGE_MODULE)));
    public static final Block ELECTRIC_FURNACE = BLOCKS.registerWithItem(Constant.Block.ELECTRIC_FURNACE, key -> new CookingMachineBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ELECTRIC_FURNACE)));
    public static final Block ELECTRIC_ARC_FURNACE = BLOCKS.registerWithItem(Constant.Block.ELECTRIC_ARC_FURNACE, key -> new CookingMachineBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.ELECTRIC_ARC_FURNACE)));
    public static final Block REFINERY = BLOCKS.registerWithItem(Constant.Block.REFINERY, key -> new RefineryBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block FUEL_LOADER = BLOCKS.registerWithItem(Constant.Block.FUEL_LOADER, key -> new FuelLoaderBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block OXYGEN_COLLECTOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_COLLECTOR, key -> new OxygenCollectorBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block OXYGEN_SEALER = BLOCKS.registerWithItem(Constant.Block.OXYGEN_SEALER, key -> new SimpleMachineBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_SEALER)));
    public static final Block OXYGEN_BUBBLE_DISTRIBUTOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_BUBBLE_DISTRIBUTOR, key -> new SimpleMachineBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_BUBBLE_DISTRIBUTOR)));
    public static final Block OXYGEN_DECOMPRESSOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_DECOMPRESSOR, key -> new SimpleMachineBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_DECOMPRESSOR)));
    public static final Block OXYGEN_COMPRESSOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_COMPRESSOR, key -> new SimpleMachineBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_COMPRESSOR)));
    public static final Block OXYGEN_DETECTOR = BLOCKS.registerWithItem(Constant.Block.OXYGEN_DETECTOR, key -> new OxygenDetectorBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final Block OXYGEN_STORAGE_MODULE = BLOCKS.registerWithItem(Constant.Block.OXYGEN_STORAGE_MODULE, key -> new ResourceStorageBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_GRAY).strength(3.0F, 5.0F).sound(SoundType.METAL).requiresCorrectToolForDrops(), Constant.id(Constant.Block.OXYGEN_STORAGE_MODULE)));
    public static final Block FOOD_CANNER = BLOCKS.registerWithItem(Constant.Block.FOOD_CANNER, key -> new FoodCannerBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).strength(3.0F, 5.0F).sound(SoundType.METAL).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops()));

    public static final AirlockBlock AIR_LOCK_FRAME = BLOCKS.registerWithItem(Constant.Block.AIR_LOCK_FRAME, key -> new AirlockBlock(false, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).setId(key).mapColor(MapColor.COLOR_GRAY)));
    public static final AirlockBlock AIR_LOCK_CONTROLLER = BLOCKS.registerWithItem(Constant.Block.AIR_LOCK_CONTROLLER, key -> new AirlockBlock(true, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).setId(key).mapColor(MapColor.COLOR_GRAY)));
    public static final Block AIR_LOCK_SEAL = BLOCKS.registerFactory(Constant.Block.AIR_LOCK_SEAL, key -> new AirlockSealBlock(BlockBehaviour.Properties.ofFullCopy(AIR_LOCK_FRAME).setId(key).strength(-1.0f, 3600000.0f).noLootTable().isValidSpawn(GCBlocks::never)));

    // TORCHES
    public static final Block GLOWSTONE_TORCH = BLOCKS.registerFactory(Constant.Block.GLOWSTONE_TORCH, key -> new GlowstoneTorchBlock(BlockBehaviour.Properties.of().setId(key).noCollision().instabreak().lightLevel(blockStatex -> 14).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final Block UNLIT_TORCH = BLOCKS.registerFactory(Constant.Block.UNLIT_TORCH, key -> new UnlitTorchBlock(Blocks.TORCH, BlockBehaviour.Properties.of().setId(key).noCollision().instabreak().lightLevel(blockStatex -> 0).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final Block UNLIT_SOUL_TORCH = BLOCKS.registerFactory(Constant.Block.UNLIT_SOUL_TORCH, key -> new UnlitTorchBlock(Blocks.SOUL_TORCH, BlockBehaviour.Properties.of().setId(key).noCollision().instabreak().lightLevel(blockStatex -> 0).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final Block GLOWSTONE_WALL_TORCH = BLOCKS.registerFactory(Constant.Block.GLOWSTONE_WALL_TORCH, key -> new GlowstoneWallTorchBlock(BlockBehaviour.Properties.ofFullCopy(GLOWSTONE_TORCH).setId(key).overrideLootTable(GLOWSTONE_TORCH.getLootTable())));
    public static final Block UNLIT_WALL_TORCH = BLOCKS.registerFactory(Constant.Block.UNLIT_WALL_TORCH, key -> new UnlitWallTorchBlock(Blocks.WALL_TORCH, BlockBehaviour.Properties.ofFullCopy(UNLIT_TORCH).setId(key).overrideLootTable(UNLIT_TORCH.getLootTable())));
    public static final Block UNLIT_SOUL_WALL_TORCH = BLOCKS.registerFactory(Constant.Block.UNLIT_SOUL_WALL_TORCH, key -> new UnlitWallTorchBlock(Blocks.SOUL_WALL_TORCH, BlockBehaviour.Properties.ofFullCopy(UNLIT_SOUL_TORCH).setId(key).overrideLootTable(UNLIT_SOUL_TORCH.getLootTable())));

    // LANTERNS - Don't use registerWithItem in order for the torches to be before the lanterns
    public static final Block GLOWSTONE_LANTERN = BLOCKS.registerFactory(Constant.Block.GLOWSTONE_LANTERN, key -> new GlowstoneLanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).setId(key)));
    public static final Block UNLIT_LANTERN = BLOCKS.registerFactory(Constant.Block.UNLIT_LANTERN, key -> new UnlitLanternBlock(Blocks.LANTERN, BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).setId(key).lightLevel(state -> 0)));
    public static final Block UNLIT_SOUL_LANTERN = BLOCKS.registerFactory(Constant.Block.UNLIT_SOUL_LANTERN, key -> new UnlitLanternBlock(Blocks.SOUL_LANTERN, BlockBehaviour.Properties.ofFullCopy(Blocks.SOUL_LANTERN).setId(key).lightLevel(state -> 0)));

    public static void register() {
        FlammableBlockRegistry.getDefaultInstance().add(FUEL, 80, 130);
        FlammableBlockRegistry.getDefaultInstance().add(CRUDE_OIL, 60, 100);
        FlammableBlockRegistry.getDefaultInstance().add(CAVERNOUS_VINES, 15, 60);
        FlammableBlockRegistry.getDefaultInstance().add(CAVERNOUS_VINES_PLANT, 15, 60);
        FlattenableBlockRegistry.register(MOON_TURF, MOON_DIRT_PATH.defaultBlockState());
        FlattenableBlockRegistry.register(MOON_DIRT, MOON_DIRT_PATH.defaultBlockState());
    }

    private static BlockBehaviour.Properties oreSettings(Block ground, float hardness, float resistance) {
        return BlockBehaviour.Properties.ofFullCopy(ground).strength(hardness, resistance).requiresCorrectToolForDrops();
    }

    private static boolean never(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return false;
    }

    private static boolean never(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, EntityType<?> entityType) {
        return false;
    }

    private static ToIntFunction<BlockState> litBlockEmission(int i) {
        return blockState -> blockState.getValue(BlockStateProperties.LIT) ? i : 0;
    }
}