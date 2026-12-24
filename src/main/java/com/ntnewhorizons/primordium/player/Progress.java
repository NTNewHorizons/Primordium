package com.ntnewhorizons.primordium.player;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraftforge.common.AchievementPage;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.recipe.Recipes;

/** Achievements, all of them for having something in the inventory */
public class Progress {

    private static final Map<Achievement, Predicate<ItemStack>> ALL = new LinkedHashMap<>();

    private static Achievement add(String name, int x, int y, Object icon, Achievement parent,
        Predicate<ItemStack> has) {
        ItemStack stack = icon instanceof ItemStack ? (ItemStack) icon
            : icon instanceof Block ? new ItemStack((Block) icon) : new ItemStack((Item) icon);
        Achievement achievement = new Achievement(
            "achievement.primordium." + name,
            "primordium." + name,
            x,
            y,
            stack,
            parent);
        if (parent == null) achievement.initIndependentStat();
        achievement.registerStat();
        ALL.put(achievement, has == null ? s -> s.getItem() == stack.getItem() : has);
        return achievement;
    }

    private static Item tool(PMaterial material, ToolType type) {
        return PItems.tools.get(material)
            .get(type);
    }

    private static Predicate<ItemStack> madeOf(PMaterial material) {
        return s -> PItems.tools.get(material)
            .containsValue(s.getItem());
    }

    public static void register() {
        Achievement rock = add("rock", 0, 0, PItems.rock, null, null);
        Achievement tool = add(
            "tool",
            2,
            0,
            tool(PMaterial.STONE, ToolType.KNIFE),
            rock,
            s -> s.getItem() instanceof IPrimTool);
        Achievement torch = add("torch", 2, -2, PBlocks.torch, rock, null);
        Achievement vessel = add("vessel", 4, 0, PItems.vessel, tool, null);
        add("leather", 4, -2, Items.leather, tool, null);
        add(
            "cheese",
            6,
            -2,
            PItems.food.stack("cheese", 1),
            vessel,
            s -> s.isItemEqual(PItems.food.stack("cheese", 1)));
        Achievement copper = add(
            "copper",
            6,
            0,
            tool(PMaterial.COPPER, ToolType.PICKAXE),
            vessel,
            madeOf(PMaterial.COPPER));
        Achievement bronze = add(
            "bronze",
            8,
            0,
            tool(PMaterial.BRONZE, ToolType.PICKAXE),
            copper,
            madeOf(PMaterial.BRONZE));
        add("millstone", 8, 2, PBlocks.millstone, bronze, null);
        Achievement bloom = add("bloom", 10, 0, PItems.bloom, bronze, null);
        Achievement iron = add("iron", 10, 2, Items.iron_ingot, bloom, null);
        add(
            "steel",
            12,
            2,
            tool(PMaterial.STEEL, ToolType.SWORD),
            iron,
            s -> Recipes.isOre(s, "ingotSteel") || madeOf(PMaterial.STEEL).test(s));
        add("glass", 6, 2, PItems.blowpipe, vessel, s -> s.getItem() == PItems.jar || s.getItem() == PItems.lens);
        add("gem", 8, -2, PItems.gem, copper, null);
        AchievementPage.registerAchievementPage(
            new AchievementPage(
                "Primordium",
                ALL.keySet()
                    .toArray(new Achievement[0])));
        // the torch only hangs on the rock, nothing needs it
        torch.setSpecial();
    }

    public static void check(EntityPlayer player) {
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack == null) continue;
            for (Map.Entry<Achievement, Predicate<ItemStack>> entry : ALL.entrySet()) if (entry.getValue()
                .test(stack)) player.triggerAchievement(entry.getKey());
        }
    }
}
