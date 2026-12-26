package com.pixsmod.world;

import com.pixsmod.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;

import java.util.Random;

public final class ModWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() == 0) {
            generateOre(world, random, chunkX * 16, chunkZ * 16, ModBlocks.COPPER_ORE, 7, 7, 24, 112);
            generateOre(world, random, chunkX * 16, chunkZ * 16, ModBlocks.SILVER_ORE, 3, 5, 8, 48);
            generateOre(world, random, chunkX * 16, chunkZ * 16, ModBlocks.LEAD_ORE, 4, 6, 12, 64);
            generateOre(world, random, chunkX * 16, chunkZ * 16, ModBlocks.IRON_ORE, 5, 7, 4, 72);
            generateOre(world, random, chunkX * 16, chunkZ * 16, ModBlocks.GOLD_ORE, 2, 5, 4, 32);
            generateBedrockOre(world, random, chunkX, chunkZ);
        } else if (world.provider.getDimension() == com.pixsmod.dimension.HellDimension.ID) {
            generateHellDecorations(world, random, chunkX, chunkZ);
        }
    }

    private void generateOre(World world, Random random, int chunkX, int chunkZ, Block block,
                             int attempts, int veinSize, int minY, int maxY) {
        WorldGenMinable generator = new WorldGenMinable(block.getDefaultState(), veinSize);
        int range = maxY - minY + 1;
        for (int i = 0; i < attempts; i++) {
            int x = chunkX + random.nextInt(16);
            int y = minY + random.nextInt(range);
            int z = chunkZ + random.nextInt(16);
            generator.generate(world, random, new BlockPos(x, y, z));
        }
    }

    private void generateBedrockOre(World world, Random random, int chunkX, int chunkZ) {
        Block[] ores = {ModBlocks.COPPER_ORE, ModBlocks.SILVER_ORE, ModBlocks.LEAD_ORE,
                ModBlocks.IRON_ORE, ModBlocks.GOLD_ORE};
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = (chunkX << 4) + random.nextInt(16);
            int z = (chunkZ << 4) + random.nextInt(16);
            int y = random.nextInt(5);
            BlockPos pos = new BlockPos(x, y, z);
            if ((world.getBlockState(pos).getBlock() == Blocks.BEDROCK || world.getBlockState(pos).getBlock() == ModBlocks.MINEABLE_BEDROCK) && random.nextInt(4) == 0) {
                world.setBlockState(pos, ores[random.nextInt(ores.length)].getDefaultState(), 2);
            }
        }
    }

    private void generateHellDecorations(World world, Random random, int chunkX, int chunkZ) {
        for (int i = 0; i < 14; i++) {
            int x = (chunkX << 4) + random.nextInt(16);
            int z = (chunkZ << 4) + random.nextInt(16);
            int y = 30 + random.nextInt(80);
            BlockPos pos = new BlockPos(x, y, z);
            if (world.getBlockState(pos).getBlock() == Blocks.NETHERRACK) {
                if (random.nextInt(4) == 0) {
                    world.setBlockState(pos, ModBlocks.SULFUR.getDefaultState(), 2);
                }
                BlockPos fire = pos.up();
                if (world.isAirBlock(fire) && random.nextInt(5) == 0) {
                    world.setBlockState(fire, ModBlocks.SULFUR_FIRE.getDefaultState(), 2);
                }
            }
        }
    }
}
