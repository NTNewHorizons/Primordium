package com.ntnewhorizons.primordium.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Cooking;
import com.ntnewhorizons.primordium.tile.TileCampfire;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Metadata: 1 lit, 2 turned, then what stands over the fire times 4 */
public class BlockCampfire extends BlockTile implements IIgnitable {

    private static final float[] HEIGHT = { 0.375F, 0.6875F, 0.875F, 0.875F };

    public BlockCampfire() {
        super("campfire", Material.wood);
        setHardness(0.5F);
        setStepSound(soundTypeWood);
        setBlockBounds(0, 0, 0, 1, HEIGHT[0], 1);
        setLightOpacity(0);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileCampfire();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return (world.getBlockMetadata(x, y, z) & 1) == 1 ? 15 : 0;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int facing = MathHelper.floor_double(placer.rotationYaw * 4F / 360F + 0.5) & 1;
        world.setBlockMetadataWithNotify(x, y, z, facing * 2, 3);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFirestarter) return false;
        if (world.isRemote) return true;
        TileCampfire fire = (TileCampfire) world.getTileEntity(x, y, z);
        boolean lit = fire.isLit();
        if (!lit && ItemFirestarter.isFlint(held) && fire.light()) return true;
        if (held == null) {
            if (!player.isSneaking() || fire.getTop() == TileCampfire.OPEN) return open(world, x, y, z, player);
            TileMachine.give(player, topItem(fire.getTop()));
            fire.setTop(TileCampfire.OPEN);
            if (lit) player.attackEntityFrom(DamageSource.inFire, 1);
            return true;
        }
        if (!use(fire, player, held, side, hy)) return open(world, x, y, z, player);
        if (held.stackSize <= 0) player.inventory.mainInventory[player.inventory.currentItem] = null;
        player.inventoryContainer.detectAndSendChanges();
        return true;
    }

    private static boolean open(World world, int x, int y, int z, EntityPlayer player) {
        player.openGui(Primordium.instance, GuiHandler.CAMPFIRE, world, x, y, z);
        return true;
    }

    /** What the held thing does to the fire, false when it does nothing */
    private static boolean use(TileCampfire fire, EntityPlayer player, ItemStack held, int side, float hy) {
        int top = fire.getTop();
        if (top == TileCampfire.OPEN) {
            boolean grill = held.getItem() == PItems.grill;
            if (!grill && held.getItem() != PItems.pot) return fire.addLog(held);
            held.stackSize--;
            fire.setTop(grill ? TileCampfire.GRILL : TileCampfire.POT);
            return true;
        }
        if (top == TileCampfire.POT && fire.pour(player, held)) return true;
        if (top == TileCampfire.GRILL && side == 1 && Cooking.roast(held) != null) {
            for (int i = TileCampfire.INPUT; i <= TileCampfire.LAST; i++) if (fire.getStackInSlot(i) == null) {
                fire.setInventorySlotContents(i, held.splitStack(1));
                return true;
            }
        }
        return hy < 0.6F && fire.addLog(held);
    }

    private static ItemStack topItem(int top) {
        return top == TileCampfire.OPEN ? null : new ItemStack(top == TileCampfire.GRILL ? PItems.grill : PItems.pot);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        drop(world, x, y, z, topItem(meta >> 2));
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public boolean ignite(World world, int x, int y, int z) {
        TileCampfire fire = (TileCampfire) world.getTileEntity(x, y, z);
        return fire != null && fire.light();
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(0, 0, 0, 1, HEIGHT[world.getBlockMetadata(x, y, z) >> 2 & 3], 1);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) < 4) return null;
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && (world.getBlockMetadata(x, y, z) & 1) == 1 && entity instanceof EntityLivingBase)
            entity.setFire(2);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Items.stick;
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
    public int getRenderType() {
        return Shapes.campfireId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & 1) == 0) return;
        double height = y + (meta < 4 ? 0.35 : 0.8);
        for (int i = rand.nextInt(4); i >= 0; i--) world.spawnParticle(
            "smoke",
            x + 0.3 + rand.nextFloat() * 0.4,
            height + rand.nextFloat() * 0.5,
            z + 0.3 + rand.nextFloat() * 0.4,
            0,
            0.02,
            0);
        if (meta < 4) world.spawnParticle(
            "flame",
            x + 0.35 + rand.nextFloat() * 0.3,
            y + 0.35,
            z + 0.35 + rand.nextFloat() * 0.3,
            0,
            0.01,
            0);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (meta >> 2 == TileCampfire.POT && tile instanceof TileCampfire && ((TileCampfire) tile).boiled > 0)
            for (int i = 0; i < 4; i++) world.spawnParticle(
                i == 0 ? "cloud" : "splash",
                x + 0.35 + rand.nextFloat() * 0.3,
                y + 0.68,
                z + 0.35 + rand.nextFloat() * 0.3,
                0,
                0.03,
                0);
        if (rand.nextInt(10) == 0)
            world.playSound(x + 0.5, y + 0.5, z + 0.5, "fire.fire", 0.6F, 0.7F + rand.nextFloat() * 0.6F, false);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return Primordium.MODID + ":campfire";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        CampfireRenderer.registerIcons(register);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return CampfireRenderer.getIcon("rocks");
    }
}
