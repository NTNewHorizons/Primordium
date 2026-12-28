package com.ntnewhorizons.primordium.block;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.tile.TileLogPile;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata: height in quarters, 4 more when it smoulders, 8 more when the logs lie from west to east */
public class BlockLogPile extends BlockTile implements IIgnitable {

    public static final int BURNING = 4;
    public static final int TURNED = 8;

    @SideOnly(Side.CLIENT)
    private Map<String, IIcon> icons;
    @SideOnly(Side.CLIENT)
    private IIcon lit;

    public BlockLogPile() {
        super("log_pile", Material.wood);
        setCreativeTab(null);
        setHardness(1F);
        setStepSound(soundTypeWood);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileLogPile();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        // anything else is there to cover the pile
        if (held != null && !Recipes.isLog(held) && !ItemFirestarter.isFlint(held)) return false;
        if (world.isRemote) return true;
        if (ItemFirestarter.isFlint(held)) return ignite(world, x, y, z);
        TileLogPile pile = (TileLogPile) world.getTileEntity(x, y, z);
        if (held != null && pile.add(held)) return true;
        if (held == null) {
            ItemStack log = pile.take();
            com.ntnewhorizons.primordium.tile.TileMachine.give(player, log);
        }
        return true;
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileLogPile pile = (TileLogPile) world.getTileEntity(x, y, z);
        return pile != null && pile.light();
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(0, 0, 0, 1, (world.getBlockMetadata(x, y, z) % 4 + 1) / 4F, 1);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, net.minecraft.util.AxisAlignedBB mask,
        java.util.List list, net.minecraft.entity.Entity entity) {
        setBlockBoundsBasedOnState(world, x, y, z);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return null;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return world.getBlockMetadata(x, y, z) % 4 == 3;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if ((world.getBlockMetadata(x, y, z) & BURNING) == 0) return;
        for (int up = 1; up < 4; up++) {
            if (world.isAirBlock(x, y + up, z)) {
                world.spawnParticle("largesmoke", x + rand.nextFloat(), y + up, z + rand.nextFloat(), 0, 0.06, 0);
                return;
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icons = new HashMap<>();
        for (String name : new String[] { "log_pile_front", "log_pile_side" })
            icons.put(name, register.registerIcon(Primordium.MODID + ":" + name));
        lit = register.registerIcon(Primordium.MODID + ":forge_lit");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if ((meta & BURNING) != 0) return lit;
        boolean end = (meta & TURNED) == 0 ? side == 2 || side == 3 : side > 3;
        return icons.get(end ? "log_pile_front" : "log_pile_side");
    }

    @Override
    public int getRenderType() {
        return Shapes.logPileId;
    }

    @SideOnly(Side.CLIENT)
    public static class Renderer implements ISimpleBlockRenderingHandler {

        @Override
        public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int model,
            RenderBlocks renderer) {
            int meta = world.getBlockMetadata(x, y, z);
            BlockLogPile pile = (BlockLogPile) block;
            IIcon all = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture
                : (meta & BURNING) != 0 ? pile.lit : null;
            Map<String, IIcon> icons = pile.icons;
            if (all != null) {
                icons = new HashMap<>(icons);
                icons.replaceAll((name, icon) -> all);
            }
            GroundModel.get("log_pile/" + (meta % 4 + 1))
                .draw(
                    x,
                    y,
                    z,
                    (meta & TURNED) != 0 ? 1 : 0,
                    block.getMixedBrightnessForBlock(world, x, y, z),
                    icons,
                    null);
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
            return Shapes.logPileId;
        }
    }
}
