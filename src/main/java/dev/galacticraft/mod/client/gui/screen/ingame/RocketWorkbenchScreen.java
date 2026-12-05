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

import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Vector3f;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.machine.storage.VariableSizedContainer;
import dev.galacticraft.mod.screen.RocketWorkbenchMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.joml.Quaternionf;

import static dev.galacticraft.mod.Constant.RocketWorkbench.*;

public class RocketWorkbenchScreen extends AbstractContainerScreen<RocketWorkbenchMenu> implements VariableSizedContainer.Listener {
    private static final int UI_WIDTH = 176;
    private static final int UI_HEIGHT = 249;

    private final RocketEntity entity;

    public RocketWorkbenchScreen(RocketWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, UI_WIDTH, UI_HEIGHT);
        this.inventoryLabelX = this.inventoryLabelY = Integer.MAX_VALUE;

        this.entity = new RocketEntity(GCEntityTypes.ROCKET, menu.workbench.getLevel());
        this.entity.setData(menu.previewRocket());
        this.entity.setYRot(60);
    }

    @Override
    public void onSizeChanged() {
        this.onItemChanged();
    }

    @Override
    public void onItemChanged() {
        this.entity.setData(this.menu.previewRocket());
    }

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelY = this.imageHeight - 96;
    }

    @Override
    public void added() {
        super.added();
        this.menu.workbench.ingredients.addListener(this.menu);
        this.menu.workbench.ingredients.addListener(this);
    }

    @Override
    public void removed() {
        super.removed();
        this.menu.workbench.ingredients.removeListener(this);
        this.menu.workbench.ingredients.removeListener(this.menu);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SCREEN_TEXTURE, this.leftPos, this.topPos, 0, 0,
                UI_WIDTH, UI_HEIGHT, 256, 256);
        for (Slot slot : this.menu.slots) {
            if (slot.container instanceof VariableSizedContainer) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SCREEN_TEXTURE, this.leftPos + slot.x - 1,
                        this.topPos + slot.y - 1, SLOT_U, SLOT_V, SLOT_WIDTH, SLOT_HEIGHT, 256, 256);
            }
        }

        this.entity.setYRot(this.entity.getYRot() + delta);
        this.entity.yRotO = this.entity.getYRot();
        extractPreview(guiGraphics, this.entity, this.leftPos + ROCKET_X, this.topPos + ROCKET_Y);
    }

    public static void extractPreview(GuiGraphicsExtractor guiGraphics, RocketEntity entity, int x, int y) {
        var state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1.0F);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        // The supplied coordinates anchor the rocket base in the original workbench and recipe viewers.
        guiGraphics.entity(state, 15, new Vector3f(0.0F, 2.2F, 0.0F),
                new Quaternionf().rotationXYZ(0.43633232F, 0.0F, (float) Math.PI), null,
                x - 32, y - 78, x + 32, y + 12);
    }
}
