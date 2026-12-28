package com.ntnewhorizons.primordium.animal;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.compat.Harvest;
import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Sex, familiarity and pregnancy for the vanilla farm animals. Everything is kept in the animal's own tag. */
public class Animals {

    private static final String TAG = "primordium";
    private static final int WILD_CAP = 35;
    private static final int FOR_WOOL = 10;
    private static final int FOR_MILK = 15;
    private static final int FOR_YOUNG = 30;

    public static boolean isFarm(Object entity) {
        return Config.animals && (entity instanceof EntityCow || entity instanceof EntitySheep
            || entity instanceof EntityPig
            || entity instanceof EntityChicken
            || entity instanceof EntityHorse);
    }

    public static NBTTagCompound data(EntityAnimal animal) {
        NBTTagCompound root = animal.getEntityData();
        if (!root.hasKey(TAG)) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setBoolean("male", animal.worldObj.rand.nextBoolean());
            tag.setBoolean("born", animal.isChild());
            tag.setInteger("fed", -1);
            tag.setInteger("used", -1);
            tag.setInteger("due", -1);
            root.setTag(TAG, tag);
        }
        return root.getCompoundTag(TAG);
    }

    public static boolean isMale(EntityAnimal animal) {
        return data(animal).getBoolean("male");
    }

    public static int getFamiliarity(EntityAnimal animal) {
        return data(animal).getInteger("familiar");
    }

    private static int today(EntityAnimal animal) {
        return (int) (animal.worldObj.getTotalWorldTime() / 24000);
    }

    private static int daysToBirth(EntityAnimal animal) {
        return animal instanceof EntityHorse ? 6
            : animal instanceof EntityCow ? 5 : animal instanceof EntityChicken ? 1 : 3;
    }

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        if (!isFarm(event.target)) return;
        EntityAnimal animal = (EntityAnimal) event.target;
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        boolean remote = player.worldObj.isRemote;
        if (held == null) {
            if (!player.isSneaking()) return;
            event.setCanceled(true);
            if (remote) return;
            if (animal instanceof EntityChicken && !animal.isChild()
                && data(animal).getInteger("used") != today(animal)
                && getFamiliarity(animal) >= FOR_WOOL) {
                data(animal).setInteger("used", today(animal));
                animal.entityDropItem(
                    new ItemStack(
                        Items.feather,
                        1 + player.getRNG()
                            .nextInt(3)),
                    0.3F);
                animal.attackEntityFrom(DamageSource.generic, 1);
            }
            player.addChatMessage(describe(animal));
            return;
        }
        if (animal.isBreedingItem(held) || Harvest.isFeed(animal, held)) {
            event.setCanceled(true);
            if (!remote) feed(animal, player, held);
            return;
        }
        boolean milk = animal instanceof EntityCow && held.getItem() == Items.bucket;
        boolean wool = animal instanceof EntitySheep && held.getItem() instanceof ItemShears;
        if (animal instanceof EntityMooshroom || !milk && !wool || animal.isChild()) return;
        String problem = null;
        if (milk && isMale(animal)) problem = "male";
        else if (getFamiliarity(animal) < (milk ? FOR_MILK : FOR_WOOL)) problem = "wild";
        else if (milk && data(animal).getInteger("used") == today(animal)) problem = "tomorrow";
        if (problem != null) {
            event.setCanceled(true);
            if (!remote) player.addChatMessage(new ChatComponentTranslation("chat.primordium.animal." + problem));
        } else if (milk && !remote) {
            data(animal).setInteger("used", today(animal));
        }
    }

    private static void feed(EntityAnimal animal, EntityPlayer player, ItemStack held) {
        NBTTagCompound data = data(animal);
        if (data.getInteger("fed") == today(animal)) {
            player.addChatMessage(new ChatComponentTranslation("chat.primordium.animal.fed"));
            return;
        }
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0)
            player.inventory.mainInventory[player.inventory.currentItem] = null;
        data.setInteger("fed", today(animal));
        int cap = data.getBoolean("born") ? 100 : WILD_CAP;
        data.setInteger("familiar", Math.min(cap, Math.max(data.getInteger("familiar"), 0) + 8));
        animal.heal(4);
        animal.worldObj.setEntityState(animal, (byte) 18);
        animal.func_110163_bv();
        tryBreed(animal);
    }

    /** A fed, tame pair next to each other is enough */
    private static void tryBreed(EntityAnimal animal) {
        if (animal.isChild() || getFamiliarity(animal) < FOR_YOUNG) return;
        List<EntityAnimal> near = animal.worldObj
            .getEntitiesWithinAABB(EntityAnimal.class, animal.boundingBox.expand(8, 4, 8));
        for (EntityAnimal other : near) {
            if (other == animal || other.getClass() != animal.getClass()
                || other.isChild()
                || getFamiliarity(other) < FOR_YOUNG
                || isMale(other) == isMale(animal)
                || data(other).getInteger("fed") < today(animal) - 1) continue;
            EntityAnimal mother = isMale(animal) ? other : animal;
            if (data(mother).getInteger("due") >= 0) continue;
            data(mother).setInteger("due", today(animal) + daysToBirth(animal));
            return;
        }
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.entity.worldObj.isRemote || event.entity.ticksExisted % 100 != 0 || !isFarm(event.entity)) return;
        EntityAnimal animal = (EntityAnimal) event.entity;
        int due = data(animal).getInteger("due");
        if (due < 0 || today(animal) < due) return;
        data(animal).setInteger("due", -1);
        int young = animal instanceof EntityPig ? 2 + animal.worldObj.rand.nextInt(3) : 1;
        for (int i = 0; i < young; i++) {
            EntityAgeable child = animal.createChild(animal);
            if (child == null) return;
            child.setGrowingAge(-24000 * Config.growDays);
            child.setLocationAndAngles(animal.posX, animal.posY, animal.posZ, 0, 0);
            animal.worldObj.spawnEntityInWorld(child);
            data((EntityAnimal) child).setBoolean("born", true);
            data((EntityAnimal) child).setInteger("familiar", getFamiliarity(animal) / 2);
        }
    }

    public static IChatComponent describe(EntityAnimal animal) {
        int due = data(animal).getInteger("due");
        return new ChatComponentTranslation(
            due >= 0 ? "chat.primordium.animal.pregnant" : "chat.primordium.animal.info",
            new ChatComponentTranslation("chat.primordium.animal.sex." + (isMale(animal) ? "male" : "female")),
            getFamiliarity(animal),
            Math.max(0, due - today(animal)));
    }

    /** As much as a cow gives, dead horses have nothing on their bones */
    @SubscribeEvent
    public void onHorseDrops(LivingDropsEvent event) {
        if (!(event.entityLiving instanceof EntityHorse) || event.entity.worldObj.isRemote
            || event.entityLiving.isChild()
            || ((EntityHorse) event.entityLiving).getHorseType() > 2) return;
        Random rand = event.entity.worldObj.rand;
        int count = 1 + rand.nextInt(3) + rand.nextInt(1 + Math.max(0, event.lootingLevel));
        drop(event, new ItemStack(event.entity.isBurning() ? PItems.cookedHorseMeat : PItems.horseMeat, count));
    }

    @SubscribeEvent
    public void onCowDrops(LivingDropsEvent event) {
        if (!(event.entityLiving instanceof EntityCow) || event.entity.worldObj.isRemote
            || event.entityLiving.isChild()
            || event.entity.worldObj.rand.nextInt(3) != 0) return;
        drop(event, new ItemStack(PItems.material.get("horn")));
    }

    /** Leather has to be made, animals and monsters only leave a raw hide */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrops(LivingDropsEvent event) {
        if (!Config.hides || event.entityLiving instanceof EntityPlayer || event.entity.worldObj.isRemote) return;
        if (!(event.entityLiving instanceof EntityAnimal)) {
            hideLeather(event);
            return;
        }
        for (int i = event.drops.size() - 1; i >= 0; i--) if (event.drops.get(i)
            .getEntityItem()
            .getItem() == Items.leather) event.drops.remove(i);
        if (event.entityLiving.isChild()) return;
        String size = event.entity instanceof EntityCow || event.entity instanceof EntityHorse ? "large"
            : event.entity instanceof EntitySheep || event.entity instanceof EntityPig ? "medium"
                : event.entity instanceof EntityWolf ? "small" : null;
        if (size != null) drop(event, new ItemStack(PItems.material.get("raw_hide_" + size)));
    }

    /** Special Mobs has creepers and spiders that drop leather */
    private static void hideLeather(LivingDropsEvent event) {
        for (EntityItem drop : event.drops) {
            ItemStack stack = drop.getEntityItem();
            if (stack != null && stack.getItem() == Items.leather)
                drop.setEntityItemStack(new ItemStack(PItems.material.get("raw_hide_small"), stack.stackSize));
        }
    }

    private static void drop(LivingDropsEvent event, ItemStack stack) {
        event.drops
            .add(new EntityItem(event.entity.worldObj, event.entity.posX, event.entity.posY, event.entity.posZ, stack));
    }
}
