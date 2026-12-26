package com.pixsmod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Teleports close to its prey and detonates half a second later. */
public final class EntityPearler extends EntityMob {
    private int fuse = -1;

    public EntityPearler(World world) {
        super(world);
        this.setSize(0.7F, 1.9F);
        this.isImmuneToFire = true;
        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.ENDER_PEARL));
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 0.8D, true));
        this.tasks.addTask(5, new EntityAIWander(this, 0.55D));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(24.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.24D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(36.0D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote) return;
        EntityLivingBase target = this.getAttackTarget();
        if (target == null) return;

        double distance = this.getDistanceSq(target);
        if (distance > 100.0D && this.ticksExisted % 35 == 0) {
            double angle = this.rand.nextDouble() * Math.PI * 2.0D;
            double x = target.posX + Math.cos(angle) * (2.4D + this.rand.nextDouble());
            double z = target.posZ + Math.sin(angle) * (2.4D + this.rand.nextDouble());
            this.attemptTeleport(x, target.posY, z);
        }

        if (distance <= 12.25D && this.fuse < 0) this.fuse = 10;
        if (this.fuse >= 0) {
            if (this.fuse-- <= 0) {
                this.world.createExplosion(this, this.posX, this.posY + 0.4D, this.posZ, 2.4F, false);
                this.setDead();
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("PixsFuse", fuse);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        fuse = compound.hasKey("PixsFuse") ? compound.getInteger("PixsFuse") : -1;
    }

    public int getFuse() {
        return fuse;
    }
}
