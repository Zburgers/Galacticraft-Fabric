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
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public class SpaceTravelScreen extends Screen {
    private static final Identifier TEXTURE = Constant.id("textures/block/tin_decoration.png");
    private static final String[] POSSIBLE_TEXTS = new String[]{
            Translations.Ui.SMALL_STEP,
            Translations.Ui.GIANT_LEAP,
            Translations.Ui.PREPARE_FOR_ENTRY
    };
    private final int text;
    private String dots = ".";
    private final Component planet;
    private final ResourceKey<Level> target;

    public SpaceTravelScreen(Component planet, ResourceKey<Level> target) {
        super(GameNarrator.NO_TITLE);
        this.planet = planet;
        this.target = target;
        this.text = (int) (System.currentTimeMillis() % 3);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        for (int y = 0; y < this.height; y += 32) {
            for (int x = 0; x < this.width; x += 32) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0,
                        Math.min(32, this.width - x), Math.min(32, this.height - y), 32, 32, 0xFFC8C8C8);
            }
        }

        if (minecraft.level.getRandom().nextInt(30) == 1) {
            if (dots.equals("...")) {
                dots = ".";
            } else {
                dots += '.';
            }
        }
        graphics.centeredText(this.font, Component.translatable(Translations.Ui.TRAVELING_TO, this.planet), this.width / 2, this.height / 2 - 40, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.translatable(POSSIBLE_TEXTS[this.text]).append(this.dots), this.width / 2, this.height / 2 - 50, 0xFFFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (minecraft.level.dimension().equals(this.target)) this.minecraft.gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
