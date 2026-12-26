package com.pixsmod.items;

import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;

/** Public constructor wrapper around the protected vanilla axe constructor. */
public final class ItemMetalAxe extends ItemAxe {
    public ItemMetalAxe(Item.ToolMaterial material, float damage, float speed) {
        super(material, damage, speed);
    }
}
