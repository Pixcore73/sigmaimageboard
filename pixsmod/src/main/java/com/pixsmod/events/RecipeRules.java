package com.pixsmod.events;

import com.pixsmod.PixsMod;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistry;

/** Keep vanilla unlock IDs valid, but make four removed stone tools impossible to craft. */
@Mod.EventBusSubscriber(modid = PixsMod.MODID)
public final class RecipeRules {
    private RecipeRules() { }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void removeStoneToolRecipes(RegistryEvent.Register<IRecipe> event) {
        ForgeRegistry<IRecipe> registry = (ForgeRegistry<IRecipe>) event.getRegistry();
        disable(registry, "minecraft:stone_pickaxe");
        disable(registry, "minecraft:stone_shovel");
        disable(registry, "minecraft:stone_sword");
        disable(registry, "minecraft:stone_hoe");
        // minecraft:stone_axe is intentionally left available.
    }

    private static void disable(ForgeRegistry<IRecipe> registry, String id) {
        ResourceLocation location = new ResourceLocation(id);
        registry.remove(location);
        registry.register(new DisabledRecipe(location));
    }
}
