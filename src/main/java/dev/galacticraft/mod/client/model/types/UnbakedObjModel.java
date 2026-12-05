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

package dev.galacticraft.mod.client.model.types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.javagl.obj.*;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class UnbakedObjModel implements GCUnbakedModel {
    public static final ObjType TYPE = new ObjType();

    private final Identifier model;
    private final Identifier material;
    private final Optional<Identifier> atlas;

    public UnbakedObjModel(Identifier model, Identifier material, Optional<Identifier> atlas) {
        this.model = model;
        this.material = material;
        this.atlas = atlas;
    }

    @Override
    public GCModelType getType() {
        return TYPE;
    }

    @Override
    public GCModel bake(ResourceManager resourceManager, Function<SpriteId, TextureAtlasSprite> spriteGetter) {
        try {
            Obj obj = ObjReader.read(resourceManager.getResourceOrThrow(model).open());
            List<Mtl> materials = MtlReader.read(resourceManager.getResourceOrThrow(material).open());
            List<BakedMaterial> bakedMaterials = new ArrayList<>();
            for (Mtl material : materials) {
                if (material.getMapKdOptions() != null && material.getMapKdOptions().getFileName() != null)
                    bakedMaterials.add(new BakedMaterial(material, spriteGetter.apply(new SpriteId(atlas.orElse(GCRenderTypes.OBJ_ATLAS), Identifier.parse(material.getMapKdOptions().getFileName())))));
            }

            return new ObjModel(obj, bakedMaterials);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public record BakedMaterial(Mtl material, TextureAtlasSprite sprite) {
    }

    public static class ObjType implements GCModelType {
        public static final Identifier ID = Constant.id("obj");
        public static final MapCodec<UnbakedObjModel> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("model").forGetter(o -> o.model),
                Identifier.CODEC.fieldOf("mtl").forGetter(o -> o.material),
                Identifier.CODEC.optionalFieldOf("atlas").forGetter(o -> o.atlas)
        ).apply(instance, UnbakedObjModel::new));

        @Override
        public MapCodec<? extends GCUnbakedModel> codec() {
            return CODEC;
        }

        @Override
        public Identifier getId() {
            return ID;
        }
    }
}
