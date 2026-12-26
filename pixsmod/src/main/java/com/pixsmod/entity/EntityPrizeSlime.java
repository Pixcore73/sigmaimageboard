package com.pixsmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Rare, non-aggressive prize slime. Its children remain prize slimes and flee players. */
public final class EntityPrizeSlime extends EntitySlime {
    public EntityPrizeSlime(World world) {
        super(world);
        this.setSlimeSize(4, true);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();
        this.tasks.addTask(1, new FleePlayers(this));
    }

    @Override
    protected EntitySlime createInstance() {
        return new EntityPrizeSlime(this.world);
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        // Harmless: touching the prize slime never deals damage.
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        // Only the smallest children yield experience, about five levels across a full split tree.
        return this.getSlimeSize() == 1 ? 14 : 0;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return false;
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && this.world.getDifficulty() != net.minecraft.world.EnumDifficulty.PEACEFUL;
    }

    private static final class FleePlayers extends EntityAIBase {
        private final EntityPrizeSlime slime;
        private EntityPlayer nearest;

        FleePlayers(EntityPrizeSlime slime) {
            this.slime = slime;
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            nearest = null;
            double best = 4096.0D * 4096.0D;
            for (EntityPlayer player : slime.world.playerEntities) {
                double distance = slime.getDistanceSq(player);
                if (distance < best) {
                    best = distance;
                    nearest = player;
                }
            }
            return nearest != null;
        }

        @Override
        public void updateTask() {
            if (nearest == null || !nearest.isEntityAlive()) return;
            double dx = slime.posX - nearest.posX;
            double dz = slime.posZ - nearest.posZ;
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 0.01D) {
                dx = slime.rand.nextDouble() - 0.5D;
                dz = slime.rand.nextDouble() - 0.5D;
                length = Math.sqrt(dx * dx + dz * dz);
            }
            double tx = slime.posX + dx / length * 12.0D;
            double tz = slime.posZ + dz / length * 12.0D;
            slime.getNavigator().tryMoveToXYZ(tx, slime.posY, tz, 1.25D);
        }
    }
}
