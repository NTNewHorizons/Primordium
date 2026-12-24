package com.ntnewhorizons.primordium.food;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** Casting takes a bait from the inventory, and fish come four times sooner for it */
public class Fishing {

    /** Ticks until a fish shows up */
    private static final String WAIT = "field_146040_ay";
    private static final int EXTRA = 3;
    private final Map<EntityPlayer, EntityFishHook> baited = new WeakHashMap<>();

    public static boolean isBait(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item == Items.rotten_flesh || item == Items.spider_eye
            || item == Items.fish
            || item == PItems.seeds
            || item instanceof ItemSeeds
            || item == PItems.food && (PItems.food.name(stack)
                .equals("shellfish")
                || PItems.food.name(stack)
                    .equals("rotten_food"));
    }

    @SubscribeEvent
    public void onCast(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (event.world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR
            || player.fishEntity != null
            || player.getHeldItem() == null
            || !(player.getHeldItem()
                .getItem() instanceof ItemFishingRod))
            return;
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            if (!isBait(main[i])) continue;
            player.addChatMessage(new ChatComponentTranslation("chat.primordium.bait", main[i].func_151000_E()));
            if (!player.capabilities.isCreativeMode && --main[i].stackSize <= 0) main[i] = null;
            player.inventoryContainer.detectAndSendChanges();
            baited.put(player, null);
            return;
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.worldObj.isRemote || !baited.containsKey(player)) return;
        EntityFishHook hook = player.fishEntity;
        EntityFishHook mine = baited.get(player);
        if (hook == null || mine != null && mine != hook) {
            baited.remove(player);
            return;
        }
        baited.put(player, hook);
        int wait = ReflectionHelper.<Integer, EntityFishHook>getPrivateValue(EntityFishHook.class, hook, WAIT);
        if (wait > EXTRA + 1) ReflectionHelper.setPrivateValue(EntityFishHook.class, hook, wait - EXTRA, WAIT);
    }
}
