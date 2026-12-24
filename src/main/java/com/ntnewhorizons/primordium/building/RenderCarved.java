package com.ntnewhorizons.primordium.building;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderCarved implements ISimpleBlockRenderingHandler {

    @Override
    public void renderInventoryBlock(Block block, int meta, int model, RenderBlocks renderer) {}

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int model,
        RenderBlocks renderer) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileCarved)) return false;
        boolean all = renderer.renderAllFaces;
        renderer.renderAllFaces = true;
        for (float[] s : ((TileCarved) tile).getBoxes()) {
            renderer.setRenderBounds(s[0], s[1], s[2], s[3], s[4], s[5]);
            renderer.renderStandardBlock(block, x, y, z);
        }
        renderer.renderAllFaces = all;
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int model) {
        return false;
    }

    @Override
    public int getRenderId() {
        return BlockCarved.renderId;
    }
}
