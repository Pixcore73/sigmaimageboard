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
    protected void generateLightBrightnessTable() {
        float ambient = 0.0F;
        for (int i = 0; i <= 15; i++) {
            float f1 = 1.0F - (float)i / 15.0F;
            this.lightBrightnessTable[i] =
                    ((1.0F - f1) / (f1 * 3.0F + 1.0F)) * (1.0F - ambient) + ambient;
        }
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
