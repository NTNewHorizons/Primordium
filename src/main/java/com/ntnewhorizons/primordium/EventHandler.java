package com.ntnewhorizons.primordium;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.ntnewhorizons.primordium.block.BlockCharcoal;
import com.ntnewhorizons.primordium.block.BlockLogPile;
import com.ntnewhorizons.primordium.block.BlockTile;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.ItemKnappable;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PrimAxe;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.recipe.Firing;
import com.ntnewhorizons.primordium.recipe.Recipes;
import com.ntnewhorizons.primordium.recipe.Smelting;
import com.ntnewhorizons.primordium.tile.TileAnvil;
import com.ntnewhorizons.primordium.tile.TileLogPile;
import com.ntnewhorizons.primordium.tile.TilePitKiln;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class EventHandler {

    private static final int MAX_TREE = 256;

    private boolean felling;

    @SubscribeEvent
    public void onClick(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        World world = event.world;
        if (held == null) return;

        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR) {
            // our own rocks do this themselves
            if (!(held.getItem() instanceof ItemKnappable)) ItemKnappable.openKnapping(held, world, player);
            return;
        }
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        if (event.face != 1) return;

        int x = event.x;
        int y = event.y;
        int z = event.z;
        if (TileAnvil.isHammer(held) && world.getBlock(x, y, z) == Blocks.stone && world.isAirBlock(x, y + 1, z)) {
            if (!world.isRemote) {
                world.setBlock(x, y, z, PBlocks.anvilStone);
                held.damageItem(1, player);
            }
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "dig.stone", 1F, 0.7F);
            Primordium.proxy.takeClick(event);
            return;
        }
        if (BlockCharcoal.isCharcoal(held) && (player.isSneaking() || BlockTile.walled(world, x, y + 1, z))
            && PBlocks.charcoal.start(world, x, y, z, held, player)) {
            Primordium.proxy.takeClick(event);
            return;
        }
        if (!player.isSneaking()) return;
        boolean onPile = world.getBlock(x, y, z) == PBlocks.logPile && Recipes.isLog(held);
        if (onPile && (world.isRemote || ((TileLogPile) world.getTileEntity(x, y, z)).add(held))) {
            player.inventoryContainer.detectAndSendChanges();
            Primordium.proxy.takeClick(event);
            return;
        }
        boolean fullPile = onPile && (world.getBlockMetadata(x, y, z) & ~BlockLogPile.TURNED) == 3;
        if (!world.isAirBlock(x, y + 1, z) || !fullPile && !BlockTile.solid(world, x, y, z)) return;

        if (Firing.accepts(held) && BlockTile.walled(world, x, y + 1, z)) {
            if (!world.isRemote) {
                world.setBlock(x, y + 1, z, PBlocks.pitKiln);
                ((TilePitKiln) world.getTileEntity(x, y + 1, z)).click(player, held, 0, 0);
            }
            Primordium.proxy.takeClick(event);
        } else if (Recipes.isLog(held)) {
            if (!world.isRemote) {
                // the ends of the logs face the player
                int facing = MathHelper.floor_double(player.rotationYaw * 4F / 360F + 0.5) & 1;
                world.setBlock(x, y + 1, z, PBlocks.logPile, facing * BlockLogPile.TURNED, 3);
                ((TileLogPile) world.getTileEntity(x, y + 1, z)).add(held);
                player.inventoryContainer.detectAndSendChanges();
            }
            Primordium.proxy.takeClick(event);
        }
    }

    /** Hot things dropped into water */
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote || event.world.getTotalWorldTime() % 10 != 0)
            return;
        for (Object o : event.world.loadedEntityList) {
            if (!(o instanceof EntityItem)) continue;
            EntityItem entity = (EntityItem) o;
            // isInWater() doesn't see things that lie on the bottom
            if (event.world
                .getBlock(
                    MathHelper.floor_double(entity.posX),
                    MathHelper.floor_double(entity.posY),
                    MathHelper.floor_double(entity.posZ))
                .getMaterial() != Material.water) continue;
            ItemStack stack = entity.getEntityItem();
            if (ItemHeat.quench(stack, event.world, entity.posX, entity.posY, entity.posZ))
                entity.setEntityItemStack(stack);
        }
    }

    private static boolean isAxe(ItemStack stack) {
        return stack != null && stack.getItem()
            .getToolClasses(stack)
            .contains("axe");
    }

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!Config.logsNeedAxe || event.block.getMaterial() != Material.wood
            || !event.block.isWood(event.entityPlayer.worldObj, event.x, event.y, event.z)) return;
        ItemStack held = event.entityPlayer.getHeldItem();
        // modded axes don't always set a tool class, being fast on wood is enough
        if (isAxe(held) || held != null && held.getItem()
            .getDigSpeed(held, event.block, event.metadata) > 1.5F) return;
        event.newSpeed = 0;
        event.setCanceled(true);
    }

    private static boolean isKnife(ItemStack stack) {
        return stack != null && stack.getItem() instanceof IPrimTool
            && ((IPrimTool) stack.getItem()).getType() == ToolType.KNIFE;
    }

    /** The upper half of tall grass is gone before the game asks for its drops */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreakTop(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (event.world.isRemote || player == null
            || player.capabilities.isCreativeMode
            || event.block != Blocks.double_plant
            || !BlockDoublePlant.func_149887_c(event.blockMetadata)
            || event.world.getBlock(event.x, event.y - 1, event.z) != event.block
            || !isKnife(player.getHeldItem())) return;
        BlockTile.drop(event.world, event.x, event.y, event.z, new ItemStack(PItems.straw, 2));
        player.getHeldItem()
            .damageItem(1, player);
    }

    @SubscribeEvent
    public void onDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.harvester == null || event.isSilkTouching) return;
        ItemStack held = event.harvester.getHeldItem();
        if (event.block.isLeaves(event.world, event.x, event.y, event.z)) {
            if (event.world.rand.nextInt(8) == 0) event.drops.add(new ItemStack(Items.stick));
            return;
        }
        boolean grass = event.block == Blocks.tallgrass || event.block == Blocks.double_plant
            || event.block == Blocks.deadbush;
        if (grass && isKnife(held)) {
            event.drops.add(new ItemStack(PItems.straw, event.block == Blocks.double_plant ? 2 : 1));
            held.damageItem(1, event.harvester);
        }
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (felling || !Config.fellTrees
            || event.world.isRemote
            || player == null
            || player instanceof FakePlayer
            || player.isSneaking()) return;
        if (Loader.isModLoaded("SmartTreeFelling")) return;
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof PrimAxe)
            || !event.block.isWood(event.world, event.x, event.y, event.z)) return;

        felling = true;
        try {
            fell(event.world, event.x, event.y, event.z, event.block, player);
        } finally {
            felling = false;
        }
    }

    private void fell(World world, int x, int y, int z, Block log, EntityPlayer player) {
        Set<ChunkCoordinates> seen = new HashSet<>();
        ArrayDeque<ChunkCoordinates> queue = new ArrayDeque<>();
        ChunkCoordinates start = new ChunkCoordinates(x, y, z);
        seen.add(start);
        queue.add(start);
        boolean leaves = false;
        while (!queue.isEmpty() && seen.size() < MAX_TREE) {
            ChunkCoordinates at = queue.poll();
            for (int i = 0; i < 27; i++) {
                ChunkCoordinates next = new ChunkCoordinates(
                    at.posX + i % 3 - 1,
                    at.posY + i / 9,
                    at.posZ + i / 3 % 3 - 1);
                Block block = world.getBlock(next.posX, next.posY, next.posZ);
                if (block.isLeaves(world, next.posX, next.posY, next.posZ)) leaves = true;
                if (block == log && seen.add(next)) queue.add(next);
            }
        }
        if (!leaves) return;
        for (ChunkCoordinates pos : seen) {
            if (pos.equals(start)) continue;
            ItemStack held = player.getHeldItem();
            if (held == null) return;
            int meta = world.getBlockMetadata(pos.posX, pos.posY, pos.posZ);
            world.setBlockToAir(pos.posX, pos.posY, pos.posZ);
            log.harvestBlock(world, player, pos.posX, pos.posY, pos.posZ, meta);
            held.damageItem(1, player);
            if (held.stackSize <= 0) player.destroyCurrentEquippedItem();
        }
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        float temp = ItemHeat.get(event.itemStack);
        if (temp > 0) event.toolTip.add(ItemHeat.describe(temp));
        String tip = BlockCharcoal.isCharcoal(event.itemStack) ? "tip.primordium.charcoal"
            : event.itemStack.getItem() == PItems.grill || event.itemStack.getItem() == PItems.pot
                ? "tip.primordium.campfire_part"
                : Smelting.isWeakFurnace(event.itemStack) ? "tip.primordium.weak_furnace"
                    : Smelting.isTooHard(event.itemStack) ? "tip.primordium.hard_ore" : null;
        if (tip != null) event.toolTip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(tip));
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.worldObj.isRemote || event.player.ticksExisted % 40 != 0)
            return;
        for (ItemStack stack : event.player.inventory.mainInventory) ItemHeat.clearIfCold(stack);
    }
}
