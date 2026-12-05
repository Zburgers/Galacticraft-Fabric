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

package dev.galacticraft.mod.client.model;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.event.RocketAtlasCallback;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;

import java.io.Reader;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

public class GCModelLoader implements PreparableReloadListener {
    public static final GCModelLoader INSTANCE = new GCModelLoader();
    public static final GCModel MISSING_MODEL = new GCMissingModel();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final FileToIdConverter MODEL_LISTER = FileToIdConverter.json("models/misc");
    public static final Identifier MODEL_LOADER_ID = Constant.id("model_loader");
    public static final Identifier WHITE_SPRITE = Constant.id("obj/white");
    static final Map<Identifier, GCUnbakedModel.GCModelType> REGISTERED_TYPES = new ConcurrentHashMap<>();
    public static final Identifier TYPE_KEY = Constant.id("type");
    public static final Codec<GCUnbakedModel.GCModelType> MODEL_TYPE_CODEC = Identifier.CODEC.flatXmap(id ->
                    Optional.ofNullable(REGISTERED_TYPES.get(id))
                            .map(DataResult::success).orElseGet(() -> DataResult.error(() -> "(Galacticraft) No model type with id: " + id)),
            type -> DataResult.success(type.getId())
    );
    public static final Codec<GCUnbakedModel> MODEL_CODEC = MODEL_TYPE_CODEC.dispatch(TYPE_KEY.toString(), GCUnbakedModel::getType, GCUnbakedModel.GCModelType::codec);

    public static final Identifier CANNED_FOOD_ROUND = Constant.id("block/canned_food_round");
    public static final Identifier CANNED_FOOD_SQUARE = Constant.id("block/canned_food_square");

    private volatile Map<Identifier, GCModel> models = ImmutableMap.of();
    private Map<Identifier, TextureAtlas> atlases = Map.of();

    public static void registerModelType(GCUnbakedModel.GCModelType type) {
        REGISTERED_TYPES.put(type.getId(), type);
    }

    @Override
    public CompletableFuture<Void> reload(SharedState state, Executor prepareExecutor, PreparationBarrier barrier, Executor applyExecutor) {
        ResourceManager resources = state.resourceManager();
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Map<Identifier, Identifier> atlasIds = new HashMap<>();
        atlasIds.put(GCRenderTypes.OBJ_ATLAS, Constant.id("obj"));
        atlasIds.put(Constant.id("textures/atlas/rockets.png"), Constant.id("rockets"));
        RocketAtlasCallback.EVENT.invoker().collectAtlases(atlasIds, textureManager);

        Map<Identifier, TextureAtlas> nextAtlases = new HashMap<>();
        Map<Identifier, CompletableFuture<SpriteLoader.Preparations>> stitching = new HashMap<>();
        int mipmaps = Minecraft.getInstance().options.mipmapLevels().get();
        atlasIds.forEach((texture, definition) -> {
            TextureAtlas atlas = this.atlases.get(texture);
            if (atlas == null) atlas = new TextureAtlas(texture);
            nextAtlases.put(texture, atlas);
            stitching.put(texture, SpriteLoader.create(atlas).loadAndStitch(resources, definition, mipmaps, prepareExecutor, Set.of()));
        });

        var loadedModels = loadModels(resources, prepareExecutor);
        var finishedAtlases = CompletableFuture.allOf(stitching.values().stream()
                .map(future -> future.thenCompose(SpriteLoader.Preparations::readyForUpload))
                .toArray(CompletableFuture[]::new));
        return loadedModels.thenCombineAsync(finishedAtlases, (unbaked, ignored) -> {
            Map<Identifier, GCModel> baked = new HashMap<>();
            unbaked.forEach((modelId, model) -> baked.put(modelId, model.bake(resources, material -> {
                var atlas = stitching.get(material.atlasLocation());
                if (atlas == null) {
                    Constant.LOGGER.warn("Unknown atlas {} in model {}", material.atlasLocation(), modelId);
                    return stitching.get(GCRenderTypes.OBJ_ATLAS).join().missing();
                }
                var sprites = atlas.join();
                var sprite = sprites.getSprite(material.texture());
                if (sprite != null) return sprite;
                Constant.LOGGER.warn("Missing sprite {} in model {}", material, modelId);
                return sprites.missing();
            })));
            return Map.copyOf(baked);
        }, prepareExecutor).thenCompose(barrier::wait).thenAcceptAsync(baked -> {
            stitching.forEach((texture, future) -> {
                TextureAtlas atlas = nextAtlases.get(texture);
                atlas.upload(future.join());
                textureManager.register(texture, atlas);
            });
            this.models.values().forEach(model -> {
                try {
                    model.close();
                } catch (Exception exception) {
                    Constant.LOGGER.warn("Failed to close an old Galacticraft model", exception);
                }
            });
            this.atlases = Map.copyOf(nextAtlases);
            this.models = baked;
        }, applyExecutor);
    }

    private static CompletableFuture<Map<Identifier, GCUnbakedModel>> loadModels(ResourceManager resourceManager, Executor executor) {
        return CompletableFuture.supplyAsync(() -> MODEL_LISTER.listMatchingResources(resourceManager), executor)
                .thenCompose(
                        map -> {
                            List<CompletableFuture<Pair<Identifier, GCUnbakedModel>>> models = new ArrayList<>(map.size());

                            for (Map.Entry<Identifier, Resource> entry : map.entrySet()) {
                                models.add(CompletableFuture.supplyAsync(() -> {
                                    Identifier modelId = entry.getKey();
                                    try {
                                        Reader reader = entry.getValue().openAsReader();

                                        Pair<Identifier, GCUnbakedModel> modelPair;
                                        try {
                                            DataResult<GCUnbakedModel> model = MODEL_CODEC.parse(JsonOps.INSTANCE, GsonHelper.convertToJsonObject(GsonHelper.fromJson(GSON, reader, JsonElement.class), "top element"));
                                            if (model.error().isPresent())
                                                return null;
                                            modelPair = Pair.of(entry.getKey(), model.getOrThrow(error -> new RuntimeException(String.format("Failed to load model: %s, %s", modelId, error))));
                                        } catch (Throwable error) {
                                            try {
                                                reader.close();
                                            } catch (Throwable nestedError) {
                                                error.addSuppressed(nestedError);
                                            }

                                            throw error;
                                        }

                                        if (reader != null) {
                                            reader.close();
                                        }

                                        return modelPair;
                                    } catch (Exception var6) {
                                        Constant.LOGGER.error("Failed to load model {}", entry.getKey(), var6);
                                        return null;
                                    }
                                }, executor));
                            }

                            return Util.sequence(models)
                                    .thenApply(listx -> listx.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond)));
                        }
                );
    }

    public Map<Identifier, GCModel> getModels() {
        return this.models;
    }

    public GCModel getModel(Identifier id) {
        return this.models.getOrDefault(id, MISSING_MODEL);
    }

    public TextureAtlasSprite getDefaultSprite() {
        return this.atlases.get(GCRenderTypes.OBJ_ATLAS).getSprite(WHITE_SPRITE);
    }
}
