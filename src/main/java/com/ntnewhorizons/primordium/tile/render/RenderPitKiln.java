package com.ntnewhorizons.primordium.tile.render;

import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.tile.TilePitKiln;

public class RenderPitKiln extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        TilePitKiln kiln = (TilePitKiln) tile;
        if (kiln.getBlockMetadata() > 0) return;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = kiln.getStackInSlot(i);
            if (stack == null) continue;
            EntityItem entity = new EntityItem(tile.getWorldObj(), 0, 0, 0, stack);
            entity.hoverStart = 0;
            GL11.glPushMatrix();
            GL11.glTranslated(x + 0.25 + (i & 1) * 0.5, y + 0.09, z + 0.12 + (i >> 1) * 0.5);
            GL11.glRotatef(90, 1, 0, 0);
            GL11.glScalef(0.9F, 0.9F, 0.9F);
            RenderItem.renderInFrame = true;
            RenderManager.instance.renderEntityWithPosYaw(entity, 0, 0, 0, 0, 0);
            RenderItem.renderInFrame = false;
            GL11.glPopMatrix();
        }
    }
}
