package com.ntnewhorizons.primordium.block;

import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A block for any TileMachine. Metadata is the side it faces when it has a front. */
public class BlockMachine extends BlockTile implements IIgnitable, Shapes.IShaped {

    private final Supplier<TileEntity> tile;
    private final String name;
    private boolean front;
    private boolean full = true;
    private int light;

    @SideOnly(Side.CLIENT)
    private IIcon top;
    @SideOnly(Side.CLIENT)
    private IIcon face;

    public BlockMachine(String name, Material material, Supplier<TileEntity> tile) {
        super(name, material);
        this.name = name;
        this.tile = tile;
        opaque = !Shapes.has(name);
        lightOpacity = opaque ? 255 : 0;
        setHardness(material == Material.wood ? 1.5F : 2.5F);
        setStepSound(
            material == Material.wood ? soundTypeWood : material == Material.iron ? soundTypeMetal : soundTypeStone);
    }

    public BlockMachine withFront() {
        front = true;
        return this;
    }

    public BlockMachine bounds(double x1, double y1, double z1, double x2, double y2, double z2) {
        setBlockBounds((float) x1, (float) y1, (float) z1, (float) x2, (float) y2, (float) z2);
        full = false;
        opaque = false;
        lightOpacity = 0;
        return this;
    }

    public BlockMachine glow(int level) {
        light = level;
        return this;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return tile.get();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        TileEntity te = light == 0 ? null : world.getTileEntity(x, y, z);
        return te instanceof ILit && ((ILit) te).isBurning() ? light : 0;
    }

    /** A tile that glows while it burns */
    public interface ILit {

        boolean isBurning();

        boolean ignite();
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof ILit && ((ILit) te).ignite();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int facing = MathHelper.floor_double(placer.rotationYaw * 4F / 360F + 0.5) & 3;
        if (front) world.setBlockMetadataWithNotify(x, y, z, new int[] { 2, 5, 3, 4 }[facing], 3);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof com.ntnewhorizons.primordium.item.ItemFirestarter) return false;
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(x, y, z);
        if (com.ntnewhorizons.primordium.item.ItemFirestarter.isFlint(held) && ignite(world, x, y, z)) return true;
        if (!(te instanceof TileMachine)) return false;
        TileMachine machine = (TileMachine) te;
        if (machine.click(player, held, side, hx, hy, hz)) {
            if (held != null && held.stackSize <= 0)
                player.inventory.mainInventory[player.inventory.currentItem] = null;
            player.inventoryContainer.detectAndSendChanges();
            return true;
        }
        if (machine.hasGui()) player.openGui(Primordium.instance, GuiHandler.MACHINE, world, x, y, z);
        return true;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return maxY < 0.13 ? null : super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public java.util.List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
        return Shapes.get(name, front ? meta : 0);
    }

    @Override
    public int getRenderType() {
        return Shapes.has(name) ? Shapes.renderId : 0;
    }

    @Override
    public boolean isOpaqueCube() {
        return full && !Shapes.has(name == null ? "" : name);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return full && !Shapes.has(name);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(Primordium.MODID + ":" + name);
        top = register.registerIcon(Primordium.MODID + ":" + name + "_top");
        face = front ? register.registerIcon(Primordium.MODID + ":" + name + "_front") : blockIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side <= 1) return top;
        return front && side == (meta == 0 ? 3 : meta) ? face : blockIcon;
    }
}
