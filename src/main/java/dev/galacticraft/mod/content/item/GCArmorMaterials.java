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

package dev.galacticraft.mod.content.item;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.tag.GCItemTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public final class GCArmorMaterials {
    public static final ArmorMaterial SENSOR_GLASSES = material("sensor_glasses", 0, 0, 0, 0, 0,
            9, 0.0F, 0.0F, GCItemTags.METEORIC_IRON_REPAIR_MATERIALS);
    public static final ArmorMaterial HEAVY_DUTY = material("heavy_duty", 3, 6, 8, 3, 30,
            9, 1.0F, 1.0F, GCItemTags.STEEL_REPAIR_MATERIALS);
    public static final ArmorMaterial DESH = material("desh", 4, 7, 9, 4, 42,
            12, 3.0F, 2.0F, GCItemTags.DESH_REPAIR_MATERIALS);
    public static final ArmorMaterial TITANIUM = material("titanium", 5, 7, 10, 5, 26,
            20, 1.0F, 0.0F, GCItemTags.TITANIUM_ARMOR_REPAIR_MATERIALS);

    private GCArmorMaterials() {
    }

    private static ArmorMaterial material(String id, int helmet, int chest, int leggings, int boots, int body,
                                          int enchantability, float toughness, float knockbackResistance,
                                          TagKey<Item> repairItems) {
        var defense = Map.of(ArmorType.HELMET, helmet, ArmorType.CHESTPLATE, chest,
                ArmorType.LEGGINGS, leggings, ArmorType.BOOTS, boots, ArmorType.BODY, body);
        // The original items have no durability component.
        return new ArmorMaterial(0, defense, enchantability, SoundEvents.ARMOR_EQUIP_IRON, toughness, knockbackResistance,
                repairItems, ResourceKey.create(EquipmentAssets.ROOT_ID, Constant.id(id)));
    }
}
