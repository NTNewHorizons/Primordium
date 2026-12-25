package com.ntnewhorizons.primordium.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.recipe.Knapping;

public class GuiKnapping extends GuiPrim {

    private static final int EDGE = 12;
    private static final int SIZE = 16;
    private final ContainerKnapping container;
    private int lastClicked = -1;

    public GuiKnapping(ContainerKnapping container) {
        super(container, "knapping");
        this.container = container;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(tr("gui.primordium.knapping." + container.material.texture), 8, 94, TEXT);
    }

    @Override
    protected void drawMachine(int x, int y, int mouseX, int mouseY) {
        drawPieces(container.material, container.pieces, x + EDGE, y + EDGE);
        int piece = at(mouseX, mouseY);
        if (piece < 0 || (container.pieces & 1 << piece) == 0) return;
        int px = x + EDGE + piece % 5 * SIZE;
        int py = y + EDGE + piece / 5 * SIZE;
        drawRect(px, py, px + SIZE, py + SIZE, 0x40FFFFFF);
    }

    /** The sheet with some pieces gone, the recipe book draws it too */
    public static void drawPieces(Knapping.Material material, int pieces, int x, int y) {
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        for (int pass = 0; pass < (material.hasFloor ? 2 : 1); pass++) {
            String name = material.texture + (pass == 1 ? "_off" : "");
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(new ResourceLocation(Primordium.MODID, "textures/gui/knapping/" + name + ".png"));
            for (int i = 0; i < 25; i++) if ((pieces >> i & 1) != pass)
                Gui.func_146110_a(x + i % 5 * SIZE, y + i / 5 * SIZE, 0, 0, SIZE, SIZE, SIZE, SIZE);
        }
    }

    private int at(int mouseX, int mouseY) {
        if (!over(EDGE, EDGE, SIZE * 5, SIZE * 5, mouseX, mouseY)) return -1;
        return (mouseY - guiTop - EDGE) / SIZE * 5 + (mouseX - guiLeft - EDGE) / SIZE;
    }

    private void knap(int mouseX, int mouseY) {
        int piece = at(mouseX, mouseY);
        if (piece < 0 || piece == lastClicked || (container.pieces & 1 << piece) == 0) return;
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
