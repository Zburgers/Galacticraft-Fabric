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

package dev.galacticraft.mod.world.gen.surfacerule;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.HolderGetter;
import com.mojang.serialization.MapCodec;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.world.biome.GCBiomes;
import dev.galacticraft.mod.world.gen.GCNoiseData;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.SurfaceRules.ConditionSource;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class MoonSurfaceRules {
    private static final RuleSource BEDROCK = block(Blocks.BEDROCK);
    private static final RuleSource LUNASLATE = block(GCBlocks.LUNASLATE);
    private static final RuleSource MOON_DIRT = block(GCBlocks.MOON_DIRT);
    private static final RuleSource MOON_ROCK = block(GCBlocks.MOON_ROCK);
    private static final RuleSource MOON_TURF = block(GCBlocks.MOON_TURF);
    private static final RuleSource MOON_BASALT = block(GCBlocks.MOON_BASALT);
    private static final RuleSource DEBUG_STATE = block(GCBlocks.ALUMINUM_DECORATION.block());

    public static @NotNull RuleSource createDefaultRule(HolderGetter<Biome> biomes) {
        ConditionSource isMare = SurfaceRules.isBiome(biomes, GCBiomes.Moon.BASALTIC_MARE);
        ConditionSource isHighlands = SurfaceRules.isBiome(biomes);
        RuleSource secondaryMaterial = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isMare, MOON_BASALT),
                SurfaceRules.ifTrue(isHighlands, MOON_DIRT));
        RuleSource surfaceMaterial = SurfaceRules.sequence(
                SurfaceRules.ifTrue(isMare, MOON_BASALT),
                SurfaceRules.ifTrue(isHighlands, MOON_TURF));
        RuleSource surfaceGeneration = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, surfaceMaterial),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, secondaryMaterial));

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.isBiome(biomes, GCBiomes.Moon.BASALTIC_MARE, GCBiomes.Moon.LUNAR_LOWLANDS),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(
                                        SurfaceRules.noiseCondition2d(GCNoiseData.EROSION, 0.035, 0.0465),
                                        MOON_TURF
                                ),
                                SurfaceRules.ifTrue(
                                        SurfaceRules.noiseCondition2d(GCNoiseData.EROSION, 0.039, 0.0545),
                                        MOON_ROCK
                                ),
                                SurfaceRules.ifTrue(
                                        SurfaceRules.noiseCondition2d(GCNoiseData.EROSION, 0.0545, 0.069),
                                        MOON_BASALT
                                )
                        )
                ),

                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), BEDROCK),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), surfaceGeneration),
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("lunaslate", VerticalAnchor.absolute(-4), VerticalAnchor.absolute(4)), LUNASLATE)
        );
    }

    @Contract("_ -> new")
    private static @NotNull RuleSource block(@NotNull Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }

    @Contract("_ -> new")
    public static SurfaceRules.@NotNull ConditionSource biome(@NotNull TagKey<Biome> biome) {
        return new BiomeTagRule(biome);
    }

    public static void register() {
        MapCodec<RuleSource> moonCodec = RecordCodecBuilder.mapCodec(instance ->
                instance.group(RegistryOps.<Biome, RuleSource>retrieveGetter(Registries.BIOME))
                        .apply(instance, MoonSurfaceRules::createDefaultRule));
        Registry.register(BuiltInRegistries.MATERIAL_RULE, Constant.id("moon"), moonCodec);
        Registry.register(BuiltInRegistries.MATERIAL_CONDITION, Constant.id("biome_tag"), BiomeTagRule.CODEC);
    }
}
