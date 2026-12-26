package com.pixsmod.events;

import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class SurvivalRules {
    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld().isRemote) return;
        event.getWorld().getWorldInfo().setDifficulty(EnumDifficulty.HARD);
        event.getWorld().getWorldInfo().setDifficultyLocked(true);
    }
}
