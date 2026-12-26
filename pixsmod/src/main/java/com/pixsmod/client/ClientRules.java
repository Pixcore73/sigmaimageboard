package com.pixsmod.client;

import com.pixsmod.PixsMod;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = PixsMod.MODID, value = Side.CLIENT)
public final class ClientRules {
    private ClientRules() { }

    @SubscribeEvent
    public static void forceMoodyBrightness(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.gameSettings != null && minecraft.gameSettings.gammaSetting != 0.0F) {
            minecraft.gameSettings.gammaSetting = 0.0F;
        }
    }
}
