package com.ntnewhorizons.primordium.entity;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

public class RenderThrownItem extends Render {

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partial) {
        ItemStack stack = ((EntityThrownItem) entity).getStack();
        if (stack == null) return;
        EntityItem item = new EntityItem(entity.worldObj, 0, 0, 0, stack);
        item.hoverStart = 0;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(entity.rotationYaw - 90, 0, 1, 0);
        GL11.glRotatef(entity.rotationPitch - 45, 0, 0, 1);
        GL11.glScalef(1.6F, 1.6F, 1.6F);
        RenderItem.renderInFrame = true;
        RenderManager.instance.renderEntityWithPosYaw(item, 0, -0.2, 0, 0, 0);
        RenderItem.renderInFrame = false;
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationItemsTexture;
    }
}
