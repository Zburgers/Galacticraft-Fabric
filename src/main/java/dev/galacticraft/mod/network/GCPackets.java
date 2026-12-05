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

package dev.galacticraft.mod.network;

import dev.galacticraft.mod.network.c2s.*;
import dev.galacticraft.mod.network.s2c.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class GCPackets {
    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(BubbleSizePayload.TYPE, BubbleSizePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BubbleUpdatePayload.TYPE, BubbleUpdatePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(FootprintPacket.TYPE, FootprintPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(FootprintRemovedPacket.TYPE, FootprintRemovedPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenCelestialScreenPayload.TYPE, OpenCelestialScreenPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ResetPerspectivePacket.TYPE, ResetPerspectivePacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CapeAssignmentsPacket.TYPE, CapeAssignmentsPacket.STREAM_CODEC);

        PayloadTypeRegistry.serverboundPlay().register(BubbleMaxPayload.TYPE, BubbleMaxPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BubbleVisibilityPayload.TYPE, BubbleVisibilityPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ControlEntityPayload.TYPE, ControlEntityPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EjectCanPayload.TYPE, EjectCanPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenGcInventoryPayload.TYPE, OpenGcInventoryPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenPetInventoryPayload.TYPE, OpenPetInventoryPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenRocketPayload.TYPE, OpenRocketPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OxygenDetectorControlPayload.TYPE, OxygenDetectorControlPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PlanetTeleportPayload.TYPE, PlanetTeleportPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SatelliteCreationPayload.TYPE, SatelliteCreationPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SatelliteUpdatePayload.TYPE, SatelliteUpdatePayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CapeSelectionPayload.TYPE, CapeSelectionPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CreativeGcTransferItemPayload.TYPE, CreativeGcTransferItemPayload.STREAM_CODEC);
    }
}
