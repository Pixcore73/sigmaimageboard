package com.pixsmod.events;

import com.pixsmod.PixsMod;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistry;

/** The stone axe is the only vanilla stone-tier tool retained in this overhaul. */
@Mod.EventBusSubscriber(modid = PixsMod.MODID)
public final class RecipeRules {
    private RecipeRules() { }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void removeStoneToolRecipes(RegistryEvent.Register<IRecipe> event) {
        ForgeRegistry<IRecipe> registry = (ForgeRegistry<IRecipe>) event.getRegistry();
        registry.remove(new ResourceLocation("minecraft", "stone_pickaxe"));
        registry.remove(new ResourceLocation("minecraft", "stone_shovel"));
        registry.remove(new ResourceLocation("minecraft", "stone_sword"));
        registry.remove(new ResourceLocation("minecraft", "stone_hoe"));
        // minecraft:stone_axe is intentionally left available.
    }
}
