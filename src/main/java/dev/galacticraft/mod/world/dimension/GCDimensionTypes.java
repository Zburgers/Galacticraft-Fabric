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

package dev.galacticraft.mod.world.dimension;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.tag.GCBlockTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.Block;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.dimension.DimensionType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class GCDimensionTypes {
    public static final ResourceKey<DimensionType> MOON = key("moon");
    public static final ResourceKey<DimensionType> VENUS = key("venus");
    public static final ResourceKey<DimensionType> ASTEROID = key("asteroid");

    public static void bootstrapRegistries(BootstrapContext<DimensionType> context) {
        var blocks = context.lookup(Registries.BLOCK);
        var timelines = context.lookup(Registries.TIMELINE);
        var clock = context.lookup(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        context.register(MOON, spaceType(blocks.getOrThrow(GCBlockTags.INFINIBURN_MOON), true, -32, 384, 0.1F,
                BedRule.CAN_SLEEP_WHEN_DARK, timelines.getOrThrow(GCTimelines.MOON), clock));
        context.register(VENUS, spaceType(blocks.getOrThrow(GCBlockTags.INFINIBURN_VENUS), true, -32, 384, 0.1F,
                BedRule.CAN_SLEEP_WHEN_DARK, timelines.getOrThrow(GCTimelines.VENUS), clock));
        context.register(ASTEROID, spaceType(blocks.getOrThrow(GCBlockTags.INFINIBURN_ASTEROID), false, -64, 384, 0.05F,
                BedRule.EXPLODES, timelines.getOrThrow(GCTimelines.ASTEROID), clock));
    }

    public static DimensionType spaceType(HolderSet<Block> infiniburn, boolean skylight, int minY, int height,
                                          float ambientLight, BedRule bedRule, Holder<Timeline> timeline, Holder<WorldClock> clock) {
        var attributes = EnvironmentAttributeMap.builder()
                .set(EnvironmentAttributes.BED_RULE, bedRule)
                .set(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, false)
                .set(EnvironmentAttributes.WATER_EVAPORATES, false)
                .set(EnvironmentAttributes.CAN_START_RAID, false)
                .build();
        return new DimensionType(false, skylight, false, false, 1.0, minY, height, height, infiniburn, ambientLight,
                new DimensionType.MonsterSettings(UniformInt.of(0, 7), 0), DimensionType.Skybox.NONE,
                CardinalLighting.Type.DEFAULT, attributes, HolderSet.direct(timeline), Optional.of(clock));
    }

    @Contract(value = "_ -> new", pure = true)
    private static @NotNull ResourceKey<DimensionType> key(@NotNull String id) {
        return Constant.key(Registries.DIMENSION_TYPE, id);
    }
}
