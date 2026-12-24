package com.ntnewhorizons.primordium.item;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.player.PrimPlayer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Jug, waterskin, wooden bucket. Holds sips of 250 mB. */
public class ItemDrinkware extends ItemPrim {

    public static final int SIP = 250;
    public final int max;

    public ItemDrinkware(String name, int max) {
        super(name);
        this.max = max;
        setMaxStackSize(1);
    }

    public static int getSips(ItemStack stack) {
        return stack.hasTagCompound() ? stack.stackTagCompound.getInteger("sips") : 0;
    }

    public static Liquid getLiquid(ItemStack stack) {
        return getSips(stack) > 0 ? Liquid.of(stack.stackTagCompound.getInteger("liquid")) : null;
    }

    public static void set(ItemStack stack, Liquid liquid, int sips) {
        if (sips <= 0 || liquid == null) {
            stack.stackTagCompound = null;
            return;
        }
        if (!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
        stack.stackTagCompound.setInteger("liquid", liquid.ordinal());
        stack.stackTagCompound.setInteger("sips", sips);
    }

    public static boolean isSea(World world, int x, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.BEACH);
    }

    /** One sip goes into the dough, the jug stays in the grid */
    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        ItemStack left = stack.copy();
        left.stackSize = 1;
        set(left, getLiquid(stack), getSips(stack) - 1);
        return left;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.drink;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            && world.getBlock(hit.blockX, hit.blockY, hit.blockZ)
                .getMaterial() == Material.water
            && getSips(stack) < max) {
            Liquid liquid = isSea(world, hit.blockX, hit.blockZ) ? Liquid.SALT_WATER : Liquid.WATER;
            if (!world.isRemote && (getLiquid(stack) == null || getLiquid(stack) == liquid)) {
                set(stack, liquid, max);
                world.playSoundAtEntity(player, "random.splash", 0.3F, 1.5F);
                player.inventoryContainer.detectAndSendChanges();
            }
            return stack;
        }
        if (getSips(stack) > 0) player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        Liquid liquid = getLiquid(stack);
        if (world.isRemote || liquid == null) return stack;
        PrimPlayer data = PrimPlayer.get(player);
        data.drink(liquid.water);
        data.drunk = Math.min(20000, data.drunk + liquid.alcohol);
        set(stack, liquid, getSips(stack) - 1);
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        Liquid liquid = getLiquid(stack);
        list.add(
            liquid == null ? StatCollector.translateToLocal("tip.primordium.empty")
                : liquid.getName() + " " + getSips(stack) + "/" + max);
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return getSips(stack) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1 - getSips(stack) / (double) max;
    }
}
