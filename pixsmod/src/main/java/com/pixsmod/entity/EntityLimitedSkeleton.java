package com.pixsmod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

/** A bow skeleton is constrained by a finite supply of poor arrows. */
public final class EntityLimitedSkeleton extends EntitySkeleton {
    private static final int MAX_ARROWS = 7;
    private int arrows;

    public EntityLimitedSkeleton(World world) {
        super(world);
        this.arrows = 4 + this.rand.nextInt(4);
        this.setCanPickUpLoot(true);
    }

    @Override
    protected void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        if (target == null) return;
        if (this.arrows <= 0 || this.getDistance(target) <= 2.15F) {
            this.setSwingingArms(true);
            this.swingArm(EnumHand.MAIN_HAND);
            this.attackEntityAsMob(target);
            return;
        }
        --this.arrows;
        super.attackEntityWithRangedAttack(target, distanceFactor);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote || this.arrows >= MAX_ARROWS || this.ticksExisted % 10 != 0) return;
        for (EntityItem item : this.world.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().grow(1.25D))) {
            ItemStack stack = item.getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.ARROW) {
                int take = Math.min(MAX_ARROWS - this.arrows, stack.getCount());
                this.arrows += take;
                stack.shrink(take);
                if (stack.isEmpty()) item.setDead();
                break;
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("PixsArrows", this.arrows);
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        super.dropFewItems(wasRecentlyHit, lootingModifier);
        if (this.arrows > 0) this.dropItem(Items.ARROW, Math.min(MAX_ARROWS, this.arrows));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.arrows = compound.hasKey("PixsArrows") ? Math.max(0, Math.min(MAX_ARROWS, compound.getInteger("PixsArrows"))) : 5;
    }

    public int getArrowSupply() {
        return this.arrows;
    }
}
