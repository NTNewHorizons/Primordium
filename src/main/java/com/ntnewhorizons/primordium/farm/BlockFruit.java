package com.ntnewhorizons.primordium.farm;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Calendar;
import com.ntnewhorizons.primordium.block.BlockPrim;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Leaves of a fruit tree or a berry bush. Metadata: 0 plain, 1 flowers, 2 fruit, 3 picked this season. */
public class BlockFruit extends BlockPrim {

    public final Fruit fruit;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockFruit(Fruit fruit) {
        super((fruit.tree ? "leaves_" : "bush_") + fruit.id(), fruit.tree ? Material.leaves : Material.plants);
        this.fruit = fruit;
        fruit.block = this;
        setTickRandomly(true);
        setHardness(0.3F);
        setLightOpacity(1);
        setStepSound(soundTypeGrass);
        if (fruit.tree) setCreativeTab(null);
        else setBlockBounds(0.1F, 0, 0.1F, 0.9F, 0.9F, 0.9F);
    }

    @Override
    public boolean isLeaves(IBlockAccess world, int x, int y, int z) {
        return fruit.tree;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (world.isRemote) return;
        if (fruit.tree && !hasTrunk(world, x, y, z)) {
            dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
            return;
        }
        int meta = world.getBlockMetadata(x, y, z);
        int stage = fruit.stage(Calendar.month(world));
        int next = meta == 3 && stage == 2 ? 3 : stage == 2 && meta == 0 ? 0 : stage;
        if (next != meta) world.setBlockMetadataWithNotify(x, y, z, next, 2);
    }

    private static boolean hasTrunk(World world, int x, int y, int z) {
        for (int dy = -3; dy <= 1; dy++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (world.getBlock(x + dx, y + dy, z + dz)
                .isWood(world, x + dx, y + dy, z + dz)) return true;
        }
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && fruit.tree) {
            if (held.getItem() == PItems.cutting) {
                Fruit other = Fruit.values()[held.getItemDamage() % Fruit.values().length];
                if (!other.tree || other == fruit) return false;
                if (!world.isRemote) {
                    world.setBlock(x, y, z, other.block, 0, 3);
                    held.stackSize--;
                }
                return true;
            }
            if (held.getItem() instanceof IPrimTool && ((IPrimTool) held.getItem()).getType() == ToolType.KNIFE) {
                if (!world.isRemote) {
                    world.setBlockToAir(x, y, z);
                    held.damageItem(1, player);
                    TileMachine.give(player, new ItemStack(PItems.cutting, 1, fruit.ordinal()));
                }
                return true;
            }
        }
        if (world.getBlockMetadata(x, y, z) != 2) return false;
        if (!world.isRemote) {
            world.setBlockMetadataWithNotify(x, y, z, 3, 2);
            TileMachine
                .give(player, fruit.getFruit(1 + world.rand.nextInt(2) + (Farming.hasBees(world, x, y, z) ? 1 : 0)));
        }
        return true;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (meta == 2) drops.add(fruit.getFruit(1));
        if (!fruit.tree) drops.add(new ItemStack(this));
        else if (world.rand.nextInt(12) == 0) drops.add(new ItemStack(PBlocks.fruitSapling, 1, fruit.ordinal()));
        else if (world.rand.nextInt(6) == 0) drops.add(new ItemStack(Items.stick));
        return drops;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        Material ground = world.getBlock(x, y - 1, z)
            .getMaterial();
        return super.canPlaceBlockAt(world, x, y, z)
            && (fruit.tree || ground == Material.grass || ground == Material.ground);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        if (fruit.tree || world.isRemote || canPlaceBlockAt(world, x, y, z) || !world.isAirBlock(x, y - 1, z)) return;
        dropBlockAsItem(world, x, y, z, 0, 0);
        world.setBlockToAir(x, y, z);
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
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        String name = "primordium:" + (fruit.tree ? "leaves_" : "bush_") + fruit.id();
        icons = new IIcon[] { register.registerIcon(name), register.registerIcon(name + "_flowers"),
            register.registerIcon(name + "_fruit") };
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icons[meta % 3];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, net.minecraft.creativetab.CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
    }
}
