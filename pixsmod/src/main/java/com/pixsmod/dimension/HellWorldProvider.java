package com.pixsmod.dimension;

import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.gen.ChunkGeneratorHell;
import net.minecraft.world.gen.IChunkGenerator;

public final class HellWorldProvider extends WorldProviderHell {
    @Override
    public DimensionType getDimensionType() {
        return HellDimension.TYPE;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        // The vanilla Hell terrain generator is retained, but structure generation is disabled.
        return new ChunkGeneratorHell(world, false, world.getSeed());
    }

    @Override
    public boolean canRespawnHere() {
        return true;
    }

    @Override
    public boolean isSurfaceWorld() {
        return false;
    }
}
