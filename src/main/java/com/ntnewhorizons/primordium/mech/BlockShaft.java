package com.ntnewhorizons.primordium.mech;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.block.BlockPrim;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Axle, gear box and clutch. An axle's metadata is its axis: 0 up, 1 east-west, 2 north-south. */
public class BlockShaft extends BlockPrim implements Power.IShaft {

    public enum Kind {
        AXLE,
        GEAR_BOX,
        CLUTCH
    }

    private final Kind kind;
    @SideOnly(Side.CLIENT)
    private IIcon end;

    public BlockShaft(Kind kind) {
        super(
            kind.name()
                .toLowerCase(),
            Material.wood);
        this.kind = kind;
        setHardness(1.5F);
        setStepSound(soundTypeWood);
        if (kind == Kind.AXLE) setBlockBounds(0.35F, 0, 0.35F, 0.65F, 1, 0.65F);
    }

    @Override
    public boolean connects(World world, int x, int y, int z, ForgeDirection side) {
        if (kind == Kind.CLUTCH) return !world.isBlockIndirectlyGettingPowered(x, y, z);
        if (kind == Kind.GEAR_BOX) return true;
        int axis = world.getBlockMetadata(x, y, z);
        return axis == 0 ? side.offsetY != 0 : axis == 1 ? side.offsetX != 0 : side.offsetZ != 0;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hx, float hy, float hz, int meta) {
        return kind != Kind.AXLE ? 0 : side <= 1 ? 0 : side >= 4 ? 1 : 2;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        if (kind != Kind.AXLE) return;
        int axis = world.getBlockMetadata(x, y, z);
        float a = 0.35F;
        float b = 0.65F;
        setBlockBounds(
            axis == 1 ? 0 : a,
            axis == 0 ? 0 : a,
            axis == 2 ? 0 : a,
            axis == 1 ? 1 : b,
            axis == 0 ? 1 : b,
            axis == 2 ? 1 : b);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean isOpaqueCube() {
        return kind != null && kind != Kind.AXLE;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return kind != Kind.AXLE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        end = register.registerIcon("primordium:shaft_end");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        boolean along = meta == 0 ? side <= 1 : meta == 1 ? side >= 4 : side == 2 || side == 3;
        return kind == Kind.AXLE && along ? end : blockIcon;
    }
}
