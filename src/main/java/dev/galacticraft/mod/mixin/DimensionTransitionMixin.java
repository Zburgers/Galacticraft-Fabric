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

package dev.galacticraft.mod.mixin;

import dev.galacticraft.mod.config.GCConfigUtil;
import dev.galacticraft.mod.content.block.special.CryogenicChamberBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TeleportTransition.class)
public abstract class DimensionTransitionMixin {
    @Inject(
            method = "missingRespawnBlock",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void findRespawnAndUseCryoChamber(
            ServerPlayer player,
            TeleportTransition.PostTeleportTransition postTransition,
            CallbackInfoReturnable<TeleportTransition> cir
    ) {
        ServerPlayer.RespawnConfig config = player.getRespawnConfig();
        if (config == null) return;

        var respawn = config.respawnData();
        var server = player.level().getServer();
        if (GCConfigUtil.isDimensionDisabled(server, respawn.dimension())) return;

        ServerLevel level = server.getLevel(respawn.dimension());
        if (level != null && gc$canRespawn(level, respawn.pos())) {
            cir.setReturnValue(new TeleportTransition(level, Vec3.atBottomCenterOf(respawn.pos()), Vec3.ZERO,
                    respawn.yaw(), respawn.pitch(), postTransition));
        }
    }

    @Unique
    private static boolean gc$canRespawn(
            Level level,
            BlockPos blockPos
    ) {
        BlockState baseState = level.getBlockState(blockPos);

        if (baseState.getBlock() instanceof CryogenicChamberBlock) {
            Direction direction = baseState.getValue(CryogenicChamberBlock.FACING);

            return gc$freeAt(level, blockPos.relative(direction)) && gc$freeAt(level, blockPos.above().relative(direction));
        }

        return false;
    }

    @Unique
    private static boolean gc$freeAt(
            Level level,
            BlockPos blockPos
    ) {
        return !level.getBlockState(blockPos).isSuffocating(level, blockPos);
    }
}