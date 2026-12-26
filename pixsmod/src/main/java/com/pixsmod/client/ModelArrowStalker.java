package com.pixsmod.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public final class ModelArrowStalker extends ModelBase {
    private final ModelRenderer shaft;
    private final ModelRenderer head;
    private final ModelRenderer tailLeft;
    private final ModelRenderer tailRight;

    public ModelArrowStalker() {
        textureWidth = 32;
        textureHeight = 16;
        shaft = new ModelRenderer(this, 0, 0);
        shaft.addBox(-1.0F, -1.0F, -6.0F, 2, 2, 12);
        head = new ModelRenderer(this, 0, 5);
        head.addBox(-2.0F, -2.0F, -10.0F, 4, 4, 4);
        tailLeft = new ModelRenderer(this, 16, 0);
        tailLeft.addBox(-4.0F, -0.5F, 3.0F, 4, 1, 4);
        tailRight = new ModelRenderer(this, 16, 5);
        tailRight.addBox(0.0F, -0.5F, 3.0F, 4, 1, 4);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        shaft.render(scale);
        head.render(scale);
        tailLeft.render(scale);
        tailRight.render(scale);
    }
}
