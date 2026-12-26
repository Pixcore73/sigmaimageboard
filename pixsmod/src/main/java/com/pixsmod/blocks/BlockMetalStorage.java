package com.pixsmod.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public final class BlockMetalStorage extends Block {
    public BlockMetalStorage(String metal, float hardness) {
        super(Material.IRON);
        setRegistryName(metal + "_block");
        setTranslationKey("pixsmod:" + metal + "_block");
        setHardness(hardness);
        setResistance(hardness * 3.0F);
        setHarvestLevel("pickaxe", 1);
    }
}
