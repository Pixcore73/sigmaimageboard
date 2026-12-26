package com.pixsmod.client;

import com.pixsmod.PixsMod;
import com.pixsmod.init.ModBlocks;
import com.pixsmod.init.ModItems;
import com.pixsmod.init.MetalItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = PixsMod.MODID, value = Side.CLIENT)
public final class ModelRegistration {
    private ModelRegistration() { }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        register(ModItems.MEDIUM_COPPER);
        register(ModItems.MEDIUM_SILVER);
        register(ModItems.MEDIUM_LEAD);
        register(ModItems.MEDIUM_IRON);
        register(ModItems.MEDIUM_GOLD);
        register(ModItems.COPPER_NUGGET);
        register(ModItems.SILVER_NUGGET);
        register(ModItems.LEAD_NUGGET);
        registerWithModel(ModItems.IRON_NUGGET, "iron_nugget");
        registerWithModel(ModItems.GOLD_NUGGET, "gold_nugget");
        register(ModItems.IRON_CHUNK);
        register(Item.getItemFromBlock(ModBlocks.COPPER_ORE));
        register(Item.getItemFromBlock(ModBlocks.SILVER_ORE));
        register(Item.getItemFromBlock(ModBlocks.LEAD_ORE));
        register(Item.getItemFromBlock(ModBlocks.IRON_ORE));
        register(Item.getItemFromBlock(ModBlocks.GOLD_ORE));
        register(Item.getItemFromBlock(ModBlocks.MINEABLE_BEDROCK));
        register(Item.getItemFromBlock(ModBlocks.SULFUR));
        register(Item.getItemFromBlock(ModBlocks.COPPER_BLOCK));
        register(Item.getItemFromBlock(ModBlocks.SILVER_BLOCK));
        register(Item.getItemFromBlock(ModBlocks.LEAD_BLOCK));
        register(Item.getItemFromBlock(ModBlocks.GOLD_BLOCK));
        register(Item.getItemFromBlock(ModBlocks.IRON_BLOCK));
        for (Item item : MetalItems.all()) register(item);
    }

    private static void register(Item item) {
        ResourceLocation id = item.getRegistryName();
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new net.minecraft.client.renderer.block.model.ModelResourceLocation(id, "inventory"));
    }

    private static void registerWithModel(Item item, String modelName) {
        ResourceLocation id = new ResourceLocation(PixsMod.MODID, modelName);
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new net.minecraft.client.renderer.block.model.ModelResourceLocation(id, "inventory"));
    }
}
