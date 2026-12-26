package com.pixsmod.items;

import net.minecraft.item.Item;

public final class ItemMediumNugget extends Item {
    public ItemMediumNugget(String metal) {
        setRegistryName("medium_" + metal + "_nugget");
        setTranslationKey("pixsmod:medium_" + metal + "_nugget");
        setMaxStackSize(64);
    }
}
