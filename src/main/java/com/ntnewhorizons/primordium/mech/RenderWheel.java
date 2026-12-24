package com.ntnewhorizons.primordium.mech;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** TerraFirmaCraft+'s twelve paddles, or four sails, turning with the power */
public class RenderWheel extends TileEntitySpecialRenderer {

    private static final ResourceLocation WOOD = new ResourceLocation("primordium", "textures/blocks/planks.png");
    private static final ResourceLocation SAIL = new ResourceLocation("primordium", "textures/blocks/sail.png");

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileWheel wheel = (TileWheel) te;
        float angle = (te.getWorldObj()
            .getTotalWorldTime() % 7200 + partial) * wheel.getPower() * 0.5F;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
        if (te.getBlockMetadata() >= 4) GL11.glRotatef(90, 0, 1, 0);
        GL11.glTranslatef(
            0,
            0,
            wheel.wind ? te.getBlockMetadata() == 2 || te.getBlockMetadata() == 4 ? -0.6F : 0.6F : 0);
        GL11.glRotatef(angle, 0, 0, 1);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        int count = wheel.wind ? 4 : 12;
        for (int i = 0; i < count; i++) {
            GL11.glRotatef(360F / count, 0, 0, 1);
            bindTexture(WOOD);
            if (wheel.wind) {
                quad(-0.06F, 0, 0.06F, 2.4F, 0.01F, false);
                bindTexture(SAIL);
                quad(0.06F, 0.5F, 0.7F, 2.3F, 0, false);
            } else {
                quad(-0.04F, 0.1F, 0.04F, 1.9F, -0.25F, false);
                quad(-0.04F, 0.1F, 0.04F, 1.9F, 0.25F, false);
                quad(-0.25F, 1.05F, 0.25F, 1.75F, 0, true);
            }
        }
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    private static void quad(float x1, float y1, float x2, float y2, float z, boolean across) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(across ? z : x1, y1, across ? x1 : z, 0, 0);
        t.addVertexWithUV(across ? z : x2, y1, across ? x2 : z, x2 - x1, 0);
        t.addVertexWithUV(across ? z : x2, y2, across ? x2 : z, x2 - x1, y2 - y1);
        t.addVertexWithUV(across ? z : x1, y2, across ? x1 : z, 0, y2 - y1);
        t.draw();
    }
}
