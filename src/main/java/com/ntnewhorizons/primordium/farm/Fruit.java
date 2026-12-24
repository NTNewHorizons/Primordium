package com.ntnewhorizons.primordium.farm;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.item.PItems;

/** Trees first, bushes after them. The months count from January. */
public enum Fruit {

    CHERRY(true, 5, 0xC01830),
    PLUM(true, 6, 0x6A2A6A),
    LEMON(true, 7, 0xF0E040),
    BANANA(true, 8, 0xF4D83A),
    PEACH(true, 8, 0xF0A070),
    RED_APPLE(true, 9, 0xD02828),
    GREEN_APPLE(true, 9, 0x8CC83C),
    OLIVE(true, 9, 0x6A7A30),
    ORANGE(true, 10, 0xF08A20),
    PAPAYA(true, 6, 0xE89048),
    DATE(true, 10, 0x7A4A20),
    COCONUT(true, 7, 0x6A4A30),
    FIG(true, 7, 0x583058),
    STRAWBERRY(false, 5, 0xE02838),
    GOOSEBERRY(false, 6, 0xA8C860),
    BLACKBERRY(false, 7, 0x282038),
    RASPBERRY(false, 6, 0xD83860),
    CLOUDBERRY(false, 7, 0xF0A040),
    BLUEBERRY(false, 6, 0x3850A8),
    BUNCHBERRY(false, 7, 0xE04028),
    ELDERBERRY(false, 8, 0x302048),
    SNOWBERRY(false, 9, 0xF0F0F0),
    WINTERGREEN(false, 10, 0xC83040),
    CRANBERRY(false, 9, 0xA81830);

    public final boolean tree;
    private final int ripe;
    public final int color;
    public BlockFruit block;

    Fruit(boolean tree, int ripe, int color) {
        this.tree = tree;
        this.ripe = ripe;
        this.color = color;
    }

    public String id() {
        return name().toLowerCase();
    }

    /** 0 bare, 1 flowers, 2 fruit */
    public int stage(int month) {
        int since = (month - ripe + 12) % 12;
        if (since <= 1) return 2;
        return since >= 10 ? 1 : 0;
    }

    public ItemStack getFruit(int count) {
        return this == RED_APPLE ? new ItemStack(Items.apple, count) : PItems.food.stack(id(), count);
    }
}
