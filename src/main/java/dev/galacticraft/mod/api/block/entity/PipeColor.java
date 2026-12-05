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

package dev.galacticraft.mod.api.block.entity;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderGetter;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

public enum PipeColor {
    WHITE("white", Items.STAINED_GLASS_PANE.pick(DyeColor.WHITE), ConventionalItemTags.WHITE_DYES),
    ORANGE("orange", Items.STAINED_GLASS_PANE.pick(DyeColor.ORANGE), ConventionalItemTags.ORANGE_DYES),
    MAGENTA("magenta", Items.STAINED_GLASS_PANE.pick(DyeColor.MAGENTA), ConventionalItemTags.MAGENTA_DYES),
    LIGHT_BLUE("light_blue", Items.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_BLUE), ConventionalItemTags.LIGHT_BLUE_DYES),
    YELLOW("yellow", Items.STAINED_GLASS_PANE.pick(DyeColor.YELLOW), ConventionalItemTags.YELLOW_DYES),
    LIME("lime", Items.STAINED_GLASS_PANE.pick(DyeColor.LIME), ConventionalItemTags.LIME_DYES),
    PINK("pink", Items.STAINED_GLASS_PANE.pick(DyeColor.PINK), ConventionalItemTags.PINK_DYES),
    GRAY("gray", Items.STAINED_GLASS_PANE.pick(DyeColor.GRAY), ConventionalItemTags.GRAY_DYES),
    LIGHT_GRAY("light_gray", Items.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_GRAY), ConventionalItemTags.LIGHT_GRAY_DYES),
    CYAN("cyan", Items.STAINED_GLASS_PANE.pick(DyeColor.CYAN), ConventionalItemTags.CYAN_DYES),
    PURPLE("purple", Items.STAINED_GLASS_PANE.pick(DyeColor.PURPLE), ConventionalItemTags.PURPLE_DYES),
    BLUE("blue", Items.STAINED_GLASS_PANE.pick(DyeColor.BLUE), ConventionalItemTags.BLUE_DYES),
    BROWN("brown", Items.STAINED_GLASS_PANE.pick(DyeColor.BROWN), ConventionalItemTags.BROWN_DYES),
    GREEN("green", Items.STAINED_GLASS_PANE.pick(DyeColor.GREEN), ConventionalItemTags.GREEN_DYES),
    RED("red", Items.STAINED_GLASS_PANE.pick(DyeColor.RED), ConventionalItemTags.RED_DYES),
    BLACK("black", Items.STAINED_GLASS_PANE.pick(DyeColor.BLACK), ConventionalItemTags.BLACK_DYES),
    CLEAR("clear", null, null);

    public static final Codec<PipeColor> CODEC = Codec.STRING.xmap(s -> {
        for (PipeColor color : PipeColor.values()) {
            if (color.name.equals(s)) {
                return color;
            }
        }
        return null;
    }, color -> color.name);

    private final String name;
    private final @Nullable Item glassPane;
    private final @Nullable TagKey<Item> dye;

    PipeColor(String name, @Nullable Item glassPane, @Nullable TagKey<Item> dye) {
        this.name = name;
        this.glassPane = glassPane;
        this.dye = dye;
    }

    public static PipeColor fromDye(DyeColor dye) {
        return PipeColor.values()[dye.ordinal()];
    }

    public boolean canConnectTo(PipeColor other) {
        return this == CLEAR || other == CLEAR || this == other;
    }

    public String getName() {
        return this.name;
    }

    public Ingredient glassPane(HolderGetter<Item> items) {
        return this.glassPane == null
                ? Ingredient.of(items.getOrThrow(ConventionalItemTags.GLASS_PANES_COLORLESS))
                : Ingredient.of(this.glassPane);
    }

    public @Nullable TagKey<Item> dyeTag() {
        return this.dye;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static PipeColor[] byRainbowOrder() {
        return new PipeColor[] {
                CLEAR, WHITE, LIGHT_GRAY, GRAY, BLACK, BROWN, RED, ORANGE, YELLOW,
                LIME, GREEN, CYAN, LIGHT_BLUE, BLUE, PURPLE, MAGENTA, PINK
        };
    }
}
