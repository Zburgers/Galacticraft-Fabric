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

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class GCBlockRegistry extends GCRegistry<Block> {
    private final GCRegistry<Item> ITEMS = new GCRegistry<>(BuiltInRegistries.ITEM);
    private final List<DecorationSet> decorations = new ArrayList<>();

    public GCBlockRegistry() {
        super(BuiltInRegistries.BLOCK);
    }

    public <T extends Block> T registerWithItem(String id, Function<ResourceKey<Block>, T> factory) {
        T block = registerFactory(id, factory);
        registerBlockItem(id, block);
        return block;
    }

    private BlockItem registerBlockItem(String id, Block block) {
        BlockItem item = ITEMS.registerFactory(id, key -> new BlockItem(block,
                new Item.Properties().setId(key).useBlockDescriptionPrefix().requiredFeatures(block.requiredFeatures())));
        item.registerBlocks(Item.BY_BLOCK, item);
        return item;
    }

    public DecorationSet registerDecoration(String id, BlockBehaviour.Properties properties, float slabHardness, float slabResistance) {
        Block decoration = registerFactory(id, key -> new Block(properties.setId(key)));
        StairBlock stairs = registerFactory(id + "_stairs", key -> new StairBlock(decoration.defaultBlockState(),
                BlockBehaviour.Properties.ofFullCopy(decoration).setId(key)));
        SlabBlock slab = registerFactory(id + "_slab", key -> new SlabBlock(
                BlockBehaviour.Properties.ofFullCopy(decoration).setId(key).strength(slabHardness, slabResistance)));
        WallBlock wall = registerFactory(id + "_wall", key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(decoration).setId(key)));

        String detailedId = "detailed_" + id;
        Block detailed = registerFactory(detailedId, key -> new Block(BlockBehaviour.Properties.ofFullCopy(decoration).setId(key)));
        StairBlock detailedStairs = registerFactory(detailedId + "_stairs", key -> new StairBlock(detailed.defaultBlockState(),
                BlockBehaviour.Properties.ofFullCopy(detailed).setId(key)));
        SlabBlock detailedSlab = registerFactory(detailedId + "_slab", key -> new SlabBlock(
                BlockBehaviour.Properties.ofFullCopy(detailed).setId(key).strength(slabHardness, slabResistance)));
        WallBlock detailedWall = registerFactory(detailedId + "_wall", key -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(detailed).setId(key)));

        DecorationSet set = new DecorationSet(decoration, stairs, slab, wall, detailed, detailedStairs, detailedSlab, detailedWall,
                registerBlockItem(id, decoration), registerBlockItem(id + "_stairs", stairs),
                registerBlockItem(id + "_slab", slab), registerBlockItem(id + "_wall", wall),
                registerBlockItem(detailedId, detailed), registerBlockItem(detailedId + "_stairs", detailedStairs),
                registerBlockItem(detailedId + "_slab", detailedSlab), registerBlockItem(detailedId + "_wall", detailedWall));
        this.decorations.add(set);
        return set;
    }

    public List<DecorationSet> getDecorations() {
        return this.decorations;
    }

    public record DecorationSet(
            Block block, StairBlock stairs, SlabBlock slab, WallBlock wall,
            Block detailedBlock, StairBlock detailedStairs, SlabBlock detailedSlab, WallBlock detailedWall,
            BlockItem item, BlockItem stairsItem, BlockItem slabItem, BlockItem wallItem,
            BlockItem detailedItem, BlockItem detailedStairsItem, BlockItem detailedSlabItem, BlockItem detailedWallItem
    ) implements ItemLike {
        @Override
        public Item asItem() {
            return item;
        }
    }
}
