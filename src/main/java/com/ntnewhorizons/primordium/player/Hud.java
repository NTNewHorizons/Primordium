package com.ntnewhorizons.primordium.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.net.Net;
import com.ntnewhorizons.primordium.net.PacketPlace;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

public class Hud {

    public static float water = PrimPlayer.MAX;
    public static int drunk;
    public static byte[] soil = { -1, -1, -1, -1 };

    private static final ResourceLocation ICONS = new ResourceLocation(Primordium.MODID, "textures/gui/icons.png");
    private final KeyBinding place = new KeyBinding("key.primordium.place", Keyboard.KEY_V, "itemGroup.primordium");

    public Hud() {
        ClientRegistry.registerKeyBinding(place);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        if (!place.isPressed() || hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        Net.WRAPPER.sendToServer(new PacketPlace(hit.blockX, hit.blockY, hit.blockZ));
    }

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

    @SubscribeEvent
    public void onText(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || soil[0] < 0) return;
        ScaledResolution res = event.resolution;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int x = res.getScaledWidth() / 2 + 10;
        int y = res.getScaledHeight() / 2 + 6;
        int[] colors = { 0xFF60C060, 0xFFE07040, 0xFFB070E0 };
        for (int i = 0; i < 3; i++) {
            Gui.drawRect(x, y + i * 7, x + 52, y + i * 7 + 5, 0xA0000000);
            Gui.drawRect(x + 1, y + i * 7 + 1, x + 1 + soil[i] / 2, y + i * 7 + 4, colors[i]);
            font.drawStringWithShadow("NPK".substring(i, i + 1), x + 55, y + i * 7 - 1, colors[i] & 0xFFFFFF);
        }
        if (soil[3] >= 0) font.drawStringWithShadow(
            StatCollector.translateToLocalFormatted("gui.primordium.growth", soil[3]),
            x,
            y + 22,
            0xFFFFFF);
        GL11.glColor4f(1, 1, 1, 1);
    }
}
