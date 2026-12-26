package com.pixsmod.world;

import com.pixsmod.PixsMod;
import com.pixsmod.entity.EntityArrowStalker;
import com.pixsmod.entity.EntityHellDemon;
import com.pixsmod.entity.EntityColoredSilverfish;
import com.pixsmod.entity.EntityLivingFire;
import com.pixsmod.entity.EntityMetalMan;
import com.pixsmod.entity.EntityPearler;
import com.pixsmod.entity.EntityPrizeSlime;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

/** World-time based invasion scheduler. All progression is saved per world. */
@Mod.EventBusSubscriber(modid = PixsMod.MODID, value = Side.SERVER)
public final class InvasionController {
    private InvasionController() { }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        World world = event.world;
        if (world.provider.getDimension() != 0) return;
        long now = world.getTotalWorldTime();
        if (now % 1200L != 0L) return;

        InvasionData data = InvasionData.get(world);
        if (!data.isHellConnected()) return;

        int stage = data.getInvasionStage(now);
        trySpawnPrizeSlime(world, data, now);
        trySpawnInvader(world, data, stage);
    }

    private static void trySpawnPrizeSlime(World world, InvasionData data, long now) {
        if (now < data.getNextPrizeAt()) return;
        boolean nearbyPrize = false;
        for (net.minecraft.entity.Entity loaded : world.loadedEntityList) {
            if (loaded instanceof EntityPrizeSlime && !loaded.isDead) {
                nearbyPrize = true;
                break;
            }
        }
        if (nearbyPrize) {
            data.setNextPrizeAt(now + 7200000L);
            return;
        }
        EntityPlayer player = randomPlayer(world);
        if (player == null) return;
        EntityPrizeSlime slime = new EntityPrizeSlime(world);
        if (placeAround(world, player, slime, 28, 48, false)) {
            data.setNextPrizeAt(now + 7200000L);
        } else {
            data.setNextPrizeAt(now + 24000L);
        }
    }

    private static void trySpawnInvader(World world, InvasionData data, int stage) {
        EntityPlayer player = randomPlayer(world);
        if (player == null) return;
        int nearbyHostiles = 0;
        for (net.minecraft.entity.Entity entity : world.getEntitiesWithinAABB(net.minecraft.entity.Entity.class,
                player.getEntityBoundingBox().grow(72.0D))) {
            if (entity instanceof net.minecraft.entity.monster.IMob) nearbyHostiles++;
        }
        if (nearbyHostiles >= 7) return;

        double chance = 0.08D * data.getDemonSpawnMultiplier();
        int x = (int)player.posX + world.rand.nextInt(49) - 24;
        int z = (int)player.posZ + world.rand.nextInt(49) - 24;
        BlockPos ground = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
        int light = world.getLightFromNeighbors(player.getPosition());
        if (light == 0) chance *= 1.5D;
        if (world.rand.nextDouble() >= chance) return;

        int roll = world.rand.nextInt(100);
        EntityLiving invader;
        if (stage == 1) {
            invader = new EntityArrowStalker(world);
        } else if (stage == 2) {
            invader = roll < 60 ? new EntityArrowStalker(world) : new EntityLivingFire(world);
        } else if (stage == 3) {
            if (roll < 8) invader = new EntityHellDemon(world);
            else if (roll < 42) invader = new EntityArrowStalker(world);
            else if (roll < 76) invader = new EntityLivingFire(world);
            else invader = new EntityMetalMan(world);
        } else {
            if (roll < 8) invader = new EntityHellDemon(world);
            else if (roll < 36) invader = new EntityArrowStalker(world);
            else if (roll < 64) invader = new EntityLivingFire(world);
            else if (roll < 87) invader = new EntityMetalMan(world);
            else if (roll < 98) invader = new EntityPearler(world);
            else invader = new net.minecraft.entity.monster.EntityBlaze(world);
        }
        placeAround(world, player, invader, 18, 34, invader instanceof EntityArrowStalker);
    }

    private static EntityPlayer randomPlayer(World world) {
        if (world.playerEntities.isEmpty()) return null;
        return (EntityPlayer) world.playerEntities.get(world.rand.nextInt(world.playerEntities.size()));
    }

    private static boolean placeAround(World world, EntityPlayer player, EntityLiving entity,
                                       int minDistance, int maxDistance, boolean mustBeDark) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double distance = minDistance + world.rand.nextDouble() * (maxDistance - minDistance);
            int x = (int)Math.floor(player.posX + Math.cos(angle) * distance);
            int z = (int)Math.floor(player.posZ + Math.sin(angle) * distance);
            BlockPos pos;
            if (mustBeDark) {
                int y = Math.max(8, (int)player.posY - 5 - world.rand.nextInt(30));
                pos = new BlockPos(x, y, z);
                if (world.getLightFromNeighbors(pos) != 0) continue;
            } else {
                pos = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
            }
            IBlockState floor = world.getBlockState(pos.down());
            if (!floor.isSideSolid(world, pos.down(), net.minecraft.util.EnumFacing.UP)) continue;
            if (!world.isAirBlock(pos) || !world.isAirBlock(pos.up())) continue;
            entity.setLocationAndAngles(x + 0.5D, pos.getY(), z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
            if (entity instanceof EntityColoredSilverfish) {
                ((EntityColoredSilverfish) entity).setVariant(world.rand.nextBoolean() ? 1 : 2);
            }
            return world.spawnEntity(entity);
        }
        return false;
    }
}
