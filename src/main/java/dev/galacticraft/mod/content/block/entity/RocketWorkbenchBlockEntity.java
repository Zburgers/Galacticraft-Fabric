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

package dev.galacticraft.mod.content.block.entity;

import net.minecraft.world.Containers;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCBlockEntityTypes;
import dev.galacticraft.mod.recipe.RocketRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Optional;
import dev.galacticraft.mod.machine.storage.VariableSizedContainer;
import dev.galacticraft.mod.screen.RocketWorkbenchMenu;
import dev.galacticraft.mod.tag.GCItemTags;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RocketWorkbenchBlockEntity extends BlockEntity implements ExtendedMenuProvider<RocketWorkbenchMenu.OpeningData>, VariableSizedContainer.Listener {
    private static final ResourceKey<Recipe<?>> TIER_ONE_RECIPE = Constant.key(Registries.RECIPE, "rocket/rocket");

    public final SimpleContainer output = new SimpleContainer(1) {
        @Override
        public boolean canPlaceItem(int index, ItemStack stack) {
            return false;
        }
    };

    public final SimpleContainer chests = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            RocketWorkbenchBlockEntity.this.ingredients.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof TntBlock) {
                return true;
            }

            return stack.is(GCItemTags.ROCKET_STORAGE_UPGRADE_ITEMS);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    };

    // Using a VariableSizedContainer here to support different recipes in the future
    public final VariableSizedContainer ingredients = new VariableSizedContainer(14);

    public RocketWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(GCBlockEntityTypes.ROCKET_WORKBENCH, pos, state);
        this.ingredients.addListener(this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.output.getItem(0).isEmpty()) {
            output.store("Output", ItemStack.CODEC, this.output.getItem(0));
        }
        this.ingredients.save(output.child("Inventory"));
        this.chests.storeAsItemList(output.list("Chests", ItemStack.CODEC));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.output.setItem(0, input.read("Output", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        this.ingredients.load(input.childOrEmpty("Inventory"));
        this.chests.fromItemList(input.listOrEmpty("Chests", ItemStack.CODEC));
    }

    public void resizeInventory(int newSize) {
        if (newSize >= this.ingredients.getTargetSize()) {
            this.ingredients.resize(newSize);
        } else {
            // TODO drop excess items
            this.ingredients.resize(newSize);
        }
    }

    @Override
    public @NotNull Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return recipe(serverPlayer.level()).map(recipe -> new RocketWorkbenchMenu(i, this, inventory, recipe)).orElse(null);
        }
        return null;
    }

    @Override
    public void onSizeChanged() {
        this.setChanged();
    }

    @Override
    public void onItemChanged() {
        this.setChanged();
    }

    private static Optional<RocketRecipe> recipe(ServerLevel level) {
        return level.recipeAccess().byKey(TIER_ONE_RECIPE).map(RecipeHolder::value)
                .filter(RocketRecipe.class::isInstance).map(RocketRecipe.class::cast);
    }

    @Override
    public RocketWorkbenchMenu.OpeningData getScreenOpeningData(ServerPlayer player) {
        return new RocketWorkbenchMenu.OpeningData(this.getBlockPos(), recipe(player.level()).orElseThrow());
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel server) {
            Containers.dropContents(server, pos, this.ingredients);
            Containers.dropContents(server, pos, this.chests);
        }
        super.preRemoveSideEffects(pos, state);
    }
}
