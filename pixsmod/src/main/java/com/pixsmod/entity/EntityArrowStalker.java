package com.pixsmod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** A single animated arrow that patiently tracks a player through cave passages. */
public final class EntityArrowStalker extends EntityMob {
    public EntityArrowStalker(World world) {
        super(world);
        this.setSize(0.36F, 0.36F);
        this.setNoAI(false);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 0.42D, true));
        this.tasks.addTask(4, new EntityAIWander(this, 0.38D));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(8.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.11D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64.0D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote || this.ticksExisted % 10 != 0) return;
        EntityLivingBase target = this.getAttackTarget();
        if (target == null) return;
        double dx = target.posX - this.posX;
        double dy = target.posY + 0.4D - this.posY;
        double dz = target.posZ - this.posZ;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length > 0.001D) {
            double speed = 0.11D;
            // Path navigation makes it turn around walls rather than phase through blocks.
            this.getMoveHelper().setMoveTo(this.posX + dx / length * 4.0D,
                    this.posY + dy / length * 4.0D, this.posZ + dz / length * 4.0D, speed);
            this.rotationYaw = (float)(MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
        }
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && this.world.getLight(this.getPosition()) <= 0;
    }
}
