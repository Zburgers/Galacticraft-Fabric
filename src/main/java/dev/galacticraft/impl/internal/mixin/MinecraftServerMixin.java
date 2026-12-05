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

package dev.galacticraft.impl.internal.mixin;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import dev.galacticraft.api.accessor.SatelliteAccessor;
import dev.galacticraft.api.registry.AddonRegistries;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.dynamicdimensions.api.event.DynamicDimensionLoadCallback;
import dev.galacticraft.dynamicdimensions.impl.DynamicDimensionRegistryImpl.DimensionRejectedException;
import dev.galacticraft.dynamicdimensions.impl.registry.RegistryUtil;
import dev.galacticraft.impl.universe.celestialbody.type.SatelliteType;
import dev.galacticraft.impl.universe.position.config.SatelliteConfig;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.config.GCConfigUtil;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.*;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.jetbrains.annotations.Unmodifiable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements SatelliteAccessor {
    @Unique
    private final Map<Identifier, CelestialBody<SatelliteConfig, SatelliteType>> satellites = new HashMap<>();

    @Unique
    private final ListTag skippedSatellites = new ListTag();

    @Unique
    private boolean satelliteDataLoaded;

    @Shadow
    @Final
    protected LevelStorageSource.LevelStorageAccess storageSource;

    @Shadow
    public abstract RegistryAccess.Frozen registryAccess();

    @Override
    public @Unmodifiable Map<Identifier, CelestialBody<SatelliteConfig, SatelliteType>> galacticraft$getSatellites() {
        return ImmutableMap.copyOf(this.satellites);
    }

    @Override
    public void galacticraft$addSatellite(CelestialBody<SatelliteConfig, SatelliteType> satellite, boolean newlyCreated) {
        Identifier id = satellite.config().getId();
        Registry<CelestialBody<?, ?>> registry = this.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY);
        if (registry.containsKey(id)) throw new IllegalStateException("Celestial body already exists: " + id);
        RegistryUtil.registerUnfreeze(registry, id, satellite);
        this.satellites.put(id, satellite);
        Constant.LOGGER.info("Added satellite with id {}", id);
    }

    @Override
    public void galacticraft$removeSatellite(Identifier id) {
        this.satellites.remove(id);
        RegistryUtil.unregister(this.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY), id);
        Constant.LOGGER.info("Removed satellite with id {}", id);
    }

    @Override
    public void galacticraft$updateSatellite(CelestialBody<SatelliteConfig, SatelliteType> satellite) {
        Identifier id = satellite.config().getId();
        this.satellites.replace(id, satellite);
        RegistryUtil.unregister(this.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY), id);
        RegistryUtil.registerUnfreeze(this.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY), id, satellite);
        Constant.LOGGER.info("Updated satellite with id {}", id);
    }

    @Inject(method = "saveAllChunks", at = @At("RETURN"))
    private void galacticraft_saveSatellites(boolean silent, boolean flush, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (!this.satelliteDataLoaded) return;
        Path path = this.storageSource.getLevelPath(LevelResource.ROOT);
        ListTag nbt = new ListTag();
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, this.registryAccess());
        for (Map.Entry<Identifier, CelestialBody<SatelliteConfig, SatelliteType>> entry : this.satellites.entrySet()) {
            CompoundTag compound = (CompoundTag) SatelliteConfig.CODEC.encode(entry.getValue().config(), ops, new CompoundTag()).getOrThrow();
            compound.putString("id", entry.getKey().toString());
            nbt.add(compound);
        }
        CompoundTag compound = new CompoundTag();
        nbt.addAll(this.skippedSatellites);
        compound.put("satellites", nbt);
        try {
            Path target = path.resolve("satellites.dat");
            Path pending = Files.createTempFile(path, "satellites-", ".dat.tmp");
            try {
                NbtIo.writeCompressed(compound, pending);
                try {
                    Files.move(pending, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException exception) {
                    Files.move(pending, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(pending);
            }
        } catch (IOException exception) {
            Constant.LOGGER.error("Failed to write satellite data!", exception);
        }
    }

    @Override
    public void galacticraft$loadSatellites(
            DynamicDimensionLoadCallback.DynamicDimensionLoader dynamicDimensionLoader
    ) {
        Path worldFile = this.storageSource.getLevelPath(LevelResource.ROOT);

        if (!Files.exists(worldFile.resolve("satellites.dat"))) {
            Constant.LOGGER.info("File not found: satellites.dat");
            this.satelliteDataLoaded = true;
            return;
        }

        MinecraftServer server = (MinecraftServer) (Object) this;

        try {
            ListTag nbt = NbtIo.readCompressed(worldFile.resolve("satellites.dat"), NbtAccounter.unlimitedHeap())
                    .getListOrEmpty("satellites");

            RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, this.registryAccess());

            Registry<CelestialBody<?, ?>> celestialBodies = this.registryAccess().lookupOrThrow(AddonRegistries.CELESTIAL_BODY);

            Constant.LOGGER.info("Loading {} satellites", nbt.size());

            for (Tag tag : nbt) {
                if (!(tag instanceof CompoundTag compound)) {
                    Constant.LOGGER.warn("Skipping invalid non-compound satellite data entry.");
                    this.skippedSatellites.add(tag.copy());
                    continue;
                }

                String savedId = compound.getStringOr("id", "");
                Identifier id = savedId.isEmpty() ? null : Identifier.tryParse(savedId);
                if (id == null || id.getPath().isEmpty()) {
                    Constant.LOGGER.warn("Skipping satellite with invalid id '{}'.", savedId);
                    this.skippedSatellites.add(compound.copy());
                    continue;
                }
                if (celestialBodies.containsKey(id)) {
                    Constant.LOGGER.warn("Skipping satellite '{}': a celestial body already has this id.", id);
                    this.skippedSatellites.add(compound.copy());
                    continue;
                }

                /*
                 * Exact station dimension blacklist.
                 */
                if (GCConfigUtil.isDimensionDisabled(server, id)) {
                    Constant.LOGGER.info("Skipping disabled satellite dimension {}.", id);
                    this.skippedSatellites.add(compound.copy());
                    continue;
                }

                DataResult<Pair<SatelliteConfig, Tag>> decode = SatelliteConfig.CODEC.decode(ops, compound);

                if (decode.error().isPresent()) {
                    Constant.LOGGER.warn("Skipping satellite '{}' - {}", id, decode.error().get().message());
                    this.skippedSatellites.add(compound.copy());
                    continue;
                }

                SatelliteConfig config = decode.getOrThrow().getFirst();
                if (!id.equals(config.getWorld().identifier())) {
                    Constant.LOGGER.warn("Skipping satellite '{}': its world id is '{}'.", id, config.getWorld().identifier());
                    this.skippedSatellites.add(compound.copy());
                    continue;
                }

                CelestialBody<SatelliteConfig, SatelliteType> satellite = new CelestialBody<>(SatelliteType.INSTANCE, config);

                /*
                 * A station orbiting a disabled planet should not become an orphan
                 * dimension whose return destination does not exist.
                 */
                if (GCConfigUtil.isParentBodyUnavailable(
                        server,
                        celestialBodies,
                        satellite
                )) {
                    Constant.LOGGER.info(
                            "Skipping satellite {} because its parent celestial " +
                                    "body is unavailable.",
                            id
                    );
                    this.skippedSatellites.add(compound.copy());
                    continue;
                }

                this.galacticraft$addSatellite(satellite, false);

                LevelStem levelStem = satellite.config().getOptions();

                boolean loaded = false;
                try {
                    loaded = dynamicDimensionLoader.loadDynamicDimension(id, levelStem.generator(), levelStem.type().value()) != null;
                    if (!loaded) Constant.LOGGER.warn("Skipping satellite '{}': DynamicDimensions rejected it.", id);
                } catch (DimensionRejectedException exception) {
                    Constant.LOGGER.warn("Skipping satellite '{}': {}", id, exception.getMessage());
                } finally {
                    if (!loaded) {
                        this.galacticraft$removeSatellite(id);
                        this.skippedSatellites.add(compound.copy());
                    }
                }
            }
            this.satelliteDataLoaded = true;
        } catch (Throwable exception) {
            throw new RuntimeException(
                    "Failed to read satellite data!",
                    exception
            );
        }
    }
}
