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

package dev.galacticraft.mod.client.render.dimension;

import dev.galacticraft.impl.universe.celestialbody.type.SatelliteType;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.util.CelestialTime;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public record GCSkyRenderState(Kind kind, float timeOfDay, float brightness, float earthRotation, double altitude, int moonPhase, int skyColor) {
    public static final RenderStateDataKey<GCSkyRenderState> KEY = RenderStateDataKey.create();

    public static @Nullable GCSkyRenderState extract(ClientLevel level, Camera camera, float partialTick) {
        Kind kind;
        var body = level.galacticraft$getCelestialBody();
        if (level.dimension().equals(GCDimensions.MOON)) {
            kind = Kind.MOON;
        } else if (level.dimension().equals(GCDimensions.VENUS)) {
            kind = Kind.VENUS;
        } else if (level.dimension().equals(GCDimensions.ASTEROID)) {
            kind = Kind.ASTEROID;
        } else if (body != null && body.value().type() == SatelliteType.INSTANCE) {
            kind = Kind.SATELLITE;
        } else if (level.dimension().equals(Level.OVERWORLD) && camera.entity() != null && camera.entity().getVehicle() instanceof RocketEntity rocket
                && rocket.getY() > Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT) {
            kind = Kind.OVERWORLD_FLIGHT;
        } else {
            return null;
        }
        Vec3 position = camera.position();
        float time = CelestialTime.timeOfDay(level, partialTick);
        float brightness = StarManager.brightness(time);
        int skyColor = 0xFF000000;
        if (kind == Kind.OVERWORLD_FLIGHT) {
            float fade = Mth.clamp(((float) position.y - Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT)
                    / (Constant.SPACE_HEIGHT - Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT), 0.0F, 1.0F);
            brightness = Math.max(camera.attributeProbe().getValue(EnvironmentAttributes.STAR_BRIGHTNESS, partialTick), fade);
            skyColor = ARGB.scaleRGB(camera.attributeProbe().getValue(EnvironmentAttributes.SKY_COLOR, partialTick), atmosphereFade(position.y));
        } else if (kind == Kind.VENUS) {
            brightness = venusNight(time);
            skyColor = ARGB.srgbLerp(brightness, 0xFFFFCF51, 0xFF765915);
        }
        float earthRotation = (float) (level.getRespawnData().pos().getZ() - position.z) * 0.01F + time * 0.36F + 200.0F;
        int moonPhase = camera.attributeProbe().getValue(EnvironmentAttributes.MOON_PHASE, partialTick).index();
        return new GCSkyRenderState(kind, time, brightness, earthRotation, position.y, moonPhase, skyColor);
    }

    public static float atmosphereFade(double y) {
        return Math.max(1.0F - 0.75F * Mth.sqrt((float) Math.max(0.0, (y - Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT) / 200.0)), 0.0F);
    }

    static float venusNight(float time) {
        float darkness = Mth.clamp(1.0F - (Mth.cos(time * Mth.TWO_PI) * 2.0F + 0.25F), 0.0F, 1.0F);
        return darkness * darkness * 0.5F;
    }

    public enum Kind {
        MOON, VENUS, ASTEROID, SATELLITE, OVERWORLD_FLIGHT
    }
}
