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

package dev.galacticraft.mod.events;

import dev.galacticraft.api.rocket.LaunchStage;
import dev.galacticraft.api.rocket.entity.Rocket;
import dev.galacticraft.machinelib.client.api.event.MachineStatusEvents;
import dev.galacticraft.mod.client.GCKeyBinds;
import dev.galacticraft.mod.client.gui.overlay.CountdownOverlay;
import dev.galacticraft.mod.client.gui.overlay.LanderOverlay;
import dev.galacticraft.mod.client.gui.overlay.OxygenOverlay;
import dev.galacticraft.mod.client.gui.overlay.RocketOverlay;
import dev.galacticraft.mod.client.render.FootprintRenderer;
import dev.galacticraft.mod.client.render.GCBlockOutlineRenderer;
import dev.galacticraft.mod.client.sounds.GCSoundManager;
import dev.galacticraft.mod.client.sounds.RocketSound;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.misc.footprint.FootprintManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import dev.galacticraft.mod.Constant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public class ClientEventHandler {
    public static void init() {
        RocketEvents.STAGE_CHANGED.register(ClientEventHandler::rocketLaunchSound);
        ClientTickEvents.END_CLIENT_TICK.register(ClientEventHandler::clientTick);
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(GCBlockOutlineRenderer::extractBlockOutline);
        LevelExtractionEvents.END_EXTRACTION.register(FootprintRenderer::extractFootprints);
        LevelRenderEvents.COLLECT_SUBMITS.register(FootprintRenderer::submitFootprints);
        ClientTickEvents.END_LEVEL_TICK.register(ClientEventHandler::tickFootprints);
        MachineStatusEvents.MACHINE_STATUS_CHANGED.register(GCSoundManager::onStatusChanged);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Constant.id("oxygen_hud"), OxygenOverlay::onHudRender);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Constant.id("rocket_hud"), RocketOverlay::onHudRender);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Constant.id("lander_hud"), LanderOverlay::onRenderHud);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Constant.id("countdown_hud"), CountdownOverlay::renderCountdown);
    }

    public static void rocketLaunchSound(Rocket rocket, LaunchStage oldStage) {
        if (rocket instanceof RocketEntity rocketEntity) {
            LaunchStage launchStage = rocketEntity.getLaunchStage();
            if (launchStage == LaunchStage.IGNITED || (launchStage == LaunchStage.LAUNCHED && oldStage == LaunchStage.IDLE)) {
                Minecraft.getInstance().getSoundManager().play(new RocketSound(rocketEntity));
            }
        }
    }

    public static void clientTick(Minecraft client) {
        OxygenOverlay.clientTick();
        LanderOverlay.clientTick();
        GCKeyBinds.handleKeybinds(client);
    }

    public static void tickFootprints(ClientLevel level) {
        FootprintManager footprintManager = level.galacticraft$getFootprintManager();
        footprintManager.getFootprints().forEach((packedPos, footprints) -> {
            footprintManager.tick(level, packedPos);
        });
    }
}