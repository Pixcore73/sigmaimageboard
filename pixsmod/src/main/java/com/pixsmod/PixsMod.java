package com.pixsmod;

import com.pixsmod.init.ModBlocks;
import com.pixsmod.init.ModItems;
import com.pixsmod.world.ModWorldGen;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = PixsMod.MODID, name = PixsMod.NAME, version = PixsMod.VERSION,
        acceptedMinecraftVersions = "[1.12.2]")
public final class PixsMod {
    public static final String MODID = "pixsmod";
    public static final String NAME = "PixsMod";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModItems.register();
        ModBlocks.register();
        MinecraftForge.EVENT_BUS.register(new com.pixsmod.events.SurvivalRules());
        GameRegistry.registerWorldGenerator(new ModWorldGen(), 20);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModItems.registerSmelting();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
