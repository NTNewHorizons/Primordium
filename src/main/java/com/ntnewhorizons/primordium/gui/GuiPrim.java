package com.ntnewhorizons.primordium.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

/** Draws the panel and the slots itself, so a new machine needs no texture */
public abstract class GuiPrim extends GuiContainer {

    protected static final int TEXT = 0x404040;

    public GuiPrim(ContainerPrim container) {
        super(container);
    }

    protected static String tr(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    protected void title(String text) {
        fontRendererObj.drawString(text, (xSize - fontRendererObj.getStringWidth(text)) / 2, 6, TEXT);
    }

    protected void button(int id) {
        mc.playerController.sendEnchantPacket(inventorySlots.windowId, id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
        GL11.glColor4f(1, 1, 1, 1);
        bevel(guiLeft, guiTop, xSize, ySize, 0xFFC6C6C6, 0xFFFFFFFF, 0xFF555555);
        for (Object o : inventorySlots.inventorySlots) {
            Slot slot = (Slot) o;
            slot(guiLeft + slot.xDisplayPosition, guiTop + slot.yDisplayPosition);
        }
        drawMachine(guiLeft, guiTop, mouseX, mouseY);
        GL11.glColor4f(1, 1, 1, 1);
    }

    protected abstract void drawMachine(int x, int y, int mouseX, int mouseY);

    protected static void slot(int x, int y) {
        bevel(x - 1, y - 1, 18, 18, 0xFF8B8B8B, 0xFF373737, 0xFFFFFFFF);
    }

    protected static void bevel(int x, int y, int w, int h, int fill, int light, int dark) {
        drawRect(x, y, x + w, y + h, fill);
        drawRect(x, y, x + w, y + 1, light);
        drawRect(x, y, x + 1, y + h, light);
        drawRect(x, y + h - 1, x + w, y + h, dark);
        drawRect(x + w - 1, y, x + w, y + h, dark);
    }

    protected static void bar(int x, int y, int w, int h, float part, int color) {
        bevel(x, y, w, h, 0xFF3A3A3A, 0xFF373737, 0xFFFFFFFF);
        int filled = Math.round((h - 2) * Math.max(0, Math.min(1, part)));
        drawRect(x + 1, y + h - 1 - filled, x + w - 1, y + h - 1, color);
    }

    protected boolean inside(int x, int y, int w, int h, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
