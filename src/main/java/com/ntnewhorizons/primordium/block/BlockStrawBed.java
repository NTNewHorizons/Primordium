package com.ntnewhorizons.primordium.block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Two thatch and a large hide. Too uncomfortable to skip the night, it only sets the spawn point.
 * Metadata is that of the vanilla bed.
 */
public class BlockStrawBed extends BlockBed {

    private static final int HEAD = 8;

    @SideOnly(Side.CLIENT)
    private Map<String, IIcon> icons;

    public BlockStrawBed() {
        setBlockName(Primordium.MODID + ".straw_bed");
        setBlockTextureName(Primordium.MODID + ":straw_bed");
        setHardness(0.6F);
        setStepSound(soundTypeGrass);
        setLightOpacity(0);
    }

    private static int facing(EntityPlayer player) {
        return MathHelper.floor_double(player.rotationYaw * 4F / 360F + 0.5) & 3;
    }

    /** Turns two blocks of thatch into a bed, the way the player looks if it can */
    public boolean make(World world, int x, int y, int z, EntityPlayer player) {
        for (int i = 0; i < 4; i++) {
            int dir = facing(player) + i & 3;
            if (world.getBlock(x + field_149981_a[dir][0], y, z + field_149981_a[dir][1]) != PBlocks.thatch) continue;
            world.setBlock(x, y, z, this, dir, 2);
            world.setBlock(x + field_149981_a[dir][0], y, z + field_149981_a[dir][1], this, dir | HEAD, 3);
            return true;
        }
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        if (world.isRemote || !world.provider.canRespawnHere()) return true;
        int meta = world.getBlockMetadata(x, y, z);
        if (!isBlockHeadOfBed(meta)) {
            x += field_149981_a[getDirection(meta)][0];
            z += field_149981_a[getDirection(meta)][1];
            if (world.getBlock(x, y, z) != this) return true;
        }
        player.setSpawnChunk(new ChunkCoordinates(x, y, z), false, world.provider.dimensionId);
        player.addChatComponentMessage(new ChatComponentTranslation("chat.primordium.bed"));
        return true;
    }

    @Override
    public boolean isBed(IBlockAccess world, int x, int y, int z, EntityLivingBase player) {
        return true;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (isBlockHeadOfBed(meta)) return drops;
        drops.add(new ItemStack(PBlocks.thatch, 2));
        drops.add(new ItemStack(PItems.material.get("raw_hide_large")));
        return drops;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return getTextureName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":thatch");
        icons = new HashMap<>();
        icons.put("thatch", blockIcon);
        for (String name : new String[] { "foot_end", "foot_side", "foot_top", "head_end", "head_side", "head_top" })
            icons.put(name, register.registerIcon(getTextureName() + "/" + name));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return blockIcon;
    }

    @Override
    public int getRenderType() {
        return Shapes.bedId;
    }

    @SideOnly(Side.CLIENT)
    public static class Renderer implements ISimpleBlockRenderingHandler {

        @Override
        public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int model,
            RenderBlocks renderer) {
            int meta = world.getBlockMetadata(x, y, z);
            boolean head = isBlockHeadOfBed(meta);
            Map<String, IIcon> icons = ((BlockStrawBed) block).icons;
            if (renderer.hasOverrideBlockTexture()) {
                icons = new HashMap<>(icons);
                icons.replaceAll((name, icon) -> renderer.overrideBlockTexture);
            }
            // the models have their outer end in the south
            int turns = head ? getDirection(meta) : getDirection(meta) + 2 & 3;
            GroundModel.get(head ? "straw_bed/head" : "straw_bed/foot")
                .draw(x, y, z, turns, block.getMixedBrightnessForBlock(world, x, y, z), icons, null);
            return true;
        }

        @Override
        public void renderInventoryBlock(Block block, int meta, int model, RenderBlocks renderer) {}

        @Override
        public boolean shouldRender3DInInventory(int model) {
            return false;
        }

        @Override
        public int getRenderId() {
            return Shapes.bedId;
        }
    }
}
