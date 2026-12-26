package com.pixsmod.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import java.util.Random;

/** An exceptionally hard, mineable layer that seals the Hell dimension. */
public final class BlockMineableBedrock extends Block {
    public BlockMineableBedrock() {
        super(Material.ROCK);
        setRegistryName("mineable_bedrock");
        setTranslationKey("pixsmod:mineable_bedrock");
        setHardness(100.0F);
        setResistance(6000.0F);
        setHarvestLevel("pickaxe", 3);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(Random random) {
        return 1;
    }
}
