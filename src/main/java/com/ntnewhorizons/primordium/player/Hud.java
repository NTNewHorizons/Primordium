package com.ntnewhorizons.primordium.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class Hud {

    public static float water = PrimPlayer.MAX;

    private static final ResourceLocation ICONS = new ResourceLocation(Primordium.MODID, "textures/gui/icons.png");

    /** One row above the food bar, everything on that side moves up */
    @SubscribeEvent
    public void onBar(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.AIR || !Config.thirst) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!mc.playerController.gameIsSurvivalOrAdventure()) return;
        mc.getTextureManager()
            .bindTexture(ICONS);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
        int left = event.resolution.getScaledWidth() / 2 + 1;
        int top = event.resolution.getScaledHeight() - GuiIngameForge.right_height + 4;
        mc.ingameGUI.drawTexturedModalRect(left, top, 90, 20, 90, 5);
        mc.ingameGUI.drawTexturedModalRect(left, top, 90, 25, (int) (90 * Math.min(1, water / PrimPlayer.MAX)), 5);
        GuiIngameForge.right_height += 7;
        mc.getTextureManager()
            .bindTexture(Gui.icons);
    }
}
