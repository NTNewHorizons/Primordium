package com.ntnewhorizons.primordium.building;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.block.BlockPrim;
import com.ntnewhorizons.primordium.block.IIgnitable;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.block.Shapes;
import com.ntnewhorizons.primordium.item.ItemFirestarter;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.mech.Wind;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Small blocks without a tile entity */
public class Simple {

    private static void useOne(EntityPlayer player) {
        if (player.capabilities.isCreativeMode) return;
        player.getHeldItem().stackSize--;
        if (player.getHeldItem().stackSize <= 0) player.inventory.mainInventory[player.inventory.currentItem] = null;
        player.inventoryContainer.detectAndSendChanges();
    }

    private static void fall(World world, int x, int y, int z, Block block) {
        block.dropBlockAsItem(world, x, y, z, 0, 0);
        world.setBlockToAir(x, y, z);
    }

    /** Anything that doesn't fill its block */
    private abstract static class Partial extends BlockPrim {

        Partial(String name, Material material) {
            super(name, material);
            setLightOpacity(0);
        }

        @Override
        public boolean isOpaqueCube() {
            return false;
        }

        @Override
        public boolean renderAsNormalBlock() {
            return false;
        }
    }

    /** Hurts whatever walks into it, right click pulls it out */
    public static class Spear extends Partial {

        public Spear() {
            super("planted_spear", Material.wood);
            setHardness(0.5F);
            setStepSound(soundTypeWood);
            setBlockBounds(0.3F, 0, 0.3F, 0.7F, 0.95F, 0.7F);
            setCreativeTab(null);
        }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
            return super.canPlaceBlockAt(world, x, y, z) && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) fall(world, x, y, z, this);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            if (world.isRemote) return true;
            world.setBlockToAir(x, y, z);
            TileMachine.give(player, new ItemStack(PItems.spear));
            return true;
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (entity instanceof EntityLivingBase) entity.attackEntityFrom(DamageSource.cactus, 3);
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override
        public Item getItemDropped(int meta, Random rand, int fortune) {
            return PItems.spear;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public Item getItem(World world, int x, int y, int z) {
            return PItems.spear;
        }

        @Override
        public int getRenderType() {
            return 1;
        }
    }

    public static class Plaster extends BlockPrim {

        public Plaster() {
            super("plaster", Material.rock);
            setHardness(1.5F);
            setResistance(8F);
        }

        @Override
        public int damageDropped(int meta) {
            return meta;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void getSubBlocks(Item item, CreativeTabs tab, List list) {
            for (int i = 0; i < 16; i++) list.add(new ItemStack(item, 1, i));
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int getRenderColor(int meta) {
            return ItemDye.field_150922_c[~meta & 15];
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
            return getRenderColor(world.getBlockMetadata(x, y, z));
        }
    }

    public static class Stairs extends BlockStairs {

        public Stairs(Block block, String name) {
            super(block, 0);
            setBlockName(Primordium.MODID + "." + name);
            setCreativeTab(Primordium.TAB);
            useNeighborBrightness = true;
        }
    }

    /** Walking on it is faster */
    public static class Road extends BlockPrim {

        private static final double FRICTION = 0.546;
        private final double push;

        public Road(String name, double speed) {
            super(name, Material.rock);
            // multiplying the motion with this every tick ends up at that speed
            push = (1 - (1 - FRICTION) / speed) / FRICTION;
            setHardness(1.2F);
            setStepSound(name.equals("gravel_road") ? soundTypeGravel : soundTypeStone);
        }

        /** Feet have to be inside the block for it to notice them */
        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 0.9375, z + 1);
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (!(entity instanceof EntityLivingBase) || !entity.onGround || entity.isSneaking()) return;
            // on the seam of two blocks only one counts
            if (x != Math.floor(entity.posX) || z != Math.floor(entity.posZ)) return;
            entity.motionX *= push;
            entity.motionZ *= push;
        }
    }

    /** Burns down after a few days, any flame lights it again */
    public static class Torch extends BlockTorch implements IIgnitable {

        private final boolean lit;

        public Torch(boolean lit) {
            this.lit = lit;
            setBlockName(Primordium.MODID + (lit ? ".torch" : ".torch_out"));
            setBlockTextureName(lit ? "torch_on" : Primordium.MODID + ":torch_out");
            setCreativeTab(lit ? Primordium.TAB : null);
            setStepSound(soundTypeWood);
            setTickRandomly(false);
            if (lit) setLightLevel(0.9F);
        }

        private static void change(World world, int x, int y, int z, Block to) {
            world.setBlock(x, y, z, to, world.getBlockMetadata(x, y, z), 3);
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            super.onBlockAdded(world, x, y, z);
            if (lit && Config.torchDays > 0 && world.getBlock(x, y, z) == this)
                world.scheduleBlockUpdate(x, y, z, this, Config.torchDays * 24000);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (lit && !world.isRemote) change(world, x, y, z, PBlocks.torchOut);
        }

        @Override
        public boolean ignite(World world, int x, int y, int z) {
            if (lit) return false;
            change(world, x, y, z, PBlocks.torch);
            return true;
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            ItemStack held = player.getHeldItem();
            if (held == null) return false;
            if (!lit && ItemFirestarter.isFlint(held)) {
                if (!world.isRemote) ignite(world, x, y, z);
                return true;
            }
            if (!lit || held.getItem() != Item.getItemFromBlock(PBlocks.torchOut)) return false;
            if (!world.isRemote) {
                useOne(player);
                TileMachine.give(player, new ItemStack(PBlocks.torch));
            }
            return true;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
            if (lit) super.randomDisplayTick(world, x, y, z, rand);
        }
    }

    public static class Candle extends Partial {

        private final int color;

        public Candle(String name, int color) {
            super(name, Material.circuits);
            this.color = color;
            setBlockTextureName(Primordium.MODID + ":candle");
            setBlockBounds(0.4F, 0, 0.4F, 0.6F, 0.65F, 0.6F);
            setStepSound(soundTypeCloth);
            setLightLevel(0.8F);
        }

        private static boolean stands(World world, int x, int y, int z) {
            return world.getBlock(x, y - 1, z)
                .canPlaceTorchOnTop(world, x, y - 1, z);
        }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
            return super.canPlaceBlockAt(world, x, y, z) && stands(world, x, y, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!stands(world, x, y, z)) fall(world, x, y, z, this);
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override
        public int getRenderType() {
            return 1;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int getRenderColor(int meta) {
            return color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
            return color;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
            world.spawnParticle("flame", x + 0.5, y + 0.7, z + 0.5, 0, 0, 0);
        }
    }

    /** Straw only sets the spawn point, a teepee can be slept in */
    public static class Bed extends Partial implements Shapes.IShaped {

        private final boolean sleep;
        private final String name;

        public Bed(String name, boolean sleep, float height) {
            super(name, Material.cloth);
            this.name = name;
            this.sleep = sleep;
            setBlockBounds(0, 0, 0, 1, height, 1);
            setHardness(0.6F);
            setStepSound(sleep ? soundTypeCloth : soundTypeGrass);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            if (world.isRemote || !world.provider.canRespawnHere()) return true;
            if (!sleep) {
                player.setSpawnChunk(new ChunkCoordinates(x, y, z), false, world.provider.dimensionId);
                player.addChatMessage(new ChatComponentTranslation("chat.primordium.bed"));
                return true;
            }
            EntityPlayer.EnumStatus status = player.sleepInBedAt(x, y, z);
            if (status == EntityPlayer.EnumStatus.NOT_POSSIBLE_NOW)
                player.addChatComponentMessage(new ChatComponentTranslation("tile.bed.noSleep"));
            if (status == EntityPlayer.EnumStatus.NOT_SAFE)
                player.addChatComponentMessage(new ChatComponentTranslation("tile.bed.notSafe"));
            return true;
        }

        @Override
        public boolean isBed(IBlockAccess world, int x, int y, int z, EntityLivingBase player) {
            return true;
        }

        private static boolean isFree(IBlockAccess world, int x, int y, int z) {
            return !world.getBlock(x, y, z)
                .getMaterial()
                .blocksMovement();
        }

        @Override
        public ChunkCoordinates getBedSpawnPosition(IBlockAccess world, int x, int y, int z, EntityPlayer player) {
            for (int side = 2; side < 6; side++) {
                ForgeDirection dir = ForgeDirection.getOrientation(side);
                int bx = x + dir.offsetX;
                int bz = z + dir.offsetZ;
                if (isFree(world, bx, y, bz) && isFree(world, bx, y + 1, bz) && !isFree(world, bx, y - 1, bz))
                    return new ChunkCoordinates(bx, y, bz);
            }
            return new ChunkCoordinates(x, y + 1, z);
        }

        @Override
        public void setBedOccupied(IBlockAccess world, int x, int y, int z, EntityPlayer player, boolean occupied) {}

        @Override
        public int getBedDirection(IBlockAccess world, int x, int y, int z) {
            return 0;
        }

        @Override
        public List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
            return Shapes.get(name, 0);
        }

        @Override
        public int getRenderType() {
            return Shapes.renderId;
        }
    }

    /** Puts one more of the held block under the lowest one of the column */
    private static boolean extend(World world, int x, int y, int z, EntityPlayer player, Block block) {
        if (player.getHeldItem() == null || player.getHeldItem()
            .getItem() != Item.getItemFromBlock(block)) return false;
        int below = y;
        while (world.getBlock(x, below, z) == block) below--;
        if (below < 1 || !world.isAirBlock(x, below, z)) return true;
        if (!world.isRemote) {
            world.setBlock(x, below, z, block, world.getBlockMetadata(x, y, z), 3);
            useOne(player);
        }
        world.playSoundEffect(x + 0.5, below + 0.5, z + 0.5, "step.ladder", 0.8F, 1F);
        return true;
    }

    /** Hangs from the rung above when there is no wall */
    public static class RopeLadder extends BlockLadder {

        public RopeLadder() {
            setBlockName(Primordium.MODID + ".rope_ladder");
            setBlockTextureName(Primordium.MODID + ":rope_ladder");
            setCreativeTab(Primordium.TAB);
            setHardness(0.4F);
            setStepSound(soundTypeLadder);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (world.getBlock(x, y + 1, z) != this) super.onNeighborBlockChange(world, x, y, z, block);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            return extend(world, x, y, z, player, this);
        }
    }

    public static class Rope extends Partial implements Shapes.IShaped {

        public Rope() {
            super("climbing_rope", Material.circuits);
            setHardness(0.3F);
            setStepSound(soundTypeCloth);
            setBlockBounds(0.4F, 0, 0.4F, 0.6F, 1, 0.6F);
        }

        private boolean hangs(World world, int x, int y, int z) {
            Block above = world.getBlock(x, y + 1, z);
            return above == this || above == PBlocks.supportBeam
                || above.isSideSolid(world, x, y + 1, z, ForgeDirection.DOWN);
        }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
            return super.canPlaceBlockAt(world, x, y, z) && hangs(world, x, y, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!hangs(world, x, y, z)) fall(world, x, y, z, this);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            return extend(world, x, y, z, player, this);
        }

        @Override
        public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
            return true;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override
        public List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
            return Shapes.get("climbing_rope", 0);
        }

        @Override
        public int getRenderType() {
            return Shapes.renderId;
        }
    }

    /** Holds the rock around it, see CaveIn */
    public static class Beam extends Partial implements Shapes.IShaped {

        public Beam() {
            super("support_beam", Material.wood);
            setHardness(2F);
            setStepSound(soundTypeWood);
        }

        @Override
        public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
            float[] all = { 1, 1, 1, 0, 0, 0 };
            for (Shapes.Box box : getBoxes(world, x, y, z, 0)) for (int i = 0; i < 6; i++)
                all[i] = i < 3 ? Math.min(all[i], box.size[i]) : Math.max(all[i], box.size[i]);
            setBlockBounds(all[0], all[1], all[2], all[3], all[4], all[5]);
        }

        @Override
        public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
            Entity entity) {
            for (Shapes.Box box : getBoxes(world, x, y, z, 0)) {
                float[] s = box.size;
                AxisAlignedBB bounds = AxisAlignedBB
                    .getBoundingBox(x + s[0], y + s[1], z + s[2], x + s[3], y + s[4], z + s[5]);
                if (bounds.intersectsWith(mask)) list.add(bounds);
            }
        }

        @Override
        public List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
            return Shapes.beam(world, x, y, z, this);
        }

        @Override
        public int getRenderType() {
            return Shapes.renderId;
        }
    }

    /** Blasting before there are NTM's explosives */
    public static class Keg extends Partial implements IIgnitable, Shapes.IShaped {

        private static final int FUSE = 80;

        public Keg() {
            super("powder_keg", Material.wood);
            setHardness(1F);
            setStepSound(soundTypeWood);
            setBlockBounds(0.1F, 0, 0.1F, 0.9F, 1, 0.9F);
        }

        @Override
        public boolean ignite(World world, int x, int y, int z) {
            if (world.getBlockMetadata(x, y, z) > 0) return false;
            world.setBlockMetadataWithNotify(x, y, z, 1, 3);
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "game.tnt.primed", 1F, 1F);
            world.scheduleBlockUpdate(x, y, z, this, FUSE);
            return true;
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (world.isRemote || world.getBlockMetadata(x, y, z) == 0) return;
            world.setBlockToAir(x, y, z);
            world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 5F, true);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            if (!ItemFirestarter.isFlint(player.getHeldItem())) return false;
            if (!world.isRemote) ignite(world, x, y, z);
            return true;
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            onNeighborBlockChange(world, x, y, z, this);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!world.isRemote && world.isBlockIndirectlyGettingPowered(x, y, z)) ignite(world, x, y, z);
        }

        @Override
        public void onBlockExploded(World world, int x, int y, int z, Explosion explosion) {
            if (world.isRemote) return;
            world.setBlock(x, y, z, this, 1, 3);
            world.scheduleBlockUpdate(x, y, z, this, 5 + world.rand.nextInt(10));
        }

        @Override
        public boolean canDropFromExplosion(Explosion explosion) {
            return false;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
            if (world.getBlockMetadata(x, y, z) == 0) return;
            for (int i = 0; i < 4; i++) world.spawnParticle("smoke", x + 0.5, y + 1.05, z + 0.5, 0, 0.05, 0);
        }

        @Override
        public List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
            return Shapes.get("powder_keg", 0);
        }

        @Override
        public int getRenderType() {
            return Shapes.renderId;
        }
    }

    /** Redstone signal from the hour of the day or from the wind, the metadata is the signal */
    public static class Meter extends BlockPrim {

        private static final int EVERY = 40;
        private final boolean wind;

        public Meter(String name, boolean wind) {
            super(name, Material.wood);
            this.wind = wind;
            setHardness(1.5F);
            setStepSound(soundTypeWood);
        }

        private static int hour(World world) {
            return (int) ((world.getWorldTime() / 1000 + 6) % 24);
        }

        private int measure(World world) {
            return wind ? Wind.get(world) : hour(world) * 15 / 23;
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            world.scheduleBlockUpdate(x, y, z, this, 1);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (world.isRemote) return;
            int now = measure(world);
            if (now != world.getBlockMetadata(x, y, z)) world.setBlockMetadataWithNotify(x, y, z, now, 3);
            world.scheduleBlockUpdate(x, y, z, this, EVERY);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
            float hy, float hz) {
            if (world.isRemote) return true;
            player.addChatMessage(
                wind ? new ChatComponentTranslation("chat.primordium.wind", measure(world))
                    : new ChatComponentTranslation("chat.primordium.clock", measure(world), hour(world)));
            return true;
        }

        @Override
        public boolean canProvidePower() {
            return true;
        }

        @Override
        public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
            return world.getBlockMetadata(x, y, z);
        }
    }

    /** Leads water 15 blocks far and keeps the fields around it wet. The metadata is how far it still flows. */
    public static class Aqueduct extends Partial implements Shapes.IShaped {

        private static final int SOURCE = 15;
        private static final int REACH = 4;

        public Aqueduct() {
            super("aqueduct", Material.rock);
            setHardness(1.5F);
            setResistance(8F);
        }

        private int measure(World world, int x, int y, int z) {
            int best = 0;
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                if (dir == ForgeDirection.DOWN) continue;
                int bx = x + dir.offsetX;
                int by = y + dir.offsetY;
                int bz = z + dir.offsetZ;
                Block block = world.getBlock(bx, by, bz);
                if (block.getMaterial() == Material.water) return SOURCE;
                if (block == this) best = Math.max(best, world.getBlockMetadata(bx, by, bz) - 1);
            }
            return best;
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            world.scheduleBlockUpdate(x, y, z, this, 5);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            world.scheduleBlockUpdate(x, y, z, this, 5);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random rand) {
            if (world.isRemote) return;
            int level = measure(world, x, y, z);
            if (level != world.getBlockMetadata(x, y, z)) world.setBlockMetadataWithNotify(x, y, z, level, 3);
            world.scheduleBlockUpdate(x, y, z, this, 100);
            if (level == 0) return;
            for (int dx = -REACH; dx <= REACH; dx++) for (int dz = -REACH; dz <= REACH; dz++)
                for (int dy = -1; dy <= 0; dy++) if (world.getBlock(x + dx, y + dy, z + dz) == Blocks.farmland)
                    world.setBlockMetadataWithNotify(x + dx, y + dy, z + dz, 7, 2);
        }

        @Override
        public List<Shapes.Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta) {
            return Shapes.aqueduct(world, x, y, z, this, meta > 0);
        }

        @Override
        public int getRenderType() {
            return Shapes.renderId;
        }
    }
}
