package com.pixsmod.world;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;

/** Persistent, per-save state for the Earth/Hell breach and staged invasion. */
public final class InvasionData extends WorldSavedData {
    public static final String DATA_NAME = "pixsmod_invasion_state";
    private boolean hellConnected;
    private long connectedAt = -1L;
    private int villagersKilled;
    private long nextPrizeAt = 7200000L;

    public InvasionData() {
        super(DATA_NAME);
    }

    public InvasionData(String name) {
        super(name);
    }

    public static InvasionData get(World world) {
        World overworld = world.provider.getDimension() == 0
                ? world : world.getMinecraftServer().getWorld(0);
        MapStorage storage = overworld.getMapStorage();
        InvasionData data = (InvasionData) storage.getOrLoadData(InvasionData.class, DATA_NAME);
        if (data == null) {
            data = new InvasionData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        hellConnected = compound.getBoolean("HellConnected");
        connectedAt = compound.getLong("ConnectedAt");
        villagersKilled = Math.max(0, compound.getInteger("VillagersKilled"));
        nextPrizeAt = Math.max(7200000L, compound.getLong("NextPrizeAt"));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setBoolean("HellConnected", hellConnected);
        compound.setLong("ConnectedAt", connectedAt);
        compound.setInteger("VillagersKilled", villagersKilled);
        compound.setLong("NextPrizeAt", nextPrizeAt);
        return compound;
    }

    public void connectHell(long worldTime) {
        if (!hellConnected) {
            hellConnected = true;
            connectedAt = worldTime;
            nextPrizeAt = worldTime + 7200000L;
            markDirty();
        }
    }

    public boolean isHellConnected() {
        return hellConnected;
    }

    public int getInvasionStage(long worldTime) {
        if (!hellConnected) return 0;
        long days = Math.max(0L, worldTime - connectedAt) / 24000L;
        return (int) Math.min(4L, days + 1L);
    }

    public void recordVillagerKill() {
        villagersKilled++;
        markDirty();
    }

    public int getVillagersKilled() {
        return villagersKilled;
    }

    /** One additional 0.1% reduction per ten deaths, capped at a meaningful 50% reduction. */
    public float getDemonSpawnMultiplier() {
        int steps = villagersKilled / 10;
        return Math.max(0.50F, 1.0F - steps * 0.001F);
    }

    public long getNextPrizeAt() {
        return nextPrizeAt;
    }

    public void setNextPrizeAt(long value) {
        nextPrizeAt = value;
        markDirty();
    }
}
