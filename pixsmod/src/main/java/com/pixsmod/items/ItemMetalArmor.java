package com.pixsmod.items;

import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/** Armor item with an explicit mod namespace and per-metal texture layers. */
public final class ItemMetalArmor extends ItemArmor {
    private final String textureMetal;

    public ItemMetalArmor(ArmorMaterial material, EntityEquipmentSlot slot, String textureMetal) {
        super(material, 0, slot);
        this.textureMetal = textureMetal;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        int layer = slot == EntityEquipmentSlot.LEGS ? 2 : 1;
        return "pixsmod:textures/models/armor/" + textureMetal + "_layer_" + layer + ".png";
    }
}
