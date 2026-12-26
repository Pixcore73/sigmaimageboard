package com.pixsmod.init;

import com.pixsmod.PixsMod;
import com.pixsmod.init.ModBlocks;
import com.pixsmod.items.ItemMetalPickaxe;
import com.pixsmod.items.ItemMetalAxe;
import com.pixsmod.items.ItemMetalArmor;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Material-specific tool and armor progression. Values are deliberately distinct. */
public final class MetalItems {
    public static final Item.ToolMaterial COPPER_TOOL =
            EnumHelper.addToolMaterial("PIX_COPPER", 2, 280, 6.0F, 2.0F, 14);
    public static final Item.ToolMaterial SILVER_TOOL =
            EnumHelper.addToolMaterial("PIX_SILVER", 2, 190, 7.5F, 2.5F, 20);
    public static final Item.ToolMaterial LEAD_TOOL =
            EnumHelper.addToolMaterial("PIX_LEAD", 1, 95, 3.5F, 1.0F, 5);
    public static final Item.ToolMaterial GOLD_TOOL =
            EnumHelper.addToolMaterial("PIX_GOLD", 0, 48, 11.0F, 1.0F, 22);
    public static final Item.ToolMaterial IRON_TOOL =
            EnumHelper.addToolMaterial("PIX_IRON", 2, 250, 6.0F, 2.0F, 14);
    public static final Item.ToolMaterial RUSTED_IRON_TOOL =
            EnumHelper.addToolMaterial("PIX_RUSTED_IRON", 2, 155, 5.0F, 1.8F, 5);

    public static final ItemArmor.ArmorMaterial COPPER_ARMOR = armorMaterial("PIX_COPPER", 15, new int[]{2, 5, 6, 2}, 13);
    public static final ItemArmor.ArmorMaterial SILVER_ARMOR = armorMaterial("PIX_SILVER", 12, new int[]{2, 4, 6, 2}, 20);
    public static final ItemArmor.ArmorMaterial LEAD_ARMOR = armorMaterial("PIX_LEAD", 11, new int[]{3, 5, 5, 2}, 4);
    public static final ItemArmor.ArmorMaterial GOLD_ARMOR = armorMaterial("PIX_GOLD", 8, new int[]{2, 5, 3, 1}, 22);
    public static final ItemArmor.ArmorMaterial IRON_ARMOR = armorMaterial("PIX_IRON", 15, new int[]{2, 5, 6, 2}, 14);
    public static final ItemArmor.ArmorMaterial RUSTED_IRON_ARMOR = armorMaterial("PIX_RUSTED_IRON", 12, new int[]{2, 4, 5, 1}, 5);

    public static final Item COPPER_INGOT = item("copper_ingot");
    public static final Item SILVER_INGOT = item("silver_ingot");
    public static final Item LEAD_INGOT = item("lead_ingot");
    public static final Item GOLD_INGOT = item("gold_ingot");
    public static final Item IRON_INGOT = item("iron_ingot");

    public static final Item COPPER_PICKAXE = tool(new ItemMetalPickaxe(COPPER_TOOL), "copper_pickaxe");
    public static final Item COPPER_AXE = tool(new ItemMetalAxe(COPPER_TOOL, 7.0F, -3.0F), "copper_axe");
    public static final Item COPPER_SHOVEL = tool(new ItemSpade(COPPER_TOOL), "copper_shovel");
    public static final Item COPPER_SWORD = tool(new ItemSword(COPPER_TOOL), "copper_sword");
    public static final Item COPPER_HOE = tool(new ItemHoe(COPPER_TOOL), "copper_hoe");

    public static final Item SILVER_PICKAXE = tool(new ItemMetalPickaxe(SILVER_TOOL), "silver_pickaxe");
    public static final Item SILVER_AXE = tool(new ItemMetalAxe(SILVER_TOOL, 7.5F, -3.0F), "silver_axe");
    public static final Item SILVER_SHOVEL = tool(new ItemSpade(SILVER_TOOL), "silver_shovel");
    public static final Item SILVER_SWORD = tool(new ItemSword(SILVER_TOOL), "silver_sword");
    public static final Item SILVER_HOE = tool(new ItemHoe(SILVER_TOOL), "silver_hoe");

    public static final Item LEAD_PICKAXE = tool(new ItemMetalPickaxe(LEAD_TOOL), "lead_pickaxe");
    public static final Item LEAD_AXE = tool(new ItemMetalAxe(LEAD_TOOL, 5.0F, -3.2F), "lead_axe");
    public static final Item LEAD_SHOVEL = tool(new ItemSpade(LEAD_TOOL), "lead_shovel");
    public static final Item LEAD_SWORD = tool(new ItemSword(LEAD_TOOL), "lead_sword");
    public static final Item LEAD_HOE = tool(new ItemHoe(LEAD_TOOL), "lead_hoe");

    public static final Item GOLD_PICKAXE = tool(new ItemMetalPickaxe(GOLD_TOOL), "gold_pickaxe");
    public static final Item GOLD_AXE = tool(new ItemMetalAxe(GOLD_TOOL, 7.0F, -3.0F), "gold_axe");
    public static final Item GOLD_SHOVEL = tool(new ItemSpade(GOLD_TOOL), "gold_shovel");
    public static final Item GOLD_SWORD = tool(new ItemSword(GOLD_TOOL), "gold_sword");
    public static final Item GOLD_HOE = tool(new ItemHoe(GOLD_TOOL), "gold_hoe");

    public static final Item IRON_PICKAXE = tool(new ItemMetalPickaxe(IRON_TOOL), "iron_pickaxe");
    public static final Item IRON_AXE = tool(new ItemMetalAxe(IRON_TOOL, 7.0F, -3.0F), "iron_axe");
    public static final Item IRON_SHOVEL = tool(new ItemSpade(IRON_TOOL), "iron_shovel");
    public static final Item IRON_SWORD = tool(new ItemSword(IRON_TOOL), "iron_sword");
    public static final Item IRON_HOE = tool(new ItemHoe(IRON_TOOL), "iron_hoe");
    public static final Item RUSTED_IRON_SWORD = tool(new ItemSword(RUSTED_IRON_TOOL), "rusted_iron_sword");
    public static final ItemArmor RUSTED_IRON_HELMET = armor(RUSTED_IRON_ARMOR, EntityEquipmentSlot.HEAD, "rusted_iron_helmet");
    public static final ItemArmor RUSTED_IRON_CHESTPLATE = armor(RUSTED_IRON_ARMOR, EntityEquipmentSlot.CHEST, "rusted_iron_chestplate");
    public static final ItemArmor RUSTED_IRON_LEGGINGS = armor(RUSTED_IRON_ARMOR, EntityEquipmentSlot.LEGS, "rusted_iron_leggings");
    public static final ItemArmor RUSTED_IRON_BOOTS = armor(RUSTED_IRON_ARMOR, EntityEquipmentSlot.FEET, "rusted_iron_boots");

    private static final List<Item> ITEMS = new ArrayList<Item>();

    static {
        Collections.addAll(ITEMS,
                COPPER_INGOT, SILVER_INGOT, LEAD_INGOT, GOLD_INGOT, IRON_INGOT,
                COPPER_PICKAXE, COPPER_AXE, COPPER_SHOVEL, COPPER_SWORD, COPPER_HOE,
                SILVER_PICKAXE, SILVER_AXE, SILVER_SHOVEL, SILVER_SWORD, SILVER_HOE,
                LEAD_PICKAXE, LEAD_AXE, LEAD_SHOVEL, LEAD_SWORD, LEAD_HOE,
                GOLD_PICKAXE, GOLD_AXE, GOLD_SHOVEL, GOLD_SWORD, GOLD_HOE,
                IRON_PICKAXE, IRON_AXE, IRON_SHOVEL, IRON_SWORD, IRON_HOE,
                RUSTED_IRON_SWORD, RUSTED_IRON_HELMET, RUSTED_IRON_CHESTPLATE,
                RUSTED_IRON_LEGGINGS, RUSTED_IRON_BOOTS);
        addArmorSet("copper", COPPER_ARMOR);
        addArmorSet("silver", SILVER_ARMOR);
        addArmorSet("lead", LEAD_ARMOR);
        addArmorSet("gold", GOLD_ARMOR);
        addArmorSet("iron", IRON_ARMOR);
    }

    private MetalItems() { }

    private static ItemArmor.ArmorMaterial armorMaterial(String name, int durability,
                                                          int[] reduction, int enchantability) {
        return EnumHelper.addArmorMaterial(name, "pixsmod:" + name.replace("PIX_", "").toLowerCase(), durability,
                reduction, enchantability, net.minecraft.init.SoundEvents.ITEM_ARMOR_EQUIP_IRON, 0.0F);
    }

    private static Item item(String name) {
        Item result = new Item();
        result.setRegistryName(name);
        result.setTranslationKey("pixsmod:" + name);
        result.setCreativeTab(net.minecraft.creativetab.CreativeTabs.MATERIALS);
        return result;
    }

    private static Item tool(Item result, String name) {
        result.setRegistryName(name);
        result.setTranslationKey("pixsmod:" + name);
        result.setCreativeTab(net.minecraft.creativetab.CreativeTabs.TOOLS);
        return result;
    }

    private static ItemArmor armor(ItemArmor.ArmorMaterial material, EntityEquipmentSlot slot, String name) {
        ItemArmor result = new ItemMetalArmor(material, slot, name.substring(0, name.lastIndexOf("_")));
        result.setRegistryName(name);
        result.setTranslationKey("pixsmod:" + name);
        result.setCreativeTab(net.minecraft.creativetab.CreativeTabs.COMBAT);
        return result;
    }

    private static void addArmorSet(String metal, ItemArmor.ArmorMaterial material) {
        addArmor(metal, material, EntityEquipmentSlot.HEAD, "helmet");
        addArmor(metal, material, EntityEquipmentSlot.CHEST, "chestplate");
        addArmor(metal, material, EntityEquipmentSlot.LEGS, "leggings");
        addArmor(metal, material, EntityEquipmentSlot.FEET, "boots");
    }

    private static void addArmor(String metal, ItemArmor.ArmorMaterial material,
                                 EntityEquipmentSlot slot, String suffix) {
        String name = metal + "_" + suffix;
        ItemArmor result = new ItemMetalArmor(material, slot, name.substring(0, name.lastIndexOf("_")));
        result.setRegistryName(name);
        result.setTranslationKey("pixsmod:" + name);
        result.setCreativeTab(net.minecraft.creativetab.CreativeTabs.COMBAT);
        // Rust/metal quality affects longevity too: each set remains distinct in defense and durability.
        ITEMS.add(result);
    }

    public static List<Item> all() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static void registerRecipes() {
        addMetalRecipes("copper", COPPER_INGOT, COPPER_PICKAXE, COPPER_AXE, COPPER_SHOVEL, COPPER_SWORD, COPPER_HOE);
        addMetalRecipes("silver", SILVER_INGOT, SILVER_PICKAXE, SILVER_AXE, SILVER_SHOVEL, SILVER_SWORD, SILVER_HOE);
        addMetalRecipes("lead", LEAD_INGOT, LEAD_PICKAXE, LEAD_AXE, LEAD_SHOVEL, LEAD_SWORD, LEAD_HOE);
        addMetalRecipes("gold", GOLD_INGOT, GOLD_PICKAXE, GOLD_AXE, GOLD_SHOVEL, GOLD_SWORD, GOLD_HOE);
        addMetalRecipes("iron", IRON_INGOT, IRON_PICKAXE, IRON_AXE, IRON_SHOVEL, IRON_SWORD, IRON_HOE);
        addStorageRecipe("copper", COPPER_INGOT, ModBlocks.COPPER_BLOCK);
        addStorageRecipe("silver", SILVER_INGOT, ModBlocks.SILVER_BLOCK);
        addStorageRecipe("lead", LEAD_INGOT, ModBlocks.LEAD_BLOCK);
        addStorageRecipe("gold", GOLD_INGOT, ModBlocks.GOLD_BLOCK);
        addStorageRecipe("iron", IRON_INGOT, ModBlocks.IRON_BLOCK);
    }

    private static void addMetalRecipes(String metal, Item ingot, Item pick, Item axe,
                                        Item shovel, Item sword, Item hoe) {
        Item nugget = nuggetFor(metal);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_ingot_from_nuggets"), null,
                new ItemStack(ingot), "NNN", "NNN", "NNN", 'N', nugget);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_pickaxe"), null,
                new ItemStack(pick), "MMM", " S ", " S ", 'M', ingot, 'S', Items.STICK);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_axe"), null,
                new ItemStack(axe), "MM", "MS", " S", 'M', ingot, 'S', Items.STICK);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_shovel"), null,
                new ItemStack(shovel), "M", "S", "S", 'M', ingot, 'S', Items.STICK);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_sword"), null,
                new ItemStack(sword), "M", "M", "S", 'M', ingot, 'S', Items.STICK);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_hoe"), null,
                new ItemStack(hoe), "MM", " S", " S", 'M', ingot, 'S', Items.STICK);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_helmet"), null,
                new ItemStack(getArmor(metal, EntityEquipmentSlot.HEAD)), "MMM", "M M", 'M', ingot);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_chestplate"), null,
                new ItemStack(getArmor(metal, EntityEquipmentSlot.CHEST)), "M M", "MMM", "MMM", 'M', ingot);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_leggings"), null,
                new ItemStack(getArmor(metal, EntityEquipmentSlot.LEGS)), "MMM", "M M", "M M", 'M', ingot);
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_boots"), null,
                new ItemStack(getArmor(metal, EntityEquipmentSlot.FEET)), "M M", "M M", 'M', ingot);
    }

    private static void addStorageRecipe(String metal, Item ingot, net.minecraft.block.Block block) {
        GameRegistry.addShapedRecipe(PixsMod.id(metal + "_block"), null,
                new ItemStack(block), "III", "III", "III", 'I', ingot);
    }

    private static Item nuggetFor(String metal) {
        if ("copper".equals(metal)) return ModItems.COPPER_NUGGET;
        if ("silver".equals(metal)) return ModItems.SILVER_NUGGET;
        if ("lead".equals(metal)) return ModItems.LEAD_NUGGET;
        if ("gold".equals(metal)) return ModItems.GOLD_NUGGET;
        return ModItems.IRON_NUGGET;
    }

    public static ItemArmor getArmor(String metal, EntityEquipmentSlot slot) {
        String suffix;
        switch (slot) {
            case HEAD: suffix = "helmet"; break;
            case CHEST: suffix = "chestplate"; break;
            case LEGS: suffix = "leggings"; break;
            case FEET: suffix = "boots"; break;
            default: return null;
        }
        String name = metal + "_" + suffix;
        for (Item item : ITEMS) {
            if (name.equals(item.getRegistryName().getPath()) && item instanceof ItemArmor) {
                return (ItemArmor) item;
            }
        }
        return null;
    }
}
