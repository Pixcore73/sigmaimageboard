package com.pixsmod.init;

import com.pixsmod.PixsMod;
import com.pixsmod.items.ItemMediumNugget;
import net.minecraft.item.Item;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod.EventBusSubscriber(modid = PixsMod.MODID)
public final class ModItems {
    public static final Item MEDIUM_COPPER = new ItemMediumNugget("copper");
    public static final Item MEDIUM_SILVER = new ItemMediumNugget("silver");
    public static final Item MEDIUM_LEAD = new ItemMediumNugget("lead");
    public static final Item MEDIUM_IRON = new ItemMediumNugget("iron");
    public static final Item MEDIUM_GOLD = new ItemMediumNugget("gold");

    public static final Item COPPER_NUGGET = nugget("copper");
    public static final Item SILVER_NUGGET = nugget("silver");
    public static final Item LEAD_NUGGET = nugget("lead");
    public static final Item IRON_NUGGET = Items.IRON_NUGGET;
    public static final Item GOLD_NUGGET = Items.GOLD_NUGGET;
    public static final Item IRON_CHUNK = new Item();
    static { IRON_CHUNK.setRegistryName("iron_chunk"); IRON_CHUNK.setTranslationKey("pixsmod:iron_chunk"); IRON_CHUNK.setCreativeTab(net.minecraft.creativetab.CreativeTabs.MATERIALS); }

    private static Item nugget(String metal) {
        Item item = new Item();
        item.setRegistryName(metal + "_nugget");
        item.setTranslationKey("pixsmod:" + metal + "_nugget");
        return item;
    }

    public static void register() { }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(MEDIUM_COPPER, MEDIUM_SILVER, MEDIUM_LEAD,
                MEDIUM_IRON, MEDIUM_GOLD, COPPER_NUGGET, SILVER_NUGGET,
                LEAD_NUGGET, IRON_CHUNK);
        event.getRegistry().registerAll(MetalItems.all().toArray(new Item[0]));
    }

    public static void registerSmelting() {
        GameRegistry.addSmelting(MEDIUM_COPPER, new ItemStack(COPPER_NUGGET, 4), 0.1F);
        GameRegistry.addSmelting(MEDIUM_SILVER, new ItemStack(SILVER_NUGGET, 4), 0.1F);
        GameRegistry.addSmelting(MEDIUM_LEAD, new ItemStack(LEAD_NUGGET, 4), 0.1F);
        GameRegistry.addSmelting(MEDIUM_IRON, new ItemStack(IRON_NUGGET, 4), 0.1F);
        GameRegistry.addSmelting(MEDIUM_GOLD, new ItemStack(GOLD_NUGGET, 4), 0.1F);
        MetalItems.registerRecipes();
        GameRegistry.addSmelting(IRON_CHUNK, new ItemStack(MetalItems.IRON_INGOT), 0.35F);
    }
}
