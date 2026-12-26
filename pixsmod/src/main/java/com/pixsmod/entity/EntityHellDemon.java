package com.pixsmod.entity;

import com.pixsmod.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A low-frequency Hell hunter. Its magic is deliberately telegraphed by pacing:
 * it disappears briefly, blocks a route, then eventually produces another fire entity.
 */
public final class EntityHellDemon extends EntityMob {
    public EntityHellDemon(World world) {
        super(world);
        this.setSize(0.72F, 2.05F);
        this.isImmuneToFire = true;
        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        this.enablePersistence();
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.08D, true));
        this.tasks.addTask(5, new EntityAIWander(this, 0.5D));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(44.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.30D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(9.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.65D);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && target instanceof EntityLivingBase) {
            ((EntityLivingBase) target).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 100, 0));
        }
        return hit;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote) return;

        int cycle = this.ticksExisted % 320;
        this.setInvisible(cycle < 55);

        EntityLivingBase target = this.getAttackTarget();
        if (target == null || !this.world.getGameRules().getBoolean("mobGriefing")) return;

        if (this.ticksExisted % 100 == 0) {
            obstructRoute((EntityPlayer) target);
        }
        if (this.ticksExisted % 600 == 0) {
            int nearbyFire = this.world.getEntitiesWithinAABB(EntityLivingFire.class,
                    this.getEntityBoundingBox().grow(28.0D)).size();
            if (nearbyFire < 2) {
                EntityLivingFire fire = new EntityLivingFire(this.world);
                fire.setLocationAndAngles(this.posX + 1.0D, this.posY, this.posZ + 1.0D,
                        this.rotationYaw, 0.0F);
                this.world.spawnEntity(fire);
            }
        }
    }

    private void obstructRoute(EntityPlayer player) {
        double radians = Math.toRadians(player.rotationYaw);
        double forwardX = -Math.sin(radians);
        double forwardZ = Math.cos(radians);
        int x = (int)Math.floor(player.posX + forwardX * 1.6D);
        int z = (int)Math.floor(player.posZ + forwardZ * 1.6D);
        BlockPos pos = new BlockPos(x, player.getPosition().getY(), z);
        if (!this.world.isBlockLoaded(pos) || !this.world.isAirBlock(pos) ||
                !this.world.isAirBlock(pos.up()) || !this.world.getBlockState(pos.down()).getMaterial().isSolid()) return;

        // Solid sulfur stone blocks the route; it is normal terrain and can be mined back out.
        this.world.setBlockState(pos, ModBlocks.SULFUR.getDefaultState(), 3);
    }
}
