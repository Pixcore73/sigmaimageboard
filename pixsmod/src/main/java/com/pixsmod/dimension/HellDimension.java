package com.pixsmod.dimension;

import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;

public final class HellDimension {
    public static final int ID = DimensionManager.getNextFreeDimId();
    public static final DimensionType TYPE =
            DimensionType.register("PixsHell", "_pixs_hell", ID, HellWorldProvider.class, false);

    private HellDimension() { }

    public static void register() {
        DimensionManager.registerDimension(ID, TYPE);
    }
}
