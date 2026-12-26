package com.pixsmod.blocks;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import java.util.Random;

/** Very dim, blue sulfur flame used as eerie environmental light in Hell. */
public final class BlockSulfurFire extends Block {
    private static final AxisAlignedBB BOX = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.45D, 0.9D);

    public BlockSulfurFire() {
        super(Material.FIRE);
        setRegistryName("sulfur_fire");
        setTranslationKey("pixsmod:sulfur_fire");
        setLightLevel(0.10F);
        setHardness(0.0F);
        setResistance(0.0F);
        setTickRandomly(true);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return BOX;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (!world.isRemote) {
            entity.setFire(3);
            entity.attackEntityFrom(DamageSource.IN_FIRE, 1.0F);
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isAirBlock(pos.down())) {
            world.setBlockToAir(pos);
        }
    }
}
