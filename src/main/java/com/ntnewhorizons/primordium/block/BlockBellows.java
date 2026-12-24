package com.ntnewhorizons.primordium.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.tile.TileFire;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata is the side the nozzle points to. Blows into a fire next to it or one block lower. */
public class BlockBellows extends BlockPrim implements Shapes.IShaped {

    public BlockBellows() {
        super("bellows", Material.wood);
        setHardness(1.5F);
        setStepSound(soundTypeWood);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int facing = MathHelper.floor_double(placer.rotationYaw * 4F / 360F + 0.5) & 3;
        world.setBlockMetadataWithNotify(x, y, z, new int[] { 3, 4, 2, 5 }[facing], 3);
    }

    @Override
    public java.util.List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
        return Shapes.get("bellows", meta);
    }

    @Override
    public int getRenderType() {
        return Shapes.renderId;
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
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ForgeDirection dir = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
        int tx = x + dir.offsetX;
        int tz = z + dir.offsetZ;
        if (world.isRemote) {
            for (int i = 0; i < 4; i++) world.spawnParticle(
                "cloud",
                x + 0.5 + dir.offsetX * 0.6,
                y + 0.5,
                z + 0.5 + dir.offsetZ * 0.6,
                dir.offsetX * 0.15,
                0,
                dir.offsetZ * 0.15);
            return true;
        }
        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.breath", 0.6F, 0.5F);
        for (int down = 0; down <= 1; down++) {
            TileEntity tile = world.getTileEntity(tx, y - down, tz);
            if (tile instanceof TileFire) ((TileFire) tile).blow();
            if (tile instanceof com.ntnewhorizons.primordium.tile.TileBlastFurnace)
                ((com.ntnewhorizons.primordium.tile.TileBlastFurnace) tile).blow();
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        Shapes.registerIcons(register);
    }
}
