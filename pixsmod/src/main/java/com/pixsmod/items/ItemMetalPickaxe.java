package com.pixsmod.items;

import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.Item;

/** Public constructor wrapper around the protected vanilla pickaxe constructor. */
public final class ItemMetalPickaxe extends ItemPickaxe {
    public ItemMetalPickaxe(Item.ToolMaterial material) {
        super(material);
    }
}
