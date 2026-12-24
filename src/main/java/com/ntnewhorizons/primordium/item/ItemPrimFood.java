package com.ntnewhorizons.primordium.item;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.player.PrimPlayer;
import com.ntnewhorizons.primordium.tile.TileMachine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Every food of the mod, one metadata each */
public class ItemPrimFood extends ItemFood {

    /** hunger, saturation in tenths, days until it rots, water */
    private static final Map<String, int[]> FOODS = new LinkedHashMap<>();

    static {
        add(0, 0, 0, 0, "rotten_food");
        for (String grain : new String[] { "barley", "rye", "oat", "rice", "maize" })
            add(1, 1, 60, 0, grain + "_grain");
        for (String grain : new String[] { "wheat", "barley", "rye", "oat", "rice", "maize" })
            add(0, 0, 40, 0, grain + "_flour");
        for (String grain : new String[] { "wheat", "barley", "rye", "oat", "rice", "maize" })
            add(1, 1, 5, 0, grain + "_dough");
        for (String grain : new String[] { "barley", "rye", "oat", "rice", "maize" })
            add(5, 6, 10, 0, grain + "_bread");
        add(2, 3, 12, 2, "tomato", "onion", "cabbage", "yellow_pepper", "red_pepper", "squash", "beet", "radish");
        add(1, 2, 30, 0, "garlic", "soybean", "green_bean", "black_eyed_pea", "lentil", "peanut", "cassava");
        add(
            3,
            3,
            12,
            2,
            "cherry",
            "plum",
            "lemon",
            "banana",
            "peach",
            "green_apple",
            "olive",
            "orange",
            "papaya",
            "date",
            "coconut",
            "fig",
            "grape");
        add(
            2,
            2,
            8,
            1,
            "strawberry",
            "gooseberry",
            "blackberry",
            "raspberry",
            "cloudberry",
            "blueberry",
            "bunchberry",
            "elderberry",
            "snowberry",
            "wintergreen",
            "cranberry");
        add(2, 2, 4, 0, "shellfish", "lobster");
        add(6, 7, 6, 0, "cooked_shellfish", "cooked_lobster");
        add(4, 7, 40, 0, "cheese");
        add(4, 6, 8, 0, "boiled_egg", "boiled_potato", "boiled_vegetables", "cooked_rice", "roasted_peanut");
        add(8, 9, 6, 4, "vegetable_soup", "meat_stew", "fruit_salad", "vegetable_salad");
        add(9, 9, 8, 0, "sandwich");
        add(4, 5, 0, 0, "jam", "honey", "pickles");
        add(2, 2, 60, 0, "sauerkraut");
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;
    private final String[] names = FOODS.keySet()
        .toArray(new String[0]);

    public ItemPrimFood() {
        super(1, 0.1F, false);
        setHasSubtypes(true);
        setUnlocalizedName(Primordium.MODID + ".food");
        setCreativeTab(Primordium.TAB);
    }

    private static void add(int hunger, int saturation, int days, int water, String... names) {
        for (String name : names) FOODS.put(name, new int[] { hunger, saturation, days, water });
    }

    public static boolean isFood(String name) {
        return FOODS.containsKey(name);
    }

    public String name(ItemStack stack) {
        return names[stack.getItemDamage() < names.length ? stack.getItemDamage() : 0];
    }

    public ItemStack stack(String name, int count) {
        for (int i = 0; i < names.length; i++) if (names[i].equals(name)) return new ItemStack(this, count, i);
        throw new IllegalArgumentException(name);
    }

    public int life(ItemStack stack) {
        return FOODS.get(name(stack))[2];
    }

    @Override
    public int func_150905_g(ItemStack stack) {
        return FOODS.get(name(stack))[0];
    }

    @Override
    public float func_150906_h(ItemStack stack) {
        return FOODS.get(name(stack))[1] / 10F;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return func_150905_g(stack) == 0 && !name(stack).equals("rotten_food") ? stack
            : super.onItemRightClick(stack, world, player);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return;
        String name = name(stack);
        PrimPlayer.get(player)
            .drink(FOODS.get(name)[3]);
        if (name.equals("rotten_food")) {
            player.addPotionEffect(new PotionEffect(Potion.hunger.id, 600, 1));
            player.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
        }
        if (name.endsWith("soup") || name.endsWith("stew") || name.endsWith("salad"))
            TileMachine.give(player, new ItemStack(Items.bowl));
        if (name.equals("jam") || name.equals("pickles") || name.equals("honey"))
            TileMachine.give(player, new ItemStack(PItems.jar));
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.primordium.food." + name(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < names.length; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[names.length];
        for (int i = 0; i < names.length; i++) icons[i] = register.registerIcon(Primordium.MODID + ":food_" + names[i]);
        itemIcon = icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icons[meta < icons.length ? meta : 0];
    }

}
