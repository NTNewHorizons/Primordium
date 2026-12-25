package com.ntnewhorizons.primordium.gui;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.tile.TileBarrel;
import com.ntnewhorizons.primordium.tile.TileBlastFurnace;
import com.ntnewhorizons.primordium.tile.TileCrucible;
import com.ntnewhorizons.primordium.tile.TileMachine;
import com.ntnewhorizons.primordium.tile.TileQuern;

/** Quern and sluice as they are, the rest have more to show */
public class GuiMachine extends GuiPrim {

    protected final TileMachine tile;

    public GuiMachine(ContainerMachine container, String texture) {
        super(container, texture);
        this.tile = container.tile;
    }

    public static GuiMachine of(ContainerMachine container) {
        if (container.tile instanceof TileBarrel) return new Barrel(container);
        if (container.tile instanceof TileCrucible) return new Crucible(container);
        if (container.tile instanceof TileBlastFurnace) return new BlastFurnace(container);
        return new GuiMachine(container, container.tile instanceof TileQuern ? "quern" : "sluice");
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        if (tile instanceof TileQuern) {
            fontRendererObj.drawString(tr(tile.getInventoryName()), 8, 6, TEXT);
            centered(tr("gui.primordium.quern"), 88, 71, TEXT);
            return;
        }
        labels(tr(tile.getInventoryName()));
        if (tile.fields[0] > 0) centered(tile.fields[0] + "%", 74, 53, TEXT);
    }

    private static class Barrel extends GuiMachine {

        Barrel(ContainerMachine container) {
            super(container, "barrel");
        }

        private boolean isSealed() {
            return tile.fields[2] == 1;
        }

        @Override
        protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
            labels(tr(tile.getInventoryName()));
            Liquid liquid = Liquid.of(tile.fields[0]);
            String state = tr("gui.primordium.sealed") + (tile.fields[3] < 0 ? "" : " " + tile.fields[3] + "%");
            if (isSealed()) centered(state, 112, 61, TEXT);
            if (over(7, 19, 18, 52, mouseX, mouseY)) tip(
                liquid == null ? tr("tip.primordium.empty")
                    : liquid.getName() + " " + tile.fields[1] + " mB\n" + tr("gui.primordium.pour_out"),
                mouseX,
                mouseY);
            if (over(123, 35, 20, 20, mouseX, mouseY))
                tip(tr(isSealed() ? "button.primordium.unseal" : "button.primordium.seal"), mouseX, mouseY);
        }

        @Override
        protected void drawMachine(int x, int y, int mouseX, int mouseY) {
            Liquid liquid = Liquid.of(tile.fields[0]);
            float part = tile.fields[1] / (float) TileBarrel.MAX;
            if (liquid != null) fill(x + 8, y + 20, 16, 50, part, liquid);
            drawTexturedModalRect(x + 7, y + 19, 176, 0, 18, 52);
            drawTexturedModalRect(x + 123, y + 35, 236, isSealed() ? 0 : 20, 20, 20);
        }

        @Override
        protected void mouseClicked(int mouseX, int mouseY, int button) {
            super.mouseClicked(mouseX, mouseY, button);
            if (over(123, 35, 20, 20, mouseX, mouseY)) button(0);
            if (isShiftKeyDown() && over(7, 19, 18, 52, mouseX, mouseY)) button(1);
        }
    }

    private static class Crucible extends GuiMachine {

        private static final ResourceLocation PLATES = new ResourceLocation(Primordium.MODID, "textures/gui/anvil.png");
        private static final int BOTTOM = 131;
        private static final int SHOWN = 3;
        private static final int CHANNEL_Y = 80;
        private static final int EMPTY_Y = 117;
        private int first;

        Crucible(ContainerMachine container) {
            super(container, "crucible");
        }

        private Map<Metal, Integer> parts() {
            Map<Metal, Integer> parts = new EnumMap<>(Metal.class);
            for (Metal metal : Metal.values()) {
                int units = tile.fields[2 + metal.ordinal()];
                if (units > 0) parts.put(metal, units);
            }
            return parts;
        }

        private static int total(Map<Metal, Integer> parts) {
            int total = 0;
            for (int part : parts.values()) total += part;
            return total;
        }

        @Override
        protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
            Map<Metal, Integer> parts = parts();
            if (parts.isEmpty()) fontRendererObj.drawString(tr(tile.getInventoryName()), 10, 11, TEXT);
            else drawParts(parts, total(parts), Metal.mix(parts));
            icon(new ItemStack(PBlocks.channel), 152, CHANNEL_Y + 1);
            icon(new ItemStack(Items.bucket), 152, EMPTY_Y + 1);
            temperatureTip(7, BOTTOM, tile.fields[0], mouseX, mouseY);
            if (over(151, CHANNEL_Y, 18, 18, mouseX, mouseY)) tip(
                tr(tile.fields[1] == 1 ? "button.primordium.channel_on" : "button.primordium.channel_off"),
                mouseX,
                mouseY);
            if (over(151, EMPTY_Y, 18, 18, mouseX, mouseY)) tip(tr("button.primordium.empty"), mouseX, mouseY);
        }

        private void drawParts(Map<Metal, Integer> parts, int total, Metal mix) {
            String title = mix == null ? tr("gui.primordium.wrong_mix")
                : tr("gui.primordium.units", mix.getName(), total);
            fontRendererObj.drawString(title, 10, 11, mix == null ? WRONG : 0);
            first = Math.max(0, Math.min(first, parts.size() - SHOWN));
            int row = -first;
            for (Map.Entry<Metal, Integer> part : parts.entrySet()) {
                int y = 26 + row * 16;
                if (row >= 0 && row < SHOWN) {
                    String name = part.getKey()
                        .getName();
                    String share = String.format("%d (%.1f%%)", part.getValue(), part.getValue() * 100F / total);
                    fontRendererObj.drawString(name, 10, y, TEXT);
                    fontRendererObj.drawString(share, 146 - fontRendererObj.getStringWidth(share), y, TEXT);
                }
                row++;
            }
        }

        @Override
        protected void drawMachine(int x, int y, int mouseX, int mouseY) {
            Map<Metal, Integer> parts = parts();
            pointer(x + 7, y + BOTTOM, tile.fields[0]);
            int scroll = parts.size() <= SHOWN ? 0 : 49 * first / (parts.size() - SHOWN);
            drawTexturedModalRect(x + 154, y + 11 + scroll, 176, 7, 12, 15);
            Metal metal = Metal.mix(parts);
            float part = total(parts) / (float) TileCrucible.MAX;
            int color = metal == null ? 0x909090 : metal.color;
            if (part > 0) fill(x + 97, y + 93, 36, 31, part, Blocks.lava.getIcon(1, 0), color);
            mc.getTextureManager()
                .bindTexture(PLATES);
            drawTexturedModalRect(x + 151, y + CHANNEL_Y, 218, tile.fields[1] == 1 ? 0 : 18, 18, 18);
            drawTexturedModalRect(x + 151, y + EMPTY_Y, 218, 0, 18, 18);
        }

        @Override
        public void handleMouseInput() {
            super.handleMouseInput();
            first -= Integer.signum(Mouse.getEventDWheel());
        }

        @Override
        protected void mouseClicked(int mouseX, int mouseY, int button) {
            super.mouseClicked(mouseX, mouseY, button);
            if (over(151, CHANNEL_Y, 18, 18, mouseX, mouseY)) button(0);
            if (isShiftKeyDown() && over(151, EMPTY_Y, 18, 18, mouseX, mouseY)) button(1);
        }
    }

    private static class BlastFurnace extends GuiMachine {

        private static final int BOTTOM = 76;

        BlastFurnace(ContainerMachine container) {
            super(container, "blast_furnace");
        }

        private String getProblem() {
            if (tile.fields[1] == 0) return tr("gui.primordium.no_chimney");
            if (tile.fields[4] < 0) return tr("gui.primordium.no_crucible");
            return tile.fields[5] == 1 && tile.fields[3] == 0 ? tr("gui.primordium.no_air") : null;
        }

        @Override
        protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
            labels(tr(tile.getInventoryName()));
            if (getProblem() != null) centered(getProblem(), 90, 38, WRONG);
            temperatureTip(8, BOTTOM, tile.fields[0], mouseX, mouseY);
            if (over(124, 22, 10, 66, mouseX, mouseY)) tip(tile.fields[2] + "%", mouseX, mouseY);
            if (over(70, 54, 36, 31, mouseX, mouseY) && tile.fields[4] > 0)
                tip(tr("gui.primordium.units", Metal.PIG_IRON.getName(), tile.fields[4]), mouseX, mouseY);
        }

        @Override
        protected void drawMachine(int x, int y, int mouseX, int mouseY) {
            pointer(x + 8, y + BOTTOM, tile.fields[0]);
            if (tile.fields[1] > 0) {
                int height = 64 * tile.fields[2] / 100;
                drawTexturedModalRect(x + 124, y + 22, 236, 0, 10, 66);
                drawTexturedModalRect(x + 124, y + 87 - height, 206, 1, 10, height);
            }
            float part = tile.fields[4] / (float) TileCrucible.MAX;
            if (part > 0) fill(x + 70, y + 53, 36, 31, part, Blocks.lava.getIcon(1, 0), Metal.PIG_IRON.color);
        }
    }
}
