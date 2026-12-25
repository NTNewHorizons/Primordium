package com.ntnewhorizons.primordium.gui;

import java.util.Arrays;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.heat.ItemHeat;

/** Windows with TFC Modern's textures. Every one keeps its extra pictures right of and below the window. */
public abstract class GuiPrim extends GuiContainer {

    protected static final int TEXT = 0x404040;
    protected static final int WRONG = 0xAA0000;
    private static final int TOP_TEMP = 1600;
    private static final int SCALE = 51;

    protected final ResourceLocation texture;

    public GuiPrim(ContainerPrim container, String texture) {
        super(container);
        this.texture = new ResourceLocation(Primordium.MODID, "textures/gui/" + texture + ".png");
        ySize = ((Slot) container.inventorySlots.get(container.own)).yDisplayPosition + 82;
    }

    protected static String tr(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    protected void labels(String title) {
        fontRendererObj.drawString(title, 8, 6, TEXT);
        fontRendererObj.drawString(tr("container.inventory"), 8, ySize - 94, TEXT);
    }

    protected void centered(String text, int x, int y, int color) {
        fontRendererObj.drawString(text, x - fontRendererObj.getStringWidth(text) / 2, y, color);
    }

    protected void button(int id) {
        mc.playerController.sendEnchantPacket(inventorySlots.windowId, id);
    }

    protected void bind() {
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager()
            .bindTexture(texture);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
        bind();
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        drawMachine(guiLeft, guiTop, mouseX, mouseY);
        GL11.glColor4f(1, 1, 1, 1);
    }

    protected void drawMachine(int x, int y, int mouseX, int mouseY) {}

    protected void icon(ItemStack stack, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, x, y);
        itemRender.renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    /** The arrow next to a thermometer whose scale starts at this height */
    protected void pointer(int x, int y, float temp) {
        if (temp > 0) drawTexturedModalRect(x, y - Math.min(SCALE, (int) (temp * SCALE / TOP_TEMP) + 1), 176, 0, 15, 5);
    }

    protected void temperatureTip(int x, int y, float temp, int mouseX, int mouseY) {
        if (over(x, y - SCALE, 15, SCALE, mouseX, mouseY))
            tip(temp <= 0 ? "0 C" : ItemHeat.describe(temp), mouseX, mouseY);
    }

    /** Water has its own picture, everything else is a plain surface in the liquid's colour */
    protected void fill(int x, int y, int w, int h, float part, Liquid liquid) {
        boolean water = liquid == Liquid.WATER || liquid == Liquid.SALT_WATER;
        fill(
            x,
            y,
            w,
            h,
            part,
            (water ? Blocks.water : Blocks.snow).getIcon(1, 0),
            water ? Blocks.water.getBlockColor() : liquid.color);
    }

    /** Fills the area from the bottom up with a picture from the block texture */
    protected void fill(int x, int y, int w, int h, float part, IIcon icon, int color) {
        int height = Math.round(h * Math.min(1, part));
        if (part > 0 && height == 0) height = 1;
        mc.getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setColorOpaque_I(color);
        for (int up = 0; up < height; up += 16) for (int across = 0; across < w; across += 16) {
            int tw = Math.min(16, w - across);
            int th = Math.min(16, height - up);
            double left = x + across;
            double bottom = y + h - up;
            t.addVertexWithUV(left, bottom, zLevel, icon.getMinU(), icon.getInterpolatedV(th));
            t.addVertexWithUV(left + tw, bottom, zLevel, icon.getInterpolatedU(tw), icon.getInterpolatedV(th));
            t.addVertexWithUV(left + tw, bottom - th, zLevel, icon.getInterpolatedU(tw), icon.getMinV());
            t.addVertexWithUV(left, bottom - th, zLevel, icon.getMinU(), icon.getMinV());
        }
        t.draw();
        bind();
    }

    protected void tip(String text, int mouseX, int mouseY) {
        drawHoveringText(Arrays.asList(text.split("\n")), mouseX - guiLeft, mouseY - guiTop, fontRendererObj);
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    /** Is the mouse over this part of the window */
    protected boolean over(int x, int y, int w, int h, int mouseX, int mouseY) {
        int mx = mouseX - guiLeft;
        int my = mouseY - guiTop;
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
