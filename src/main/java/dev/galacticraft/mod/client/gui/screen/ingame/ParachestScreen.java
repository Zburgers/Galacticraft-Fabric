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

package dev.galacticraft.mod.client.gui.screen.ingame;

import java.util.Optional;
import net.minecraft.client.renderer.RenderPipelines;
import dev.galacticraft.machinelib.client.api.util.DisplayUtil;
import dev.galacticraft.machinelib.client.api.util.GraphicsUtil;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.content.entity.ScalableFuelLevel;
import dev.galacticraft.mod.screen.ParachestMenu;
import dev.galacticraft.mod.util.DrawableUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class ParachestScreen extends AbstractContainerScreen<ParachestMenu> {
    private static Identifier[] parachestTexture = new Identifier[4];

    static {
        for (int i = 0; i < 4; i++) {
            parachestTexture[i] = Constant.id("textures/gui/chest_" + i * 18 + ".png");
        }
    }

    private final int inventorySlots;

    public ParachestScreen(ParachestMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component, 176, 146 + abstractContainerMenu.getContainer().getContainerSize() * 2);
        this.inventorySlots = abstractContainerMenu.getContainer().getContainerSize();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 103 + (this.inventorySlots == 3 ? 2 : 4);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float f) {
        Identifier texture = parachestTexture[(this.inventorySlots - 3) / 18];
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, i, j, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        var container = getMenu().getContainer();

        if (container instanceof ScalableFuelLevel scalable) {
            final int width = 34;
            final int height = 28;
            final int X = i + 17;
            final int Y = j + (this.inventorySlots == 3 ? 40 : 42) - height + this.inventorySlots * 2;
            final long capacity = FluidConstants.BUCKET * 5;
            final long amount = (long) scalable.getScaledFuelLevel(capacity);

            GraphicsUtil.drawFluid(graphics, X, Y, width, height, capacity, FluidVariant.of(GCFluids.FUEL), amount);

            boolean primary = true;
            for (int y = Y + height - 3; y > Y; y -= 3) {
                graphics.horizontalLine(X, X + (primary ? 9 : 7), y, 0xFFB31212);
                primary = !primary;
            }

            if (DrawableUtil.mouseIn(mouseX, mouseY, X - 1, Y - 1, width + 2, height + 2)) {
                graphics.fill(X, Y, X + width, Y + height, 0x80ffffff);

                List<Component> list = new ArrayList<>();
                DisplayUtil.createFluidTooltip(list, GCFluids.FUEL, null, amount, capacity);
                graphics.setTooltipForNextFrame(this.font, list, Optional.empty(), mouseX, mouseY);
            }
        }
    }

}