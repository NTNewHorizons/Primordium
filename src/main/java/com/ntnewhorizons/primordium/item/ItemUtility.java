package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Calendar;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.entity.EntityCoracle;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Tools with one trick each */
public class ItemUtility {

    /** Sneaking bends the note, looking up makes it higher */
    public static class Instrument extends ItemPrim {

        private final String sound;
        private final float base;

        public Instrument(String name, String sound, float base) {
            super(name);
            this.sound = sound;
            this.base = base;
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            int note = MathHelper.clamp_int((int) (12 - player.rotationPitch / 90F * 12), 0, 24);
            float pitch = (float) Math.pow(2, (note - 12) / 12D) * base;
            if (!world.isRemote) world.playSoundAtEntity(player, sound, 3F, pitch);
            world.spawnParticle("note", player.posX, player.posY + 0.7, player.posZ, note / 24D, 0, 0);
            return stack;
        }
    }

    public static class Sextant extends ItemPrim {

        public Sextant() {
            super("sextant");
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote) return stack;
            if (!world.canBlockSeeTheSky(
                MathHelper.floor_double(player.posX),
                (int) player.posY + 1,
                MathHelper.floor_double(player.posZ)) || world.isRaining()) {
                player.addChatMessage(new ChatComponentTranslation("chat.primordium.sextant.sky"));
                return stack;
            }
            ChunkCoordinates spawn = world.getSpawnPoint();
            player.addChatMessage(
                new ChatComponentTranslation(
                    "chat.primordium.sextant",
                    (int) player.posX,
                    (int) player.posZ,
                    (int) player.getDistance(spawn.posX, player.posY, spawn.posZ)));
            player.addChatMessage(
                new ChatComponentTranslation(
                    "chat.primordium.date",
                    Calendar.dayOfMonth(world),
                    new ChatComponentTranslation("calendar.primordium.month." + Calendar.month(world)),
                    Calendar.year(world)));
            return stack;
        }
    }

    public static class Coracle extends ItemPrim {

        public Coracle() {
            super("coracle");
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
            if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return stack;
            if (!world.isRemote) {
                EntityCoracle boat = new EntityCoracle(world, hit.blockX + 0.5, hit.blockY + 1, hit.blockZ + 0.5);
                boat.rotationYaw = player.rotationYaw - 90;
                world.spawnEntityInWorld(boat);
            }
            stack.stackSize--;
            return stack;
        }
    }

    /** Plaster on the wall you click, needs plaster in the inventory */
    public static class Trowel extends PrimHandTool {

        public Trowel(PMaterial material) {
            super(ToolType.TROWEL, material, 1F);
        }

        @Override
        public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hx, float hy, float hz) {
            Block block = world.getBlock(x, y, z);
            if (block != PBlocks.wattle && block != PBlocks.mudBricks
                && block != Blocks.cobblestone
                && block != Blocks.brick_block || !player.canPlayerEdit(x, y, z, side, stack)) return false;
            net.minecraft.item.Item needed = block == PBlocks.wattle ? PItems.material.get("daub")
                : PItems.material.get("plaster");
            if (!player.capabilities.isCreativeMode && !player.inventory.hasItem(needed)) return false;
            if (world.isRemote) return true;
            if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(needed);
            world.setBlock(x, y, z, block == PBlocks.wattle ? PBlocks.daubWall : PBlocks.plaster, 0, 3);
            stack.damageItem(1, player);
            player.inventoryContainer.detectAndSendChanges();
            return true;
        }
    }

    /** Take a hot batch of glass, then blow, or roll while sneaking. Three moves make a shape. */
    public static class Blowpipe extends ItemPrim {

        private static final int WORKABLE = 480;

        public Blowpipe() {
            super("blowpipe");
            setMaxStackSize(1);
            setFull3D();
        }

        private static String moves(ItemStack stack) {
            return stack.hasTagCompound() && stack.stackTagCompound.hasKey("moves")
                ? stack.stackTagCompound.getString("moves")
                : null;
        }

        public static ItemStack shape(String moves) {
            switch (moves) {
                case "BBB":
                    return new ItemStack(Items.glass_bottle, 3);
                case "BBR":
                    return new ItemStack(PItems.jar, 2);
                case "BRB":
                    return new ItemStack(PItems.lampGlass, 2);
                case "RRR":
                    return new ItemStack(Blocks.glass_pane, 8);
                case "RRB":
                    return new ItemStack(PItems.lens);
                default:
                    return new ItemStack(Blocks.glass, 2);
            }
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote) return stack;
            String moves = moves(stack);
            if (moves == null) {
                ItemStack[] main = player.inventory.mainInventory;
                for (int i = 0; i < main.length; i++) {
                    if (main[i] == null || main[i].getItem() != PItems.material.get("glass_batch")
                        || ItemHeat.get(main[i]) < WORKABLE) continue;
                    if (!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
                    stack.stackTagCompound.setString("moves", "");
                    ItemHeat.set(stack, ItemHeat.get(main[i]));
                    if (--main[i].stackSize <= 0) main[i] = null;
                    player.inventoryContainer.detectAndSendChanges();
                    return stack;
                }
                player.addChatMessage(new ChatComponentTranslation("chat.primordium.glass.batch"));
                return stack;
            }
            if (ItemHeat.get(stack) < WORKABLE) {
                player.addChatMessage(new ChatComponentTranslation("chat.primordium.glass.cold"));
                return stack;
            }
            moves += player.isSneaking() ? "R" : "B";
            world.playSoundAtEntity(player, player.isSneaking() ? "dig.stone" : "random.breath", 0.5F, 1.2F);
            stack.stackTagCompound.setString("moves", moves);
            if (moves.length() < 3) return stack;
            stack.stackTagCompound = null;
            TileMachine.give(player, shape(moves));
            return stack;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
            String moves = moves(stack);
            if (moves == null) {
                list.add(StatCollector.translateToLocal("tip.primordium.blowpipe"));
                return;
            }
            StringBuilder text = new StringBuilder();
            for (char move : moves.toCharArray())
                text.append(StatCollector.translateToLocal(move == 'B' ? "tip.primordium.blow" : "tip.primordium.roll"))
                    .append(' ');
            list.add(StatCollector.translateToLocal("tip.primordium.glass") + " " + text);
        }
    }

    /** Good enough bow of horn and sinew */
    public static class Bow extends net.minecraft.item.ItemBow {

        @SideOnly(Side.CLIENT)
        private net.minecraft.util.IIcon[] pull;

        public Bow() {
            setUnlocalizedName("primordium.composite_bow");
            setTextureName("primordium:composite_bow");
            setMaxDamage(900);
            setCreativeTab(com.ntnewhorizons.primordium.Primordium.TAB);
        }

        @Override
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int left) {
            // draws a third faster than the vanilla bow
            super.onPlayerStoppedUsing(stack, world, player, left - (getMaxItemUseDuration(stack) - left) / 2);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register) {
            itemIcon = register.registerIcon("primordium:composite_bow");
            pull = new net.minecraft.util.IIcon[3];
            for (int i = 0; i < 3; i++) pull[i] = register.registerIcon("primordium:composite_bow_" + i);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public net.minecraft.util.IIcon getItemIconForUseDuration(int stage) {
            return pull[stage];
        }
    }
}
