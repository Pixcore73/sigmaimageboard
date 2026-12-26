package com.pixsmod.entity;

import com.pixsmod.PixsMod;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.EntityRegistry;

import java.util.Iterator;

/** Registers all custom entity IDs and replaces naturally spawned vanilla skeletons. */
public final class EntityRegistration {
    private EntityRegistration() { }

    public static void register() {
        register(1, "limited_skeleton", EntityLimitedSkeleton.class, 64, 3, true);
        register(2, "ancient_soldier", EntityAncientSoldier.class, 64, 3, true);
        register(3, "metal_man", EntityMetalMan.class, 80, 3, true);
        register(4, "arrow_stalker", EntityArrowStalker.class, 64, 3, true);
        register(5, "living_fire", EntityLivingFire.class, 64, 3, true);
        register(6, "pearler", EntityPearler.class, 64, 3, true);
        register(7, "prize_slime", EntityPrizeSlime.class, 64, 3, true);
        register(8, "colored_silverfish", EntityColoredSilverfish.class, 48, 3, true);
        register(9, "hell_demon", EntityHellDemon.class, 64, 3, true);

        net.minecraft.init.Biomes.HELL.getSpawnableList(EnumCreatureType.MONSTER)
                .add(new Biome.SpawnListEntry(EntityHellDemon.class, 7, 1, 2));

        for (Biome biome : Biome.REGISTRY) {
            if (biome == null) continue;
            java.util.List<Biome.SpawnListEntry> monsters =
                    biome.getSpawnableList(EnumCreatureType.MONSTER);
            for (int i = monsters.size() - 1; i >= 0; i--) {
                if (monsters.get(i).entityClass == EntitySkeleton.class) monsters.remove(i);
            }
            monsters.add(new Biome.SpawnListEntry(EntityLimitedSkeleton.class, 80, 1, 3));
            monsters.add(new Biome.SpawnListEntry(EntityAncientSoldier.class, 1, 1, 1));
            monsters.add(new Biome.SpawnListEntry(EntityColoredSilverfish.class, 3, 1, 2));
        }
    }

    private static void register(int id, String name, Class<? extends net.minecraft.entity.Entity> type,
                                  int trackingRange, int updateFrequency, boolean velocityUpdates) {
        EntityRegistry.registerModEntity(new ResourceLocation(PixsMod.MODID, name), type,
                name, id, PixsMod.instance, trackingRange, updateFrequency, velocityUpdates);
    }
}
