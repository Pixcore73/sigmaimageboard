package com.pixsmod.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public final class BlockSulfur extends Block {
    public BlockSulfur() {
        super(Material.ROCK);
        setRegistryName("sulfur");
        setTranslationKey("pixsmod:sulfur");
        setHardness(2.0F);
        setResistance(10.0F);
        setHarvestLevel("pickaxe", 0);
    }
}
