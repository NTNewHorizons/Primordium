package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.recipe.Recipes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fired mold. Metadata 0 casts ingots, the rest cast the tool heads in the order of ToolType */
public class ItemMold extends ItemPrim {

    @SideOnly(Side.CLIENT)
    private IIcon[] base;
    @SideOnly(Side.CLIENT)
    private IIcon[][] filled;

    public ItemMold() {
        super("mold");
        setHasSubtypes(true);
        setMaxStackSize(16);
    }

    public static String name(int meta) {
        return meta <= 0 || meta > ToolType.values().length ? "ingot" : ToolType.values()[meta - 1].id();
    }

    public static ToolType type(ItemStack mold) {
        int meta = mold.getItemDamage();
        return meta <= 0 || meta > ToolType.values().length ? null : ToolType.values()[meta - 1];
    }

    public static int units(ItemStack mold) {
        ToolType type = type(mold);
        return type == null ? Metal.INGOT : type.units;
    }

    public static Metal getMetal(ItemStack mold) {
        return mold.hasTagCompound() ? Metal.byName(mold.stackTagCompound.getString("metal")) : null;
    }

    public static boolean accepts(ItemStack mold, Metal metal) {
        return getMetal(mold) == null && (type(mold) == null ? Recipes.ingot(metal) != null : metal.isToolMetal());
    }

    public static ItemStack fill(ItemStack mold, Metal metal, float temp) {
        ItemStack filled = new ItemStack(mold.getItem(), 1, mold.getItemDamage());
        filled.stackTagCompound = new NBTTagCompound();
        filled.stackTagCompound.setString("metal", metal.dict);
        ItemHeat.set(filled, temp);
        return filled;
    }

    public static ItemStack result(ItemStack mold) {
        Metal metal = getMetal(mold);
        if (metal == null) return null;
        ToolType type = type(mold);
        if (type == null) return Recipes.ingot(metal);
        return new ItemStack(
            PItems.heads.get(type),
            1,
            PMaterial.of(metal)
                .ordinal());
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return getMetal(stack) == null ? 16 : 1;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        Metal metal = getMetal(stack);
        if (metal == null || world.isRemote || ItemHeat.get(stack) > metal.melting * 0.8F) return stack;

        ItemStack result = result(stack);
        ItemHeat.set(result, ItemHeat.get(stack));
        ItemStack empty = world.rand.nextInt(10) == 0 ? null : new ItemStack(this, 1, stack.getItemDamage());
        if (empty == null) {
            world.playSoundAtEntity(player, "dig.glass", 0.6F, 0.8F);
            return result;
        }
        if (!player.inventory.addItemStackToInventory(result)) player.dropPlayerItemWithRandomChoice(result, false);
        if (!player.inventory.addItemStackToInventory(empty)) return empty;
        stack.stackSize = 0;
        player.inventoryContainer.detectAndSendChanges();
        return stack;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocal("mold.primordium." + name(stack.getItemDamage()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Metal metal = getMetal(stack);
        if (metal == null) return;
        list.add(EnumChatFormatting.GOLD + metal.getName());
        boolean liquid = ItemHeat.get(stack) > metal.melting * 0.8F;
        list.add(StatCollector.translateToLocal(liquid ? "tip.primordium.cooling" : "tip.primordium.take_out"));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i <= ToolType.values().length; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        int count = ToolType.values().length + 1;
        base = new IIcon[count];
        filled = new IIcon[count][Metal.values().length];
        for (int i = 0; i < count; i++) {
            base[i] = register.registerIcon(Primordium.MODID + ":mold_" + name(i));
            for (Metal metal : Metal.values()) if (i == 0 || metal.isToolMetal()) filled[i][metal.ordinal()] = register
                .registerIcon(Primordium.MODID + ":mold_" + name(i) + "_" + metal.id());
        }
        itemIcon = base[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return getIcon(stack, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        int meta = Math.min(stack.getItemDamage(), base.length - 1);
        Metal metal = getMetal(stack);
        return metal != null && filled[meta][metal.ordinal()] != null ? filled[meta][metal.ordinal()] : base[meta];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return base[Math.min(meta, base.length - 1)];
    }
}
