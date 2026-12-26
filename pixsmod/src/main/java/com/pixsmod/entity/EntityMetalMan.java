package com.pixsmod.entity;

import com.pixsmod.init.MetalItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import com.pixsmod.init.MetalItems;

/** Heavy, slow metal predator. Variant values: copper, silver, lead, gold, iron. */
public final class EntityMetalMan extends EntityMob {
    private static final DataParameter<Integer> VARIANT =
            EntityDataManager.createKey(EntityMetalMan.class, DataSerializers.VARINT);
    private BlockPos breakingPos = BlockPos.ORIGIN;
    private int breakTicks;

    public EntityMetalMan(World world) {
        super(world);
        this.setSize(1.15F, 2.75F);
        this.enablePersistence();
        this.setMetalVariant(this.rand.nextInt(5));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(VARIANT, 0);
    }

    public int getMetalVariant() {
        return this.dataManager.get(VARIANT);
    }

    public void setMetalVariant(int variant) {
        this.dataManager.set(VARIANT, Math.max(0, Math.min(4, variant)));
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 0.72D, true));
        this.tasks.addTask(7, new EntityAIWander(this, 0.55D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 18.0F));
        this.tasks.addTask(9, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(145.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.16D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(22.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(40.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && target instanceof EntityLivingBase) {
            ((EntityLivingBase) target).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 35, 1));
        }
        return hit;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.DROWN || source == DamageSource.IN_WALL || source == DamageSource.FALL) return false;
        // Conventional weapons are deliberately inefficient against a creature made of metal.
        if (source.getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) source.getTrueSource();
            ItemStack held = player.getHeldItemMainhand();
            boolean modTool = !held.isEmpty()
                    && held.getItem().getRegistryName() != null
                    && "pixsmod".equals(held.getItem().getRegistryName().getNamespace())
                    && (held.getItem() instanceof net.minecraft.item.ItemTool
                        || held.getItem() instanceof net.minecraft.item.ItemSword);
            if (!modTool) amount *= 0.35F;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
        // Metal Men do not take fall damage.
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.world.isRemote && this.ticksExisted % 10 == 0 && this.getAttackTarget() != null
                && this.world.getGameRules().getBoolean("mobGriefing")) {
            breakAhead();
        }
    }

    private void breakAhead() {
        EntityLivingBase target = this.getAttackTarget();
        int dx = MathHelper.floor(target.posX) - MathHelper.floor(this.posX);
        int dz = MathHelper.floor(target.posZ) - MathHelper.floor(this.posZ);
        if (Math.abs(dx) >= Math.abs(dz)) dz = 0; else dx = 0;
        dx = Integer.compare(dx, 0);
        dz = Integer.compare(dz, 0);
        BlockPos pos = new BlockPos(this.posX + dx, this.posY + 1.0D, this.posZ + dz);
        IBlockState state = this.world.getBlockState(pos);
        if (state.getMaterial() == Material.AIR || state.getBlock() == Blocks.BEDROCK) {
            breakTicks = 0;
            breakingPos = BlockPos.ORIGIN;
            return;
        }

        Material material = state.getMaterial();
        boolean stone = material == Material.ROCK;
        if (state.getBlock() instanceof com.pixsmod.blocks.BlockMineableBedrock) return;
        int variant = getMetalVariant();
        boolean canBreak = material == Material.WOOD || material == Material.GROUND ||
                material == Material.GRASS || material == Material.SAND || material == Material.CLAY;
        if (stone) canBreak = variant == 0 || variant == 1 || variant == 3 || variant == 4;
        if (state.getBlock() == Blocks.OBSIDIAN || state.getBlock() == Blocks.END_PORTAL_FRAME) canBreak = false;
        if (!canBreak) return;

        if (!pos.equals(breakingPos)) {
            breakingPos = pos;
            breakTicks = 0;
        }
        breakTicks += 10;
        int required = stone ? (variant == 1 ? 220 : 420) : material == Material.WOOD ? 70 : 20;
        if (breakTicks >= required) {
            this.world.destroyBlock(pos, true);
            breakingPos = BlockPos.ORIGIN;
            breakTicks = 0;
            if (stone && (variant == 0 || variant == 3 || variant == 4)) {
                this.attackEntityFrom(DamageSource.GENERIC, 2.0F);
            }
        }
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!this.world.isRemote) {
            Item[] tools = { MetalItems.COPPER_PICKAXE, MetalItems.SILVER_PICKAXE,
                    MetalItems.LEAD_PICKAXE, MetalItems.GOLD_PICKAXE, MetalItems.IRON_PICKAXE };
            if (this.rand.nextFloat() < 0.98F) {
                this.world.spawnEntity(new EntityItem(this.world, this.posX, this.posY, this.posZ,
                        new ItemStack(tools[getMetalVariant()])));
            }
            if (cause != null && (cause.isExplosion() || cause == DamageSource.LAVA)) {
                int chunks = 10 + this.rand.nextInt(11);
                for (int i = 0; i < chunks; i++) {
                    this.world.spawnEntity(new EntityItem(this.world, this.posX, this.posY + 0.25D, this.posZ,
                            new ItemStack(com.pixsmod.init.ModItems.IRON_CHUNK, 1)));
                }
            }
        }
        super.onDeath(cause);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("PixsMetalVariant", getMetalVariant());
        compound.setInteger("PixsBreakTicks", breakTicks);
        compound.setLong("PixsBreakPos", breakingPos.toLong());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setMetalVariant(compound.getInteger("PixsMetalVariant"));
        breakTicks = compound.getInteger("PixsBreakTicks");
        breakingPos = BlockPos.fromLong(compound.getLong("PixsBreakPos"));
    }
}
