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

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.galacticraft.mod.accessor.GCLevelAccessor;
import dev.galacticraft.mod.misc.footprint.FootprintManager;
import dev.galacticraft.mod.misc.footprint.ServerFootprintManager;
import dev.galacticraft.mod.tag.GCDimensionTypeTags;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import dev.galacticraft.mod.world.dimension.GCTimelines;
import dev.galacticraft.mod.world.gen.spawner.EvolvedPillagerSpawner;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.Executor;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level implements GCLevelAccessor {
    @Shadow
    @Final
    @Mutable
    private List<CustomSpawner> customSpawners;

    @Shadow
    public abstract ServerLevel getLevel();

    @Shadow
    public abstract MinecraftServer getServer();

    private final @Unique FootprintManager footprintManager = new ServerFootprintManager();

    protected ServerLevelMixin(WritableLevelData levelData, ResourceKey<Level> dimension, RegistryAccess registryAccess, Holder<DimensionType> dimensionTypeRegistration, boolean isClientSide, boolean isDebug, long biomeZoomSeed, int maxChainedNeighborUpdates) {
        super(levelData, dimension, registryAccess, dimensionTypeRegistration, isClientSide, isDebug, biomeZoomSeed, maxChainedNeighborUpdates);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void setSpawnersGC(CallbackInfo ci) {
        if (this.dimension().equals(GCDimensions.MOON)) {
            this.customSpawners = ImmutableList.<CustomSpawner>builder().add(new EvolvedPillagerSpawner()).build();
        }
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/clock/ServerClockManager;moveToTimeMarker(Lnet/minecraft/core/Holder;Lnet/minecraft/resources/ResourceKey;)Z"), index = 1)
    private ResourceKey<ClockTimeMarker> galacticraft$wakeAtLocalDawn(ResourceKey<ClockTimeMarker> wakeUp) {
        for (var timeline : this.dimensionType().timelines()) {
            if (timeline.is(GCTimelines.MOON)) return GCTimelines.MOON_WAKE_UP;
            if (timeline.is(GCTimelines.VENUS)) return GCTimelines.VENUS_WAKE_UP;
        }
        return wakeUp;
    }

    @Inject(method = "tickChunk", at = @At("HEAD"))
    private void tickFootprints(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        var profiler = Profiler.get();
        profiler.push("footprints");
        footprintManager.tick((ServerLevel) (Object) this, chunk.getPos().pack());
        profiler.pop();
    }

    @Override
    public FootprintManager galacticraft$getFootprintManager() {
        return footprintManager;
    }

    @WrapMethod(method = "advanceWeatherCycle")
    private void galacticraft$disableWeatherCycle(Operation<Void> original) {
        if (this.galacticraft$hasDimensionTypeTag(GCDimensionTypeTags.NO_WEATHER)) {
            if (this.rainLevel > 0.0F || this.thunderLevel > 0.0F) {
                this.oRainLevel = 0.0F;
                this.rainLevel = 0.0F;
                this.oThunderLevel = 0.0F;
                this.thunderLevel = 0.0F;
                PlayerList playerList = this.getServer().getPlayerList();
                playerList.broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0F), this.dimension());
                playerList.broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel), this.dimension());
                playerList.broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel), this.dimension());
            }
        } else {
            original.call();
        }
    }
}