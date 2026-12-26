package com.pixsmod.init;

import com.pixsmod.PixsMod;
import com.pixsmod.blocks.BlockOreDeposit;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = PixsMod.MODID)
public final class ModBlocks {
    public static final Block COPPER_ORE = new BlockOreDeposit("copper", ModItems.MEDIUM_COPPER, 3.0F, 1);
    public static final Block SILVER_ORE = new BlockOreDeposit("silver", ModItems.MEDIUM_SILVER, 3.5F, 2);
    public static final Block LEAD_ORE = new BlockOreDeposit("lead", ModItems.MEDIUM_LEAD, 3.0F, 1);
    public static final Block IRON_ORE = new BlockOreDeposit("iron", ModItems.MEDIUM_IRON, 3.0F, 1);
    public static final Block GOLD_ORE = new BlockOreDeposit("gold", ModItems.MEDIUM_GOLD, 3.0F, 2);
    public static final Block MINEABLE_BEDROCK = new com.pixsmod.blocks.BlockMineableBedrock();
    public static final Block SULFUR = new com.pixsmod.blocks.BlockSulfur();
    public static final Block SULFUR_FIRE = new com.pixsmod.blocks.BlockSulfurFire();
    public static final Block COPPER_BLOCK = new com.pixsmod.blocks.BlockMetalStorage("copper", 5.0F);
    public static final Block SILVER_BLOCK = new com.pixsmod.blocks.BlockMetalStorage("silver", 5.0F);
    public static final Block LEAD_BLOCK = new com.pixsmod.blocks.BlockMetalStorage("lead", 4.0F);
    public static final Block GOLD_BLOCK = new com.pixsmod.blocks.BlockMetalStorage("gold", 3.0F);
    public static final Block IRON_BLOCK = new com.pixsmod.blocks.BlockMetalStorage("iron", 5.0F);

    public static void register() { }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(COPPER_ORE, SILVER_ORE, LEAD_ORE, IRON_ORE, GOLD_ORE, MINEABLE_BEDROCK, SULFUR, SULFUR_FIRE, COPPER_BLOCK, SILVER_BLOCK, LEAD_BLOCK, GOLD_BLOCK, IRON_BLOCK);
    }

    @SubscribeEvent
    public static void registerBlockItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(itemBlock(COPPER_ORE), itemBlock(SILVER_ORE),
                itemBlock(LEAD_ORE), itemBlock(IRON_ORE), itemBlock(GOLD_ORE),
                itemBlock(MINEABLE_BEDROCK), itemBlock(SULFUR), itemBlock(COPPER_BLOCK),
                itemBlock(SILVER_BLOCK), itemBlock(LEAD_BLOCK), itemBlock(GOLD_BLOCK), itemBlock(IRON_BLOCK));
    }

    private static ItemBlock itemBlock(Block block) {
        ItemBlock item = new ItemBlock(block);
        item.setRegistryName(block.getRegistryName());
        return item;
    }
}
