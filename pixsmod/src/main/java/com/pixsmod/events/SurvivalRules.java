package com.pixsmod.events;

import com.pixsmod.init.ModItems;
import com.pixsmod.world.InvasionData;
import com.pixsmod.entity.EntityMetalMan;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Core rules: hard difficulty, no Nether bypass, zombie block pressure, and hit slow. */
public final class SurvivalRules {
    private static final String BREAK_X = "PixZombieBreakX";
    private static final String BREAK_Y = "PixZombieBreakY";
    private static final String BREAK_Z = "PixZombieBreakZ";
    private static final String BREAK_TICKS = "PixZombieBreakTicks";

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld().isRemote) return;
        event.getWorld().getWorldInfo().setDifficulty(EnumDifficulty.HARD);
        event.getWorld().getWorldInfo().setDifficultyLocked(true);
    }

    @SubscribeEvent
    public void onKnockback(LivingKnockBackEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity instanceof net.minecraft.entity.monster.IMob)) return;
        if (entity instanceof net.minecraft.entity.passive.EntityBat) return;
        String name = entity.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        if (name.contains("mouse") || name.contains("tiny") || name.contains("mite")) return;
        event.setStrength(0.0F);
        event.setRatioX(0.0F);
        event.setRatioZ(0.0F);
        entity.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 30, 0, false, true));
    }

    @SubscribeEvent
    public void onMetalManFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityMetalMan) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onNetherTravel(EntityTravelToDimensionEvent event) {
        if (event.getDimension() == -1) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onVanillaOreHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote) return;
        Block block = event.getState().getBlock();
        ItemStack drop = ItemStack.EMPTY;
        if (block == Blocks.IRON_ORE) drop = new ItemStack(ModItems.MEDIUM_IRON);
        else if (block == Blocks.GOLD_ORE) drop = new ItemStack(ModItems.MEDIUM_GOLD);
        if (!drop.isEmpty()) {
            event.getDrops().clear();
            event.getDrops().add(drop);
        }
    }

    @SubscribeEvent
    public void onVillagerDeath(LivingDeathEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        if (event.getEntityLiving() instanceof EntityVillager &&
                event.getSource().getTrueSource() instanceof EntityPlayer) {
            InvasionData.get(event.getEntityLiving().world).recordVillagerKill();
        }
    }

    @SubscribeEvent
    public void onZombieUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase living = event.getEntityLiving();
        if (!(living instanceof EntityZombie) || living.world.isRemote || living.ticksExisted % 2 != 0) return;
        EntityZombie zombie = (EntityZombie) living;
        EntityLivingBase target = zombie.getAttackTarget();
        if (target == null || !zombie.isEntityAlive() ||
                !zombie.world.getGameRules().getBoolean("mobGriefing")) {
            clearBreakProgress(zombie.getEntityData());
            return;
        }

        RayTraceResult hit = zombie.world.rayTraceBlocks(zombie.getPositionEyes(1.0F),
                target.getPositionEyes(1.0F), false, true, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            clearBreakProgress(zombie.getEntityData());
            return;
        }

        BlockPos pos = hit.getBlockPos();
        IBlockState state = zombie.world.getBlockState(pos);
        Block block = state.getBlock();
        Material material = state.getMaterial();
        boolean door = block instanceof BlockDoor && material == Material.WOOD;
        boolean loose = material == Material.GROUND || material == Material.GRASS ||
                material == Material.SAND || material == Material.CLAY ||
                block == Blocks.GRAVEL || block == Blocks.COBBLESTONE;
        boolean wood = material == Material.WOOD && !door;
        if (!door && !loose && !wood) {
            clearBreakProgress(zombie.getEntityData());
            return;
        }

        NBTTagCompound tag = zombie.getEntityData();
        if (tag.getInteger(BREAK_X) != pos.getX() ||
                tag.getInteger(BREAK_Y) != pos.getY() ||
                tag.getInteger(BREAK_Z) != pos.getZ()) {
            tag.setInteger(BREAK_X, pos.getX());
            tag.setInteger(BREAK_Y, pos.getY());
            tag.setInteger(BREAK_Z, pos.getZ());
            tag.setInteger(BREAK_TICKS, 0);
        }
        int ticks = tag.getInteger(BREAK_TICKS) + 2;
        tag.setInteger(BREAK_TICKS, ticks);

        int required = door ? 1200 : wood ? 2400 : 60;
        if (ticks >= required && zombie.world.getBlockState(pos).getBlock() == block) {
            zombie.world.destroyBlock(pos, true);
            clearBreakProgress(tag);
            zombie.world.playEvent(2001, pos, Block.getStateId(state));
        }
    }

    private static void clearBreakProgress(NBTTagCompound tag) {
        tag.setInteger(BREAK_X, Integer.MIN_VALUE);
        tag.setInteger(BREAK_Y, Integer.MIN_VALUE);
        tag.setInteger(BREAK_Z, Integer.MIN_VALUE);
        tag.setInteger(BREAK_TICKS, 0);
    }
}
