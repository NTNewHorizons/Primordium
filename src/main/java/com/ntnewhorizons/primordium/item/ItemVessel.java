package com.ntnewhorizons.primordium.item;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.gui.GuiHandler;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Meltable;
import com.ntnewhorizons.primordium.heat.Metal;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Small vessel: carries four stacks, or the metal they melted into */
public class ItemVessel extends ItemPrim {

    public static final int SLOTS = 4;
    public static final int MAX_UNITS = 3000;

    public ItemVessel() {
        super("vessel");
        setMaxStackSize(1);
    }

    public static ItemStack[] getItems(ItemStack vessel) {
        ItemStack[] items = new ItemStack[SLOTS];
        if (!vessel.hasTagCompound()) return items;
        NBTTagList list = vessel.stackTagCompound.getTagList("items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int slot = tag.getByte("slot");
            if (slot >= 0 && slot < SLOTS) items[slot] = ItemStack.loadItemStackFromNBT(tag);
        }
        return items;
    }

    public static void setItems(ItemStack vessel, ItemStack[] items) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SLOTS; i++) {
            if (items[i] == null) continue;
            NBTTagCompound tag = new NBTTagCompound();
            tag.setByte("slot", (byte) i);
            items[i].writeToNBT(tag);
            list.appendTag(tag);
        }
        if (!vessel.hasTagCompound()) vessel.stackTagCompound = new NBTTagCompound();
        if (list.tagCount() == 0) vessel.stackTagCompound.removeTag("items");
        else vessel.stackTagCompound.setTag("items", list);
        clean(vessel);
    }

    public static Metal getMetal(ItemStack vessel) {
        return vessel.hasTagCompound() ? Metal.byName(vessel.stackTagCompound.getString("metal")) : null;
    }

    public static int getUnits(ItemStack vessel) {
        return vessel.hasTagCompound() ? vessel.stackTagCompound.getInteger("units") : 0;
    }

    public static void setMetal(ItemStack vessel, Metal metal, int units) {
        if (!vessel.hasTagCompound()) vessel.stackTagCompound = new NBTTagCompound();
        if (metal == null || units <= 0) {
            vessel.stackTagCompound.removeTag("metal");
            vessel.stackTagCompound.removeTag("units");
            ItemHeat.clear(vessel);
        } else {
            vessel.stackTagCompound.setString("metal", metal.dict);
            vessel.stackTagCompound.setInteger("units", units);
        }
        clean(vessel);
    }

    private static void clean(ItemStack vessel) {
        if (vessel.hasTagCompound() && vessel.stackTagCompound.hasNoTags()) vessel.stackTagCompound = null;
    }

    public static boolean isLiquid(ItemStack vessel) {
        Metal metal = getMetal(vessel);
        return metal != null && ItemHeat.get(vessel) >= metal.melting;
    }

    /** Metals inside, or null when something in there doesn't melt */
    public static Map<Metal, Integer> getContents(ItemStack vessel) {
        Map<Metal, Integer> parts = new EnumMap<>(Metal.class);
        for (ItemStack stack : getItems(vessel)) {
            if (stack == null) continue;
            Meltable melt = Meltable.of(stack);
            if (melt == null) return null;
            parts.merge(melt.metal, melt.units * stack.stackSize, Integer::sum);
        }
        return parts;
    }

    /** The same together with the metal that is already molten or has set in there */
    public static Map<Metal, Integer> getParts(ItemStack vessel) {
        Map<Metal, Integer> parts = getContents(vessel);
        Metal metal = getMetal(vessel);
        if (parts != null && metal != null) parts.merge(metal, getUnits(vessel), Integer::sum);
        return parts;
    }

    /** Turns the ores into liquid metal once the vessel is hot enough. A wrong mix stays solid. */
    public static boolean melt(ItemStack vessel) {
        Map<Metal, Integer> contents = getContents(vessel);
        if (contents == null || contents.isEmpty()) return false;
        Map<Metal, Integer> parts = getParts(vessel);
        Metal metal = Metal.mix(parts);
        if (metal == null) return false;
        int units = 0;
        for (Map.Entry<Metal, Integer> entry : parts.entrySet()) {
            units += entry.getValue();
            if (ItemHeat.get(vessel) < Math.min(entry.getKey().melting, metal.melting)) return false;
        }
        if (units > MAX_UNITS || ItemHeat.get(vessel) < metal.melting) return false;
        setItems(vessel, new ItemStack[SLOTS]);
        setMetal(vessel, metal, units);
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        int gui = isLiquid(stack) ? GuiHandler.POUR : GuiHandler.VESSEL;
        player.openGui(Primordium.instance, gui, world, 0, 0, 0);
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Metal metal = getMetal(stack);
        if (metal != null) {
            list.add(EnumChatFormatting.GOLD + metal.getName() + ": " + getUnits(stack));
            if (!isLiquid(stack)) list.add(StatCollector.translateToLocal("tip.primordium.solid"));
        }
        for (ItemStack item : getItems(stack))
            if (item != null) list.add(item.stackSize + " x " + item.getDisplayName());
    }
}
