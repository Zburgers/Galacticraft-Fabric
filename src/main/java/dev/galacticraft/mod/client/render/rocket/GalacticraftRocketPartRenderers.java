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

package dev.galacticraft.mod.client.render.rocket;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.galacticraft.api.entity.rocket.render.RocketPartRendererRegistry;
import dev.galacticraft.api.rocket.RocketData;
import dev.galacticraft.api.rocket.RocketPartReference;
import net.minecraft.client.renderer.SubmitNodeCollector;
import java.util.Optional;
import dev.galacticraft.impl.client.rocket.render.BakedModelRocketPartRenderer;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCRocketParts;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

public class GalacticraftRocketPartRenderers {
    public static final Identifier DEFAULT_CONE = Constant.id("models/misc/rocket_cone_basic.json");
    public static final Identifier ADVANCED_CONE = Constant.id("models/misc/rocket_cone_advanced.json");
    public static final Identifier SLOPED_CONE = Constant.id("models/misc/rocket_cone_sloped.json");
    public static final Identifier DEFAULT_BODY = Constant.id("models/misc/rocket_body.json");
    public static final Identifier DEFAULT_FIN = Constant.id("models/misc/rocket_fins.json");
    public static final Identifier DEFAULT_ENGINE = Constant.id("models/misc/rocket_engine.json");
    public static final Identifier BOOSTER_TIER_1 = Constant.id("models/misc/rocket_thruster_tier_1.json");
    public static final Identifier BOOSTER_TIER_2 = Constant.id("models/misc/rocket_thruster_tier_2.json");

    public static void register() {
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.TIER_1_CONE, new BakedModelRocketPartRenderer(DEFAULT_CONE));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.ADVANCED_CONE, new BakedModelRocketPartRenderer(ADVANCED_CONE));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.SLOPED_CONE, new BakedModelRocketPartRenderer(SLOPED_CONE));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.TIER_1_BODY, new BakedModelRocketPartRenderer(DEFAULT_BODY));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.TIER_1_FIN, new BakedModelRocketPartRenderer(DEFAULT_FIN));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.TIER_1_ENGINE, new BakedModelRocketPartRenderer(DEFAULT_ENGINE));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.STORAGE_UPGRADE, new BakedModelItemRocketPartRenderer(Items.CHEST.getDefaultInstance()));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.TIER_1_BOOSTER, new BakedModelRocketPartRenderer(BOOSTER_TIER_1));
        RocketPartRendererRegistry.INSTANCE.register(GCRocketParts.TIER_2_BOOSTER, new BakedModelRocketPartRenderer(BOOSTER_TIER_2));
    }

    public static void submit(PoseStack matrices, RocketData data, SubmitNodeCollector collector, int light, int overlay) {
        matrices.pushPose();
        submitPart(data.engine(), matrices, data, collector, light, overlay);
        matrices.translate(0.0F, 0.5F, 0.0F);
        submitPart(data.booster(), matrices, data, collector, light, overlay);
        submitPart(data.fin(), matrices, data, collector, light, overlay);
        matrices.translate(0.0F, 1.0F, 0.0F);
        submitPart(data.body(), matrices, data, collector, light, overlay);
        matrices.translate(0.0F, 1.75F, 0.0F);
        submitPart(data.cone(), matrices, data, collector, light, overlay);
        matrices.popPose();
    }

    private static void submitPart(Optional<? extends RocketPartReference<? extends dev.galacticraft.api.rocket.part.RocketPart<?, ?>>> part, PoseStack matrices, RocketData data,
                                   SubmitNodeCollector collector, int light, int overlay) {
        if (part.isEmpty()) return;
        matrices.pushPose();
        RocketPartRendererRegistry.INSTANCE.getRenderer(part.get().key()).submit(matrices, data, collector, light, overlay);
        matrices.popPose();
    }
}
