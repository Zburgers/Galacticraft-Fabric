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

package dev.galacticraft.mod.village;

import com.google.common.collect.ImmutableSet;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.tag.GCStructureTags;
import dev.galacticraft.mod.world.poi.GCPointOfInterestTypes;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.functions.DiscardItem;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.FilteredFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class GCVillagerProfessions {
    private static final String CARTOGRAPHER = "lunar_cartographer";
    private static final ResourceKey<VillagerProfession> PROFESSION = Constant.key(Registries.VILLAGER_PROFESSION, CARTOGRAPHER);
    private static final List<List<ResourceKey<VillagerTrade>>> TRADES = List.of(
            List.of(tradeKey(1, "paper"), tradeKey(1, "map")),
            List.of(tradeKey(2, "glass_pane"), tradeKey(2, "moon_ruins_map")),
            List.of(tradeKey(3, "compass")),
            bannerTrades(),
            List.of(tradeKey(5, "globe_banner_pattern"))
    );

    public static VillagerProfession LUNAR_CARTOGRAPHER;

    public static void register() {
        var tradeSets = new Int2ObjectOpenHashMap<ResourceKey<TradeSet>>();
        for (int level = 1; level <= TRADES.size(); level++) {
            tradeSets.put(level, tradeSetKey(level));
        }
        LUNAR_CARTOGRAPHER = Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, PROFESSION, new VillagerProfession(
                Component.translatable("entity.galacticraft.villager.lunar_cartographer"),
                poi -> poi.is(GCPointOfInterestTypes.LUNAR_CARTOGRAPHER),
                poi -> poi.is(GCPointOfInterestTypes.LUNAR_CARTOGRAPHER),
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_CARTOGRAPHER, tradeSets));
    }

    public static void bootstrapTrades(BootstrapContext<VillagerTrade> context) {
        context.register(tradeKey(1, "paper"), buy(Items.PAPER, 24, 16, 2));
        context.register(tradeKey(1, "map"), sell(Items.MAP, 7, 1));
        context.register(tradeKey(2, "glass_pane"), buy(Items.GLASS_PANE, 11, 16, 10));
        context.register(tradeKey(2, "moon_ruins_map"), new VillagerTrade(
                new TradeCost(Items.EMERALD, 13), Optional.of(new TradeCost(Items.COMPASS, 1)), new ItemStackTemplate(Items.MAP),
                12, 5, 0.2F, Optional.empty(), List.of(
                        ExplorationMapFunction.makeExplorationMap().setDestination(GCStructureTags.MOON_RUINS)
                                .setMapDecoration(MapDecorationTypes.RED_X).setSearchRadius(100).build(),
                        SetNameFunction.setName(Component.translatable("filled_map.moon_ruins"), SetNameFunction.Target.ITEM_NAME).build(),
                        FilteredFunction.filtered(ItemPredicate.Builder.item().of(context.lookup(Registries.ITEM), Items.FILLED_MAP)
                                        .withComponents(DataComponentMatchers.Builder.components().any(DataComponents.MAP_ID).build())
                                        .build())
                                .onFail(Optional.of(DiscardItem.discardItem().build()))
                                .build())));
        context.register(tradeKey(3, "compass"), buy(Items.COMPASS, 1, 12, 20));
        context.register(tradeKey(4, "item_frame"), sell(Items.ITEM_FRAME, 7, 15));
        for (DyeColor color : DyeColor.values()) {
            context.register(tradeKey(4, color.getSerializedName() + "_banner"), sell(Items.BANNER.pick(color), 3, 15));
        }
        context.register(tradeKey(5, "globe_banner_pattern"), sell(Items.GLOBE_BANNER_PATTERN, 8, 30));
    }

    public static void bootstrapTradeSets(BootstrapContext<TradeSet> context) {
        var trades = context.lookup(Registries.VILLAGER_TRADE);
        for (int level = 1; level <= TRADES.size(); level++) {
            context.register(tradeSetKey(level), new TradeSet(
                    HolderSet.direct(TRADES.get(level - 1).stream().map(trades::getOrThrow).toList()),
                    ConstantValue.exactly(2), false, Optional.empty()));
        }
    }

    private static VillagerTrade buy(Item item, int count, int maxUses, int experience) {
        return new VillagerTrade(new TradeCost(item, count), new ItemStackTemplate(Items.EMERALD),
                maxUses, experience, 0.05F, Optional.empty(), List.of());
    }

    private static VillagerTrade sell(Item item, int emeralds, int experience) {
        return new VillagerTrade(new TradeCost(Items.EMERALD, emeralds), new ItemStackTemplate(item),
                12, experience, 0.05F, Optional.empty(), List.of());
    }

    private static List<ResourceKey<VillagerTrade>> bannerTrades() {
        List<ResourceKey<VillagerTrade>> result = new ArrayList<>();
        result.add(tradeKey(4, "item_frame"));
        for (DyeColor color : DyeColor.values()) {
            result.add(tradeKey(4, color.getSerializedName() + "_banner"));
        }
        return List.copyOf(result);
    }

    private static ResourceKey<TradeSet> tradeSetKey(int level) {
        return Constant.key(Registries.TRADE_SET, CARTOGRAPHER + "/" + level);
    }

    private static ResourceKey<VillagerTrade> tradeKey(int level, String name) {
        return Constant.key(Registries.VILLAGER_TRADE, CARTOGRAPHER + "/" + level + "/" + name);
    }
}
