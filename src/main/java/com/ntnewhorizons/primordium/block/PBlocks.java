package com.ntnewhorizons.primordium.block;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.ntnewhorizons.primordium.building.Simple;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.tile.TileAnvil;
import com.ntnewhorizons.primordium.tile.TileBarrel;
import com.ntnewhorizons.primordium.tile.TileBlastFurnace;
import com.ntnewhorizons.primordium.tile.TileBloomery;
import com.ntnewhorizons.primordium.tile.TileCampfire;
import com.ntnewhorizons.primordium.tile.TileCrucible;
import com.ntnewhorizons.primordium.tile.TileForge;
import com.ntnewhorizons.primordium.tile.TileLogPile;
import com.ntnewhorizons.primordium.tile.TileMoldTable;
import com.ntnewhorizons.primordium.tile.TilePitKiln;
import com.ntnewhorizons.primordium.tile.TileQuern;
import com.ntnewhorizons.primordium.tile.TileSluice;

import cpw.mods.fml.common.registry.GameRegistry;

public class PBlocks {

    public static BlockPitKiln pitKiln;
    public static BlockCampfire campfire;
    public static BlockLogPile logPile;
    public static BlockCharcoal charcoal;
    public static BlockForge forge;
    public static Block bellows;
    public static Block anvilStone;
    public static BlockBloomery bloomery;
    public static Block crucible;
    public static Block channel;
    public static Block moldTable;
    public static Block blastFurnace;
    public static Block fireBricks;
    public static Block barrel;
    public static Block quern;
    public static Block sluice;
    public static Block spear;
    public static Block torch;
    public static Block torchOut;
    public static Block thatch;
    public static BlockStrawBed strawBed;
    public static Block groundRock;
    public static Block groundStick;
    public static final Map<PMaterial, Block> anvils = new EnumMap<>(PMaterial.class);
    /** By the ore names of {@link PItems#ORES} */
    public static final Map<String, Block> groundOres = new HashMap<>();

    public static void register() {
        pitKiln = add(new BlockPitKiln(), "pit_kiln");
        campfire = add(new BlockCampfire(), "campfire");
        logPile = add(new BlockLogPile(), "log_pile");
        charcoal = add(new BlockCharcoal(), "charcoal_pile");
        forge = add(new BlockForge(), "forge");
        bellows = add(new BlockBellows(), "bellows");
        anvilStone = add(new BlockStoneAnvil(), "anvil_stone");
        for (PMaterial material : PMaterial.values()) if (material != PMaterial.STONE) anvils.put(
            material,
            add(new BlockMetalAnvil(material.id(), material.metal.anvilTier() + 1), "anvil_" + material.id()));
        bloomery = add(new BlockBloomery(), "bloomery");
        crucible = add(
            new BlockMachine("crucible", Material.rock, TileCrucible::new).bounds(0.1, 0, 0.1, 0.9, 0.9, 0.9),
            "crucible");
        channel = add(new BlockChannel(), "channel");
        moldTable = add(
            new BlockMachine("mold_table", Material.rock, TileMoldTable::new).bounds(0, 0, 0, 1, 0.5, 1),
            "mold_table");
        blastFurnace = add(
            new BlockMachine("blast_furnace", Material.rock, TileBlastFurnace::new).withFront()
                .glow(14),
            "blast_furnace");
        fireBricks = add(
            new BlockPrim("fire_bricks", Material.rock).setHardness(2F)
                .setResistance(15F),
            "fire_bricks");
        barrel = add(new BlockMachine("barrel", Material.wood, TileBarrel::new), "barrel");
        quern = add(new BlockMachine("quern", Material.rock, TileQuern::new).bounds(0, 0, 0, 1, 0.75, 1), "quern");
        sluice = add(new BlockMachine("sluice", Material.wood, TileSluice::new).bounds(0, 0, 0, 1, 0.5, 1), "sluice");
        spear = add(new Simple.Spear(), "planted_spear");
        torch = add(new Simple.Torch(true), "torch");
        torchOut = add(new Simple.Torch(false), "torch_out");
        thatch = add(new Simple.Thatch(), "thatch");
        strawBed = add(new BlockStrawBed(), "straw_bed");
        groundRock = add(new BlockGroundStone("rock", new ItemStack(PItems.rock)), "ground_rock");
        groundStick = add(new BlockGroundStone("stick", new ItemStack(Items.stick)), "ground_stick");
        for (String ore : PItems.ORES) if (!ore.equals("tin"))
            groundOres.put(ore, add(new BlockGroundStone(ore, PItems.smallOre.stack(ore, 1)), "ground_" + ore));

        tile(TilePitKiln.class, "pit_kiln");
        tile(TileCampfire.class, "campfire");
        tile(TileLogPile.class, "log_pile");
        tile(TileForge.class, "forge");
        tile(TileAnvil.class, "anvil");
        tile(TileBloomery.class, "bloomery");
        tile(TileCrucible.class, "crucible");
        tile(TileMoldTable.class, "mold_table");
        tile(TileBlastFurnace.class, "blast_furnace");
        tile(TileBarrel.class, "barrel");
        tile(TileQuern.class, "quern");
        tile(TileSluice.class, "sluice");
    }

    private static void tile(Class<? extends TileEntity> type, String name) {
        GameRegistry.registerTileEntity(type, "primordium:" + name);
    }

    private static <T extends Block> T add(T block, String name) {
        GameRegistry.registerBlock(block, name);
        return block;
    }
}
