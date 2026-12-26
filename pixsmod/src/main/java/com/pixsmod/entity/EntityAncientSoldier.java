package com.pixsmod.entity;

import com.pixsmod.init.MetalItems;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Rare, well-armoured remnant of an earlier age. */
public final class EntityAncientSoldier extends EntityZombie {
    public EntityAncientSoldier(World world) {
        super(world);
        this.setCanPickUpLoot(false);
        this.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(MetalItems.RUSTED_IRON_HELMET));
        this.setItemStackToSlot(EntityEquipmentSlot.CHEST, new ItemStack(MetalItems.RUSTED_IRON_CHESTPLATE));
        this.setItemStackToSlot(EntityEquipmentSlot.LEGS, new ItemStack(MetalItems.RUSTED_IRON_LEGGINGS));
        this.setItemStackToSlot(EntityEquipmentSlot.FEET, new ItemStack(MetalItems.RUSTED_IRON_BOOTS));
        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(MetalItems.RUSTED_IRON_SWORD));
        this.enablePersistence();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.MAX_HEALTH).setBaseValue(32.0D);
        this.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D);
    }

    @Override
    public boolean attackEntityAsMob(net.minecraft.entity.Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && target instanceof EntityLivingBase) {
            ((EntityLivingBase) target).setFire(0);
        }
        return hit;
    }
}
