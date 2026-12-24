package com.ntnewhorizons.primordium.gui;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.recipe.Knapping;

public class GuiKnapping extends GuiPrim {

    private static final int LEFT = 16;
    private static final int TOP = 17;
    private static final int SIZE = 16;

    private final ContainerKnapping container;
    private int lastClicked = -1;

    public GuiKnapping(ContainerKnapping container) {
        super(container);
        this.container = container;
        ySize = 184;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        title(tr("gui.primordium.knapping." + container.material.texture));
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        bevel(x + LEFT - 1, y + TOP - 1, SIZE * 5 + 2, SIZE * 5 + 2, 0xFF8B8B8B, 0xFF373737, 0xFFFFFFFF);
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        IIcon icon = getIcon(container.material);
        for (int i = 0; i < 25; i++) {
            if ((container.pieces & 1 << i) == 0) continue;
            int px = x + LEFT + i % 5 * SIZE;
            int py = y + TOP + i / 5 * SIZE;
            GL11.glColor4f(1, 1, 1, 1);
            drawTexturedModelRectFromIcon(px, py, icon, SIZE, SIZE);
        }
        for (int i = 0; i < 25; i++) {
            if ((container.pieces & 1 << i) == 0) continue;
            int px = x + LEFT + i % 5 * SIZE;
            int py = y + TOP + i / 5 * SIZE;
            drawRect(px, py, px + SIZE, py + 1, 0x50FFFFFF);
            drawRect(px, py, px + 1, py + SIZE, 0x50FFFFFF);
            drawRect(px, py + SIZE - 1, px + SIZE, py + SIZE, 0x60000000);
            drawRect(px + SIZE - 1, py, px + SIZE, py + SIZE, 0x60000000);
            if (inside(px, py, SIZE, SIZE, mouseX, mouseY)) drawRect(px, py, px + SIZE, py + SIZE, 0x40FFFFFF);
        }
    }

    public static IIcon getIcon(Knapping.Material material) {
        switch (material) {
            case ROCK:
                return Blocks.stone.getIcon(0, 0);
            case CLAY:
                return Blocks.clay.getIcon(0, 0);
            case FIRE_CLAY:
                return Blocks.hardened_clay.getIcon(0, 0);
            case LEATHER:
                return Blocks.wool.getIcon(0, 12);
            default:
                return com.ntnewhorizons.primordium.block.PBlocks.thatch.getIcon(0, 0);
        }
    }

    private void knap(int mouseX, int mouseY) {
        int col = (mouseX - guiLeft - LEFT) / SIZE;
        int row = (mouseY - guiTop - TOP) / SIZE;
        if (mouseX < guiLeft + LEFT || mouseY < guiTop + TOP || col >= 5 || row >= 5) return;
        int piece = row * 5 + col;
        if (piece == lastClicked || (container.pieces & 1 << piece) == 0) return;
        lastClicked = piece;
        button(piece);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        lastClicked = -1;
        knap(mouseX, mouseY);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        super.mouseClickMove(mouseX, mouseY, button, time);
        knap(mouseX, mouseY);
    }
}
