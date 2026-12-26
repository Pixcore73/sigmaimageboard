package com.pixsmod.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import java.util.Random;

public final class BlockOreDeposit extends Block {
    private final Item drop;

    public BlockOreDeposit(String metal, Item drop, float hardness, int harvestLevel) {
        super(Material.ROCK);
        this.drop = drop;
        setRegistryName(metal + "_ore");
        setTranslationKey("pixsmod:" + metal + "_ore");
        setHardness(hardness);
        setResistance(3.0F);
        setHarvestLevel("pickaxe", harvestLevel);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return drop;
    }

    @Override
    public int quantityDropped(Random random) {
        return 1 + random.nextInt(2);
    }
}
