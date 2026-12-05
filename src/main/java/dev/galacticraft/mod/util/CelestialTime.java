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

package dev.galacticraft.mod.util;

import dev.galacticraft.mod.tag.GCDimensionTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;

public final class CelestialTime {
    private CelestialTime() {
    }

    public static float sunAngle(Level level, float partialTick) {
        return timeOfDay(level, partialTick) * Mth.TWO_PI;
    }

    public static float timeOfDay(Level level, float partialTick) {
        if (level.dimensionType().timelines().size() != 0 || !level.galacticraft$hasDimensionTypeTag(GCDimensionTypeTags.SPACE)) {
            return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.SUN_ANGLE) / 360.0F;
        }
        var body = level.galacticraft$getCelestialBody();
        if (body == null) {
            return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.SUN_ANGLE) / 360.0F;
        }

        // Add-ons can still provide a celestial body without installing an environment timeline.

        long dayLength = body.value().dayLength();
        float phase = (Math.floorMod(level.getOverworldClockTime(), dayLength) + partialTick) / dayLength - 0.25F;
        phase -= Mth.floor(phase);
        float easedPhase = 0.5F - 0.5F * Mth.cos(phase * Mth.PI);
        return phase + (easedPhase - phase) / 3.0F;
    }
}
