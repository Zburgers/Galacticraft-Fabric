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

package dev.galacticraft.mod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.galacticraft.api.rocket.part.RocketPartTypes;
import dev.galacticraft.mod.content.GCBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static dev.galacticraft.mod.Constant.RocketWorkbench.CENTER_X;

public class RocketRecipe implements Recipe<RecipeInput> {
    private final String group;
    private final ItemStackTemplate result;

    private final Ingredient cone;
    private final Ingredient engine;
    private final Ingredient body;
    private final Ingredient fins;
    private final Optional<Ingredient> boosters;
    private final Optional<Ingredient> storage;

    private final int bodyHeight;

    public RocketRecipe(String group, ItemStackTemplate result, int bodyHeight, Ingredient body, Ingredient cone, Ingredient engine, Ingredient fins, Optional<Ingredient> boosters, Optional<Ingredient> storage) {
        this.group = group;
        this.result = result;

        this.bodyHeight = bodyHeight;
        this.body = body;
        this.cone = cone;
        this.engine = engine;
        this.fins = fins;
        this.boosters = boosters;
        this.storage = storage;
    }

    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(this.cone);

        for (int i = 0; i < this.bodyHeight * 2; i++)
            ingredients.add(this.body);

        this.boosters.ifPresent(booster -> {
            ingredients.add(booster);
            ingredients.add(booster);
        });

        for (int i = 0; i < 4; i++)
            ingredients.add(this.fins);

        ingredients.add(this.engine);

        this.storage.ifPresent(ingredients::add);

        return ingredients;
    }

    public @NotNull ItemStack getToastSymbol() {
        return new ItemStack(GCBlocks.ROCKET_WORKBENCH);
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        NonNullList<Ingredient> ingredients = this.getIngredients();

        if (ingredients.size() != input.size())
            return false;

        for (int i = 0; i < ingredients.size(); i++) {
            if (!ingredients.get(i).test(input.getItem(i)))
                return false;
        }

        return true;
    }

    @Override
    public @NotNull ItemStack assemble(RecipeInput input) {
        return this.result.create();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height > 0;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result.create();
    }

    @Override
    public @NotNull RecipeSerializer<RocketRecipe> getSerializer() {
        return GCRecipes.ROCKET_SERIALIZER;
    }

    @Override
    public @NotNull RecipeType<RocketRecipe> getType() {
        return GCRecipes.ROCKET_TYPE;
    }

    @Override
    public @NotNull String group() {
        return this.group;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public ItemStack result() {
        return this.result.create();
    }

    public Ingredient cone() {
        return this.cone;
    }

    public Ingredient engine() {
        return this.engine;
    }

    public Ingredient body() {
        return this.body;
    }

    public Ingredient fins() {
        return this.fins;
    }

    public Optional<Ingredient> boosters() {
        return this.boosters;
    }

    public Optional<Ingredient> storage() {
        return this.storage;
    }

    public int bodyHeight() {
        return this.bodyHeight;
    }

    public static List<RocketSlotData> slotData(int bodyHeight, boolean hasBoosters) {
        List<RocketSlotData> data = new ArrayList<>();
        int rocketHeight = 18 * (bodyHeight + 2);
        int y = 81 - rocketHeight / 2;

        // Cone
        data.add(new RocketSlotData(RocketPartTypes.CONE, CENTER_X - 9, y));

        // Body
        for (int i = 0; i < bodyHeight; i++) {
            data.add(new RocketSlotData(RocketPartTypes.BODY, CENTER_X - 18, 18 + 18 * i + y));
            data.add(new RocketSlotData(RocketPartTypes.BODY, CENTER_X, 18 + 18 * i + y));
        }

        // Boosters
        if (hasBoosters) {
            data.add(new RocketSlotData(RocketPartTypes.BOOSTER, CENTER_X - 36, 18 * bodyHeight - 18 + y));
            data.add(new RocketSlotData(RocketPartTypes.BOOSTER, CENTER_X + 18, 18 * bodyHeight - 18 + y));
        }

        // Left fins
        data.add(new RocketSlotData(RocketPartTypes.FIN, CENTER_X - 36, 18 * bodyHeight + y));
        data.add(new RocketSlotData(RocketPartTypes.FIN, CENTER_X - 36, 18 * bodyHeight + 18 + y));

        // Right fins
        data.add(new RocketSlotData(RocketPartTypes.FIN, CENTER_X + 18, 18 * bodyHeight + y, true));
        data.add(new RocketSlotData(RocketPartTypes.FIN, CENTER_X + 18, 18 * bodyHeight + 18 + y, true));

        // Engine
        data.add(new RocketSlotData(RocketPartTypes.ENGINE, CENTER_X - 9, 18 * bodyHeight + 18 + y));

        return data;
    }

    public record RocketSlotData(RocketPartTypes partType, int x, int y, boolean mirror) {
        public RocketSlotData(RocketPartTypes partType, int x, int y) {
            this(partType, x, y, false);
        }
    }

    public static class Serializer {

        public static final MapCodec<RocketRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.group),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
                Codec.INT.fieldOf("body_height").forGetter(r -> r.bodyHeight),
                Ingredient.CODEC.fieldOf("body").forGetter(r -> r.body),
                Ingredient.CODEC.fieldOf("cone").forGetter(r -> r.cone),
                Ingredient.CODEC.fieldOf("engine").forGetter(r -> r.engine),
                Ingredient.CODEC.fieldOf("fins").forGetter(r -> r.fins),
                Ingredient.CODEC.optionalFieldOf("boosters").forGetter(recipe -> recipe.boosters),
                Ingredient.CODEC.optionalFieldOf("storage").forGetter(recipe -> recipe.storage)
        ).apply(instance, RocketRecipe::new));

        // RocketRecipe has too many fields for StreamCodec.composite oops
        public static final StreamCodec<RegistryFriendlyByteBuf, RocketRecipe> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public @NotNull RocketRecipe decode(RegistryFriendlyByteBuf buf) {
                return new RocketRecipe(
                        ByteBufCodecs.STRING_UTF8.decode(buf),
                        ItemStackTemplate.STREAM_CODEC.decode(buf),
                        ByteBufCodecs.INT.decode(buf),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                        Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.decode(buf),
                        Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.decode(buf)
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, RocketRecipe r) {
                ByteBufCodecs.STRING_UTF8.encode(buf, r.group);
                ItemStackTemplate.STREAM_CODEC.encode(buf, r.result);
                ByteBufCodecs.INT.encode(buf, r.bodyHeight);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, r.body);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, r.cone);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, r.engine);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, r.fins);
                Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.encode(buf, r.boosters);
                Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.encode(buf, r.storage);
            }
        };


    }
}
