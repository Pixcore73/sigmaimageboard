package com.pixsmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/** Rare, non-aggressive prize slime. Its children are also prize slimes. */
public final class EntityPrizeSlime extends EntitySlime {
    public EntityPrizeSlime(World world) {
        super(world);
        this.setSlimeSize(4, true);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();
        // It knows players at long range and only attempts to escape them.
        this.tasks.addTask(1, new EntityAIAvoidEntity<EntityPlayer>(this, EntityPlayer.class, 4096.0F, 1.1D, 1.55D));
    }

    @Override
    protected EntitySlime createInstance() {
        return new EntityPrizeSlime(this.world);
    }

    @Override
    protected void setSlimeSize(int size, boolean resetHealth) {
        super.setSlimeSize(size, resetHealth);
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        // A prize slime never damages or pushes a player.
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        // The standard 4 -> 2 -> 1 split tree yields roughly five early-game levels overall.
        return this.getSlimeSize() == 1 ? 5 : 0;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return false;
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && this.world.getDifficulty() != net.minecraft.world.EnumDifficulty.PEACEFUL;
    }
}
