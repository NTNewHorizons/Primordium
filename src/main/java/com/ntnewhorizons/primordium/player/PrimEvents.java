package com.ntnewhorizons.primordium.player;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.entity.EntityThrownItem;
import com.ntnewhorizons.primordium.farm.Farming;
import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.item.ItemShield;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.Sizes;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.net.Net;
import com.ntnewhorizons.primordium.net.PacketPlace;
import com.ntnewhorizons.primordium.net.PacketStatus;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.world.CaveIn;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Water, food, fighting and digging */
public class PrimEvents {

    @SubscribeEvent
    public void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer)
            event.entity.registerExtendedProperties(PrimPlayer.ID, new PrimPlayer());
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        if (event.wasDeath) return;
        PrimPlayer.get(event.entityPlayer).water = PrimPlayer.get(event.original).water;
        PrimPlayer.get(event.entityPlayer).drunk = PrimPlayer.get(event.original).drunk;
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.worldObj.isRemote) return;
        PrimPlayer data = PrimPlayer.get(player);
        if (data == null) return;
        if (player.ticksExisted % 20 == 0) {
            data.tick(player);
            int heavy = 0;
            for (ItemStack stack : player.inventory.mainInventory) if (Sizes.isHeavy(stack)) heavy += stack.stackSize;
            if (heavy > 0 && !player.capabilities.isCreativeMode)
                player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 30, heavy > 1 ? 3 : 0, true));
        }
        if (player.ticksExisted % 5 == 0 && player instanceof EntityPlayerMP) {
            PacketStatus packet = new PacketStatus();
            packet.water = data.water;
            packet.drunk = data.drunk;
            packet.soil = Farming.look(player);
            Net.WRAPPER.sendTo(packet, (EntityPlayerMP) player);
        }
        if (player.ticksExisted % 40 != 0) return;
        Set<IInventory> open = new HashSet<>();
        open.add(player.inventory);
        for (Object slot : player.openContainer.inventorySlots) if (((Slot) slot).inventory != null
            && !(((Slot) slot).inventory instanceof net.minecraft.inventory.InventoryCraftResult)
            && !(((Slot) slot).inventory instanceof net.minecraft.inventory.InventoryCrafting))
            open.add(((Slot) slot).inventory);
        for (IInventory inv : open) {
            FoodRot.update(inv);
            FoodRot.attractPests(inv, player);
            if (Config.chestRules) Sizes.keepOut(inv, player);
        }
        Progress.check(player);
    }

    /** Drinks from the water the player looks at */
    public static boolean drinkFromWorld(EntityPlayer player) {
        if (!Config.thirst || player.getHeldItem() != null) return false;
        Vec3 eye = Vec3.createVectorHelper(
            player.posX,
            player.posY + (player.worldObj.isRemote ? 0 : player.getEyeHeight()),
            player.posZ);
        Vec3 look = player.getLookVec();
        MovingObjectPosition hit = player.worldObj
            .rayTraceBlocks(eye, eye.addVector(look.xCoord * 4, look.yCoord * 4, look.zCoord * 4), true);
        if (hit == null || player.worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ)
            .getMaterial() != Material.water) return false;
        PrimPlayer data = PrimPlayer.get(player);
        if (player.worldObj.isRemote || data.water >= PrimPlayer.MAX - 0.5F) return true;
        boolean sea = ItemDrinkware.isSea(player.worldObj, hit.blockX, hit.blockZ);
        data.drink(sea ? -0.5F : 2);
        player.worldObj.playSoundAtEntity(player, "random.drink", 0.4F, 1F);
        return true;
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        World world = event.world;
        ItemStack held = player.getHeldItem();
        if (event.action == PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) return;
        if (held == null) {
            // the server never hears about a click into the air with an empty hand
            if (world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR) {
                if (drinkFromWorld(player)) Net.WRAPPER.sendToServer(new PacketPlace(0, -1, 0));
            } else if (!world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
                drinkFromWorld(player);
            }
            return;
        }
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        if (world.getBlock(event.x, event.y, event.z) == Blocks.farmland
            && Farming.fertilize(world, event.x, event.y, event.z, held, player)) {
            com.ntnewhorizons.primordium.Primordium.proxy.takeClick(event);
        } else if (player.isSneaking() && event.face == 1
            && Recipes.isIngot(held)
            && world.isAirBlock(event.x, event.y + 1, event.z)
            && World.doesBlockHaveSolidTopSurface(world, event.x, event.y, event.z)) {
                com.ntnewhorizons.primordium.Primordium.proxy.takeClick(event);
                if (world.isRemote) return;
                world.setBlock(event.x, event.y + 1, event.z, PBlocks.ingotPile);
                ((com.ntnewhorizons.primordium.tile.TileMachine) world.getTileEntity(event.x, event.y + 1, event.z))
                    .click(player, held, 1, 0, 0, 0);
                if (held.stackSize <= 0) player.inventory.mainInventory[player.inventory.currentItem] = null;
                player.inventoryContainer.detectAndSendChanges();
            }
    }

    @SubscribeEvent
    public void onFinish(PlayerUseItemEvent.Finish event) {
        if (event.entityPlayer.worldObj.isRemote || event.item == null || event.item.getItem() instanceof ItemDrinkware)
            return;
        boolean drink = event.item.getItemUseAction() == EnumAction.drink;
        if (drink || event.item.getItem() == Items.melon) PrimPlayer.get(event.entityPlayer)
            .drink(drink ? 6 : 2);
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        if (PrimPlayer.get(event.player).drunk < 1200) return;
        StringBuilder text = new StringBuilder();
        for (char c : event.message.toCharArray()) {
            int roll = event.player.getRNG()
                .nextInt(12);
            if (roll == 0) text.append(c)
                .append(c);
            else if (roll == 1 && c == 's') text.append("sh");
            else if (roll != 2) text.append(c);
        }
        event.component = new ChatComponentTranslation(
            "chat.type.text",
            event.player.func_145748_c_(),
            text + " *hic*");
    }

    /** The block is already gone here, so what was above it can come down */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote || event.harvester == null) return;
        Block block = event.block;
        if (block.isWood(event.world, event.x, event.y, event.z) && event.world.rand.nextInt(8) == 0)
            event.drops.add(new ItemStack(PItems.material.get("resin")));
        if (!event.isSilkTouching && (block == Blocks.tallgrass || block == Blocks.double_plant
            || block.isLeaves(event.world, event.x, event.y, event.z))) {
            ItemStack wild = Farming.findWild(block, event.world.rand);
            if (wild != null) event.drops.add(wild);
        }
        if (block == Blocks.stone && event.y < 50 && event.world.rand.nextInt(300) == 0)
            event.drops.add(new ItemStack(PItems.roughGem, 1, event.world.rand.nextInt(11)));
        CaveIn.onMined(event.world, event.x, event.y, event.z, block, event.harvester);
    }

    /** Crushing breaks bones, points slip between them, blades are for flesh */
    private static float getDamageFactor(EntityLivingBase target, LivingHurtEvent event) {
        ToolType type = null;
        ItemStack held = null;
        if (event.source.getSourceOfDamage() instanceof EntityThrownItem)
            held = ((EntityThrownItem) event.source.getSourceOfDamage()).getStack();
        else if (event.source.getSourceOfDamage() instanceof EntityPlayer)
            held = ((EntityPlayer) event.source.getSourceOfDamage()).getHeldItem();
        if (held == null) return 1;
        if (held.getItem() instanceof IPrimTool) type = ((IPrimTool) held.getItem()).getType();
        else if (held.getItem() instanceof ItemSword) type = ToolType.SWORD;
        if (type == null) return 1;
        boolean crush = type == ToolType.MACE || type == ToolType.HAMMER;
        boolean pierce = type == ToolType.JAVELIN || type == ToolType.KNIFE || type == ToolType.PICKAXE;
        if (target instanceof EntitySkeleton) return crush ? 1.5F : pierce ? 0.5F : 0.85F;
        if (target instanceof EntityZombie) return crush ? 0.9F : pierce ? 0.9F : 1.25F;
        if (target instanceof EntitySpider) return crush ? 1.25F : pierce ? 1.25F : 0.9F;
        return 1;
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        event.ammount *= getDamageFactor(event.entityLiving, event);
        if (!(event.entityLiving instanceof EntityPlayer) || event.source.isUnblockable()) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        ItemStack held = player.getHeldItem();
        if (!player.isBlocking() || held == null || !(held.getItem() instanceof ItemShield)) return;
        held.damageItem((int) Math.ceil(event.ammount / 2), player);
        event.ammount *= 0.3F;
        player.worldObj.playSoundAtEntity(player, "random.anvil_land", 0.4F, 1.6F);
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        FoodRot.addTooltip(event.itemStack, event.toolTip);
        if (event.showAdvancedItemTooltips) event.toolTip.add(
            Sizes.of(event.itemStack)
                .getName());
    }
}
