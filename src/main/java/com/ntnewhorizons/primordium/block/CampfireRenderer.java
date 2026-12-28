package com.ntnewhorizons.primordium.block;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.ntnewhorizons.primordium.tile.TileCampfire;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The stones, the logs as far as they have burned, and what stands over them */
@SideOnly(Side.CLIENT)
public class CampfireRenderer implements ISimpleBlockRenderingHandler {

    private static final String[] STAGES = { "log_fresh", "log_dried", "log_red", "log_white", "log_cold" };
    private static final Map<String, IIcon> ICONS = new HashMap<>();

    static void registerIcons(IIconRegister register) {
        for (String name : new String[] { "rocks", "coals", "hot_coals", "stick", "wrought_iron", "pot_side",
            "pot_bottom" }) ICONS.put(name, register.registerIcon("primordium:campfire/" + name));
        for (String name : STAGES) ICONS.put(name, register.registerIcon("primordium:campfire/" + name));
    }

    static IIcon getIcon(String name) {
        return ICONS.get(name);
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int model,
        RenderBlocks renderer) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileCampfire)) return false;
        TileCampfire fire = (TileCampfire) tile;
        int meta = world.getBlockMetadata(x, y, z);
        boolean turned = (meta & 2) != 0;
        int light = block.getMixedBrightnessForBlock(world, x, y, z);
        Map<String, IIcon> icons = ICONS;
        if (renderer.hasOverrideBlockTexture()) {
            icons = new HashMap<>();
            for (String name : ICONS.keySet()) icons.put(name, renderer.overrideBlockTexture);
        } else {
            icons.put("campfire_fire", Blocks.fire.getFireIcon(0));
        }
        part("campfire/" + ((meta & 1) == 1 ? "lit" : "unlit"), x, y, z, turned, light, icons, null);
        for (int i = 0; i < TileCampfire.FUEL; i++) if (fire.slots[i] != null)
            part("campfire/log_" + (i + 1), x, y, z, turned, light, icons, STAGES[fire.getStage(i)]);
        if (meta >> 2 == TileCampfire.GRILL) part("campfire/grill", x, y, z, turned, light, icons, null);
        if (meta >> 2 != TileCampfire.POT) return true;
        part("campfire/pot", x, y, z, turned, light, icons, null);
        if (fire.liquid != null && fire.amount > 0) drawWater(fire, x, y, z, light);
        return true;
    }

    private static void part(String name, int x, int y, int z, boolean turned, int light, Map<String, IIcon> icons,
        String log) {
        GroundModel.get(name)
            .draw(x, y, z, turned ? 1 : 0, light, icons, log);
    }

    private static void drawWater(TileCampfire fire, int x, int y, int z, int light) {
        Tessellator t = Tessellator.instance;
        IIcon icon = Blocks.water.getIcon(1, 0);
        double top = y + 0.44 + 0.18 * fire.amount / TileCampfire.POT_MAX;
        t.setBrightness(light);
        t.setColorOpaque_I(Blocks.water.getBlockColor());
        double a = 0.28;
        double b = 0.72;
        t.addVertexWithUV(x + a, top, z + a, icon.getInterpolatedU(4), icon.getInterpolatedV(4));
        t.addVertexWithUV(x + a, top, z + b, icon.getInterpolatedU(4), icon.getInterpolatedV(12));
        t.addVertexWithUV(x + b, top, z + b, icon.getInterpolatedU(12), icon.getInterpolatedV(12));
        t.addVertexWithUV(x + b, top, z + a, icon.getInterpolatedU(12), icon.getInterpolatedV(4));
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int model, RenderBlocks renderer) {}

    @Override
    public boolean shouldRender3DInInventory(int model) {
        return false;
    }

    @Override
    public int getRenderId() {
        return Shapes.campfireId;
    }
}
