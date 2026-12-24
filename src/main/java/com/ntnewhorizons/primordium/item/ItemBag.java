package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Basket, sack, leather bag and quiver */
public class ItemBag extends ItemPrim {

    public final int slots;
    private final boolean quiver;

    public ItemBag(String name, int slots, boolean quiver) {
        super(name);
        this.slots = slots;
        this.quiver = quiver;
        setMaxStackSize(1);
    }

    public boolean accepts(ItemStack stack) {
        if (quiver) return stack.getItem() == Items.arrow || stack.getItem() instanceof ItemJavelin;
        return Sizes.of(stack)
            .ordinal() <= Sizes.NORMAL.ordinal();
    }

    public ItemStack[] getItems(ItemStack bag) {
        ItemStack[] items = new ItemStack[slots];
        if (!bag.hasTagCompound()) return items;
        NBTTagList list = bag.stackTagCompound.getTagList("items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int slot = tag.getByte("slot");
            if (slot >= 0 && slot < slots) items[slot] = ItemStack.loadItemStackFromNBT(tag);
        }
        return items;
    }

    public void setItems(ItemStack bag, ItemStack[] items) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < slots; i++) {
            if (items[i] == null) continue;
            NBTTagCompound tag = new NBTTagCompound();
            tag.setByte("slot", (byte) i);
            items[i].writeToNBT(tag);
            list.appendTag(tag);
        }
        if (!bag.hasTagCompound()) bag.stackTagCompound = new NBTTagCompound();
        bag.stackTagCompound.setTag("items", list);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) player.openGui(Primordium.instance, GuiHandler.BAG, world, 0, 0, 0);
        return stack;
    }

    /** A quiver hands out arrows when the bow has run dry */
    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean inHand) {
        if (!quiver || world.isRemote || world.getTotalWorldTime() % 10 != 0 || !(entity instanceof EntityPlayer))
            return;
        EntityPlayer player = (EntityPlayer) entity;
        if (player.openContainer != player.inventoryContainer || player.inventory.hasItem(Items.arrow)) return;
        ItemStack[] items = getItems(stack);
        for (int i = 0; i < slots; i++) {
            if (items[i] == null || items[i].getItem() != Items.arrow) continue;
            ItemStack out = items[i].splitStack(Math.min(16, items[i].stackSize));
            if (items[i].stackSize <= 0) items[i] = null;
            if (player.inventory.addItemStackToInventory(out)) setItems(stack, items);
            return;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        for (ItemStack item : getItems(stack))
            if (item != null) list.add(item.stackSize + " x " + item.getDisplayName());
    }
}
