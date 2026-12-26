package com.pixsmod.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;

/** Small red/brown silverfish strains that are a little more rewarding to kill. */
public final class EntityColoredSilverfish extends EntitySilverfish {
    private static final DataParameter<Integer> VARIANT =
            EntityDataManager.createKey(EntityColoredSilverfish.class, DataSerializers.VARINT);

    public EntityColoredSilverfish(World world) {
        super(world);
        this.setVariant(this.rand.nextBoolean() ? 1 : 2);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(VARIANT, 1);
    }

    public void setVariant(int value) {
        this.dataManager.set(VARIANT, value == 1 ? 1 : 2);
    }

    public int getVariant() {
        return this.dataManager.get(VARIANT);
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 7;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0D);
    }
}
