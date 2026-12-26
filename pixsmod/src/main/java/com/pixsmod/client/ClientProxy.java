package com.pixsmod.client;

import com.pixsmod.CommonProxy;
import com.pixsmod.PixsMod;
import com.pixsmod.entity.*;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public final class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityLimitedSkeleton.class, manager ->
                new RenderBiped<EntityLimitedSkeleton>(manager, new ModelSkeleton(), 0.5F) {
                    @Override protected ResourceLocation getEntityTexture(EntityLimitedSkeleton entity) {
                        return texture("entity/limited_skeleton");
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityAncientSoldier.class, manager ->
                new RenderBiped<EntityAncientSoldier>(manager, new ModelZombie(), 0.5F) {
                    @Override protected ResourceLocation getEntityTexture(EntityAncientSoldier entity) {
                        return texture("entity/ancient_soldier");
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityMetalMan.class, manager ->
                new RenderBiped<EntityMetalMan>(manager, new ModelBiped(0.0F), 0.65F) {
                    @Override protected ResourceLocation getEntityTexture(EntityMetalMan entity) {
                        String[] variants = {"copper", "silver", "lead", "gold", "iron"};
                        return texture("entity/metal_man_" + variants[entity.getMetalVariant()]);
                    }
                    @Override protected void preRenderCallback(EntityMetalMan entity, float partialTickTime) {
                        GlStateManager.scale(1.15F, 1.32F, 1.15F);
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityHellDemon.class, manager ->
                new RenderBiped<EntityHellDemon>(manager, new ModelZombie(), 0.4F) {
                    @Override protected ResourceLocation getEntityTexture(EntityHellDemon entity) {
                        return texture("entity/hell_demon");
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityArrowStalker.class, manager ->
                new RenderLiving<EntityArrowStalker>(manager, new ModelArrowStalker(), 0.2F) {
                    @Override protected ResourceLocation getEntityTexture(EntityArrowStalker entity) {
                        return texture("entity/arrow_stalker");
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityLivingFire.class, manager ->
                new RenderBiped<EntityLivingFire>(manager, new ModelZombie(), 0.4F) {
                    @Override protected ResourceLocation getEntityTexture(EntityLivingFire entity) {
                        return texture("entity/living_fire");
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityPearler.class, manager ->
                new RenderBiped<EntityPearler>(manager, new ModelBiped(0.0F), 0.35F) {
                    @Override protected ResourceLocation getEntityTexture(EntityPearler entity) {
                        return texture("entity/pearler");
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityPrizeSlime.class, manager ->
                new RenderLiving<EntityPrizeSlime>(manager, new ModelSlime(16), 0.25F) {
                    @Override protected ResourceLocation getEntityTexture(EntityPrizeSlime entity) {
                        return texture("entity/prize_slime");
                    }
                    @Override protected void preRenderCallback(EntityPrizeSlime entity, float partialTickTime) {
                        float scale = Math.max(0.5F, entity.getSlimeSize() * 0.5F);
                        GlStateManager.scale(scale, scale, scale);
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(EntityColoredSilverfish.class, manager ->
                new RenderLiving<EntityColoredSilverfish>(manager, new ModelSilverfish(), 0.3F) {
                    @Override protected ResourceLocation getEntityTexture(EntityColoredSilverfish entity) {
                        return texture(entity.getVariant() == 1 ? "entity/red_fish" : "entity/brown_fish");
                    }
                });
    }

    private static ResourceLocation texture(String path) {
        return new ResourceLocation(PixsMod.MODID, "textures/" + path + ".png");
    }
}
