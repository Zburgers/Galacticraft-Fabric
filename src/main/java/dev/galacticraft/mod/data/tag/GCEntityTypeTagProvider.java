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

package dev.galacticraft.mod.data.tag;

import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.tag.GCEntityTypeTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import java.util.concurrent.CompletableFuture;

public class GCEntityTypeTagProvider extends FabricTagsProvider.EntityTypeTagsProvider {

    public GCEntityTypeTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider arg) {
        this.builder(GCEntityTypeTags.HAS_FOOTPRINTS)
                .add(EntityTypes.PLAYER.builtInRegistryHolder().key());

        this.builder(GCEntityTypeTags.HAS_OXYGEN_SETUP)
                .add(GCEntityTypes.EVOLVED_ZOMBIE.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_CREEPER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_SKELETON.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_SPIDER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_ENDERMAN.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_WITCH.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_PILLAGER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_EVOKER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_VINDICATOR.builtInRegistryHolder().key());
        this.builder(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                .addTag(GCEntityTypeTags.HAS_OXYGEN_SETUP);

        this.builder(GCEntityTypeTags.HAS_PET_INVENTORY)
                .add(EntityTypes.WOLF.builtInRegistryHolder().key())
                .add(EntityTypes.CAT.builtInRegistryHolder().key())
                .add(EntityTypes.PARROT.builtInRegistryHolder().key());

        this.builder(GCEntityTypeTags.IMMUNE_TO_ACID)
                .add(EntityTypes.TRIDENT.builtInRegistryHolder().key())
                .add(GCEntityTypes.THROWABLE_METEOR_CHUNK.builtInRegistryHolder().key());
        this.builder(GCEntityTypeTags.SENSITIVE_TO_ACID)
                .add(EntityTypes.TNT.builtInRegistryHolder().key());

        this.builder(GCEntityTypeTags.CAN_REENTER_ATMOSPHERE)
                .add(EntityTypes.PLAYER.builtInRegistryHolder().key());

        this.builder(EntityTypeTags.IMPACT_PROJECTILES)
                .add(GCEntityTypes.THROWABLE_METEOR_CHUNK.builtInRegistryHolder().key());
        this.builder(EntityTypeTags.FALL_DAMAGE_IMMUNE)
                .add(GCEntityTypes.ROCKET.builtInRegistryHolder().key())
                .add(GCEntityTypes.LANDER.builtInRegistryHolder().key());

        this.builder(EntityTypeTags.SKELETONS)
                .add(GCEntityTypes.EVOLVED_SKELETON.builtInRegistryHolder().key())
                .add(GCEntityTypes.SKELETON_BOSS.builtInRegistryHolder().key());
        this.builder(EntityTypeTags.ZOMBIES)
                .add(GCEntityTypes.EVOLVED_ZOMBIE.builtInRegistryHolder().key());
        this.builder(EntityTypeTags.RAIDERS)
                .add(GCEntityTypes.EVOLVED_WITCH.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_PILLAGER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_EVOKER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_VINDICATOR.builtInRegistryHolder().key());
        this.builder(EntityTypeTags.ILLAGER)
                .add(GCEntityTypes.EVOLVED_PILLAGER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_EVOKER.builtInRegistryHolder().key())
                .add(GCEntityTypes.EVOLVED_VINDICATOR.builtInRegistryHolder().key());
        this.builder(EntityTypeTags.ARTHROPOD)
                .add(GCEntityTypes.EVOLVED_SPIDER.builtInRegistryHolder().key());
    }
}
