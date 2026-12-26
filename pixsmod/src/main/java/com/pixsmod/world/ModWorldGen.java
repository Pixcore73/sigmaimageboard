package com.pixsmod.world;

import com.pixsmod.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.Random;

public final class ModWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) return;
        int x = chunkX * 16;
        int z = chunkZ * 16;
        generateOre(world, random, x, z, ModBlocks.COPPER_ORE, 7, 7, 24, 112);
        generateOre(world, random, x, z, ModBlocks.SILVER_ORE, 3, 5, 8, 48);
        generateOre(world, random, x, z, ModBlocks.LEAD_ORE, 4, 6, 12, 64);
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
}
