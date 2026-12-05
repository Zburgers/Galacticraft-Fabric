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
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.EasingType;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.world.timeline.Timelines;

public final class GCTimelines {
    public static final int MOON_DAY_LENGTH = 192_000;
    public static final int VENUS_DAY_LENGTH = 720_000;
    public static final int ASTEROID_DAY_LENGTH = 99_999_999;
    public static final int STATION_DAY_LENGTH = 24_000;

    public static final ResourceKey<Timeline> MOON = Constant.key(Registries.TIMELINE, "moon_day");
    public static final ResourceKey<Timeline> VENUS = Constant.key(Registries.TIMELINE, "venus_day");
    public static final ResourceKey<Timeline> ASTEROID = Constant.key(Registries.TIMELINE, "asteroid_day");
    public static final ResourceKey<Timeline> STATION = Constant.key(Registries.TIMELINE, "station_day");
    public static final ResourceKey<ClockTimeMarker> MOON_WAKE_UP = ResourceKey.create(ClockTimeMarkers.ROOT_ID, Constant.id("moon_wake_up"));
    public static final ResourceKey<ClockTimeMarker> VENUS_WAKE_UP = ResourceKey.create(ClockTimeMarkers.ROOT_ID, Constant.id("venus_wake_up"));

    private GCTimelines() {
    }

    public static void bootstrapRegistries(BootstrapContext<Timeline> context) {
        var clock = context.lookup(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        context.register(MOON, daylight(clock, MOON_DAY_LENGTH, 0.3F, 0.8F)
                .addTimeMarker(MOON_WAKE_UP, 0).build());
        context.register(VENUS, daylight(clock, VENUS_DAY_LENGTH, 0.0F, 0.5F)
                .addTimeMarker(VENUS_WAKE_UP, 0).build());
        context.register(ASTEROID, sky(clock, ASTEROID_DAY_LENGTH, 0.3F, 0.8F).build());
        context.register(STATION, daylight(clock, STATION_DAY_LENGTH, 0.3F, 0.8F).build());
    }

    private static Timeline.Builder daylight(Holder<WorldClock> clock, int period, float dayStars, float nightStars) {
        // Scale the vanilla twilight windows along with the day.
        return sky(clock, period, dayStars, nightStars)
                .addTrack(EnvironmentAttributes.SKY_LIGHT_LEVEL, track -> track
                        .addKeyframe(scale(period, 133), Timelines.DAY_SKY_LIGHT_LEVEL)
                        .addKeyframe(scale(period, 11867), Timelines.DAY_SKY_LIGHT_LEVEL)
                        .addKeyframe(scale(period, 13670), Timelines.NIGHT_SKY_LIGHT_LEVEL)
                        .addKeyframe(scale(period, 22330), Timelines.NIGHT_SKY_LIGHT_LEVEL))
                .addTrack(EnvironmentAttributes.SKY_LIGHT_FACTOR, track -> track
                        .addKeyframe(scale(period, 730), 1.0F)
                        .addKeyframe(scale(period, 11270), 1.0F)
                        .addKeyframe(scale(period, 13140), Timelines.NIGHT_SKY_LIGHT_FACTOR)
                        .addKeyframe(scale(period, 22860), Timelines.NIGHT_SKY_LIGHT_FACTOR));
    }

    private static Timeline.Builder sky(Holder<WorldClock> clock, int period, float dayStars, float nightStars) {
        var angleEasing = EasingType.symmetricCubicBezier(0.362F, 0.241F);
        int noon = period / 4;
        return Timeline.builder(clock).setPeriodTicks(period)
                .addTrack(EnvironmentAttributes.SUN_ANGLE, track -> track.setEasing(angleEasing)
                        .addKeyframe(noon, 360.0F).addKeyframe(noon, 0.0F))
                .addTrack(EnvironmentAttributes.STAR_ANGLE, track -> track.setEasing(angleEasing)
                        .addKeyframe(noon, 360.0F).addKeyframe(noon, 0.0F))
                .addTrack(EnvironmentAttributes.STAR_BRIGHTNESS, track -> track
                        .addKeyframe(scale(period, 627), dayStars)
                        .addKeyframe(scale(period, 11373), dayStars)
                        .addKeyframe(scale(period, 13228), nightStars)
                        .addKeyframe(scale(period, 22772), nightStars));
    }

    private static int scale(int period, int overworldTicks) {
        return (int) ((long) period * overworldTicks / STATION_DAY_LENGTH);
    }
}
