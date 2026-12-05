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

import com.mojang.serialization.MapCodec;
import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.fluid.FluidData;
import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.util.CannedFoodColorCache;
import dev.galacticraft.mod.client.util.ColorUtil;
import dev.galacticraft.mod.client.util.TextureUtils;
import dev.galacticraft.mod.content.GCFluids;
import net.fabricmc.fabric.api.client.rendering.v1.InvalidateRenderStateCallback;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public enum GCItemTints implements ItemTintSource, StringRepresentable {
    RAINBOW("rainbow"),
    CANNED_FOOD("canned_food"),
    FLUID("fluid");

    private static final MapCodec<GCItemTints> CODEC = StringRepresentable.fromEnum(GCItemTints::values).fieldOf("source");
    private static final Map<FluidVariant, Integer> FLUID_COLORS = new HashMap<>();
    private final String name;

    GCItemTints(String name) {
        this.name = name;
    }

    public static void register() {
        ItemTintSources.ID_MAPPER.put(Constant.id("item_tint"), CODEC);
        InvalidateRenderStateCallback.EVENT.register(() -> {
            FLUID_COLORS.clear();
            CannedFoodColorCache.clear();
        });
    }

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return switch (this) {
            case RAINBOW -> ColorUtil.getRainbowOpaque();
            case CANNED_FOOD -> ARGB.opaque(CannedFoodColorCache.getCanColor(stack));
            case FLUID -> {
                FluidData data = stack.get(GCDataComponents.FLUID_DATA);
                yield data == null || data.variant().isBlank() ? -1 : FLUID_COLORS.computeIfAbsent(data.variant(), GCItemTints::fluidColor);
            }
        };
    }

    private static int fluidColor(FluidVariant variant) {
        int color = FluidVariantRendering.getColor(variant);
        if (color != -1) {
            return color;
        }
        if (variant.isOf(Gases.METHANE)) {
            return 0xFF80FFFF;
        }
        if (variant.isOf(GCFluids.LIQUID_OXYGEN)) {
            return 0xFFD76453;
        }

        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(variant.getFluid().defaultFluidState()).stillMaterial().sprite();
        if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            return -1;
        }
        return ARGB.opaque(TextureUtils.calculateAverageColor(sprite));
    }

    @Override
    public MapCodec<GCItemTints> type() {
        return CODEC;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
