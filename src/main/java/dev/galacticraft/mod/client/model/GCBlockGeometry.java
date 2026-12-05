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

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

import java.util.Optional;

public record GCBlockGeometry(Shape shape, Optional<Identifier> texture, float radius) implements CustomUnbakedBlockStateModel {
    public static final Identifier ID = Constant.id("geometry");
    public static final MapCodec<GCBlockGeometry> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(Shape::values).fieldOf("shape").forGetter(GCBlockGeometry::shape),
            Identifier.CODEC.optionalFieldOf("texture").forGetter(GCBlockGeometry::texture),
            Codec.floatRange(0.0F, 0.5F).optionalFieldOf("radius", 0.125F).forGetter(GCBlockGeometry::radius)
    ).apply(instance, GCBlockGeometry::new));

    public static GCBlockGeometry pipe(Identifier texture, float radius) {
        return new GCBlockGeometry(Shape.PIPE, Optional.of(texture), radius);
    }

    public static GCBlockGeometry walkwayCenter(Identifier texture, float radius) {
        return new GCBlockGeometry(Shape.WALKWAY_CENTER, Optional.of(texture), radius);
    }

    public static GCBlockGeometry vacuumGlass() {
        return new GCBlockGeometry(Shape.VACUUM_GLASS, Optional.empty(), 0.125F);
    }

    public static GCBlockGeometry cannedFood() {
        return new GCBlockGeometry(Shape.CANNED_FOOD, Optional.empty(), 0.125F);
    }

    @Override
    public MapCodec<GCBlockGeometry> codec() {
        return CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        if (this.shape == Shape.CANNED_FOOD) {
            resolver.markDependency(GCModelLoader.CANNED_FOOD_ROUND);
            resolver.markDependency(GCModelLoader.CANNED_FOOD_SQUARE);
        }
    }

    @Override
    public BlockStateModel bake(ModelBaker baker) {
        return switch (this.shape) {
            case PIPE -> new PipeBakedModel(bakeMaterial(baker, this.texture.orElseThrow(), false), this.radius);
            case WALKWAY_CENTER -> new WalkwayCenterModel(bakeMaterial(baker, this.texture.orElseThrow(), false), this.radius);
            case VACUUM_GLASS -> new VacuumGlassBakedModel(
                    bakeMaterial(baker, Constant.id("block/vacuum_glass_vanilla"), true),
                    bakeMaterial(baker, Constant.id("block/aluminum_decoration"), false));
            case CANNED_FOOD -> {
                Identifier model = Galacticraft.CONFIG.squareCannedFood() ? GCModelLoader.CANNED_FOOD_SQUARE : GCModelLoader.CANNED_FOOD_ROUND;
                yield new CannedFoodBakedModel(new SingleVariant.Unbaked(new Variant(model)).bake(baker));
            }
        };
    }

    private Material.Baked bakeMaterial(ModelBaker baker, Identifier texture, boolean translucent) {
        return baker.materials().get(new Material(texture, translucent), () -> ID.toString());
    }

    public enum Shape implements StringRepresentable {
        PIPE("pipe"), WALKWAY_CENTER("walkway_center"), VACUUM_GLASS("vacuum_glass"), CANNED_FOOD("canned_food");

        private final String serializedName;

        Shape(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }
}
