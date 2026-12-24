package com.ntnewhorizons.primordium.tile.render;

import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.tile.IShowItems;

public class RenderItems extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        ItemStack[] shown = ((IShowItems) tile).getShown();
        for (int i = 0; i < shown.length; i++) {
            if (shown[i] == null) continue;
            float[] place = ((IShowItems) tile).getPlace(i);
            ItemStack stack = shown[i].copy();
            stack.stackSize = 1;
            EntityItem entity = new EntityItem(tile.getWorldObj(), 0, 0, 0, stack);
            entity.hoverStart = 0;
            GL11.glPushMatrix();
            GL11.glTranslatef((float) x + place[0], (float) y + place[1], (float) z + place[2]);
            GL11.glRotatef(place[3], 0, 1, 0);
            if (place[4] == 1) {
                GL11.glRotatef(90, 1, 0, 0);
                GL11.glTranslatef(0, -0.2F, 0);
            }
            GL11.glScalef(place[5], place[5], place[5]);
            RenderItem.renderInFrame = true;
            RenderManager.instance.renderEntityWithPosYaw(entity, 0, 0, 0, 0, 0);
            RenderItem.renderInFrame = false;
            GL11.glPopMatrix();
        }
    }
}
