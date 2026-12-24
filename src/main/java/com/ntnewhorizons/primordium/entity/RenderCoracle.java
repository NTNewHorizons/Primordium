package com.ntnewhorizons.primordium.entity;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** TerraFirmaCraft+'s bowl of eight-sided rings */
public class RenderCoracle extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation("primordium", "textures/entity/coracle.png");
    private static final float[] HEIGHTS = { 13, 13, 12, 11, 9, 5, 0 };
    private static final float[] WIDTHS = { 2, 5, 9, 11, 13, 14, 15 };
    private static final int SIDES = 8;

    public RenderCoracle() {
        shadowSize = 0.5F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partial) {
        GL11.glPushMatrix();
        GL11.glTranslated(x, y - 0.1, z);
        GL11.glRotatef(180 - yaw, 0, 1, 0);
        bindEntityTexture(entity);
        GL11.glDisable(GL11.GL_CULL_FACE);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setNormal(0, 1, 0);
        for (int ring = 0; ring < HEIGHTS.length - 1; ring++) for (int side = 0; side < SIDES; side++) {
            corner(t, ring, side, side);
            corner(t, ring, side + 1, side);
            corner(t, ring + 1, side + 1, side);
            corner(t, ring + 1, side, side);
        }
        t.draw();
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private static void corner(Tessellator t, int ring, int side, int face) {
        double angle = (side + 0.5) * Math.PI * 2 / SIDES;
        double radius = WIDTHS[ring] / 20;
        t.addVertexWithUV(
            Math.cos(angle) * radius,
            (13 - HEIGHTS[ring]) / 20,
            Math.sin(angle) * radius,
            (side - face) * 0.25,
            ring / 6D);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
