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

package dev.galacticraft.mod.mixin.client;

import dev.galacticraft.mod.content.entity.vehicle.AdvancedVehicle;
import dev.galacticraft.mod.misc.cape.CapeMode;
import dev.galacticraft.mod.misc.cape.CapesClientState;
import dev.galacticraft.mod.tag.GCItemTags;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class CapeLayerMixin {
    @Inject(method = "extractCapeState", at = @At("TAIL"))
    private void galacticraft$adjustCape(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (!(avatar instanceof AbstractClientPlayer player)) return;
        var selection = CapesClientState.forPlayer(player);
        if (selection != null && selection.mode != CapeMode.OFF && player.getSkin().cape() != null) {
            state.showCape = true;
        }

        var tanks = player.galacticraft$getOxygenTanks();
        boolean left = tanks.getItem(0).is(GCItemTags.OXYGEN_TANKS);
        boolean right = tanks.getItem(1).is(GCItemTags.OXYGEN_TANKS);
        if (left && right) state.capeLean2 = 0;
        else if (left) state.capeLean2 = Math.min(0, state.capeLean2);
        else if (right) state.capeLean2 = Math.max(0, state.capeLean2);

        if (player.getVehicle() instanceof AdvancedVehicle) {
            state.capeLean = 0;
            state.capeFlap = 0;
        } else if (left || right) {
            state.capeLean = Mth.clamp(0.5F * (state.capeLean - 4.0F), 0, 18);
        }
    }
}
