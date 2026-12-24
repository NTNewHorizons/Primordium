package com.ntnewhorizons.primordium.block;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.ntnewhorizons.primordium.building.BlockCarved;
import com.ntnewhorizons.primordium.building.ItemPlaster;
import com.ntnewhorizons.primordium.building.Simple;
import com.ntnewhorizons.primordium.building.TileCarved;
import com.ntnewhorizons.primordium.farm.BlockCrop;
import com.ntnewhorizons.primordium.farm.BlockFruit;
import com.ntnewhorizons.primordium.farm.BlockFruitSapling;
import com.ntnewhorizons.primordium.farm.Crop;
import com.ntnewhorizons.primordium.farm.Fruit;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.mech.BlockShaft;
import com.ntnewhorizons.primordium.mech.TileWheel;
import com.ntnewhorizons.primordium.mech.TileWorker;
import com.ntnewhorizons.primordium.tile.TileAnvil;
import com.ntnewhorizons.primordium.tile.TileBarrel;
import com.ntnewhorizons.primordium.tile.TileBlastFurnace;
import com.ntnewhorizons.primordium.tile.TileBloomery;
import com.ntnewhorizons.primordium.tile.TileComposter;
import com.ntnewhorizons.primordium.tile.TileCrucible;
import com.ntnewhorizons.primordium.tile.TileFirepit;
import com.ntnewhorizons.primordium.tile.TileForge;
import com.ntnewhorizons.primordium.tile.TileHive;
import com.ntnewhorizons.primordium.tile.TileLamp;
import com.ntnewhorizons.primordium.tile.TileLogPile;
import com.ntnewhorizons.primordium.tile.TileMoldTable;
import com.ntnewhorizons.primordium.tile.TilePitKiln;
import com.ntnewhorizons.primordium.tile.TilePlaced;
import com.ntnewhorizons.primordium.tile.TilePot;
import com.ntnewhorizons.primordium.tile.TileRack;
import com.ntnewhorizons.primordium.tile.TileSluice;
import com.ntnewhorizons.primordium.tile.TileStill;
import com.ntnewhorizons.primordium.tile.TileStorage;
import com.ntnewhorizons.primordium.tile.TileTrap;

import cpw.mods.fml.common.registry.GameRegistry;

public class PBlocks {

    public static Block thatch;
    public static BlockPitKiln pitKiln;
    public static BlockFirepit firepit;
    public static BlockLogPile logPile;
    public static BlockCharcoal charcoal;
    public static BlockForge forge;
    public static Block bellows;
    public static Block anvilStone;
    public static Block anvilCopper;
    public static Block anvilBronze;
    public static BlockBloomery bloomery;
    public static Block crucible;
    public static Block channel;
    public static Block moldTable;
    public static Block blastFurnace;
    public static Block fireBricks;
    public static Block bell;
    public static Block barrel;
    public static Block still;
    public static Block pot;
    public static Block grill;
    public static Block dryingRack;
    public static Block toolRack;
    public static Block shelf;
    public static Block crate;
    public static Block largeVessel;
    public static Block quern;
    public static Block loom;
    public static Block millstone;
    public static Block powerLoom;
    public static Block crankshaft;
    public static Block pump;
    public static Block tripHammer;
    public static Block axle;
    public static Block gearBox;
    public static Block clutch;
    public static Block waterWheel;
    public static Block windmill;
    public static Block hive;
    public static Block nestBox;
    public static Block lobsterTrap;
    public static Block sluice;
    public static Block composter;
    public static Block placed;
    public static Block spear;
    public static Block ingotPile;
    public static Block carved;
    public static Block plaster;
    public static Block wattle;
    public static Block daubWall;
    public static Block mudBricks;
    public static Block largeBricks;
    public static Block roofTiles;
    public static Block slateTiles;
    public static Block copperTiles;
    public static final Map<String, Block> roofs = new java.util.LinkedHashMap<>();
    public static Block gravelRoad;
    public static Block stoneRoad;
    public static Block mortarRoad;
    public static Block torch;
    public static Block torchOut;
    public static Block candle;
    public static Block waxCandle;
    public static Block strawBed;
    public static Block teepee;
    public static Block ropeLadder;
    public static Block climbingRope;
    public static Block supportBeam;
    public static Block powderKeg;
    public static Block clock;
    public static Block windMeter;
    public static Block aqueduct;
    public static Block fruitSapling;
    public static final Map<PMaterial, Block> anvils = new EnumMap<>(PMaterial.class);
    public static final Map<Metal, Block> metalBars = new EnumMap<>(Metal.class);
    public static final Map<Metal, Block> metalTrapdoors = new EnumMap<>(Metal.class);
    public static final Map<Metal, Block> metalChains = new EnumMap<>(Metal.class);
    public static final Map<Metal, Block> lamps = new EnumMap<>(Metal.class);
    public static Block groundRock;
    public static Block groundStick;

    /** By the ore names of {@link PItems#ORES} */
    public static final Map<String, Block> groundOres = new HashMap<>();

    @SuppressWarnings("unchecked")
    public static void register() {
        thatch = add(
            new BlockPrim("thatch", Material.grass).setHardness(0.4F)
                .setStepSound(Block.soundTypeGrass),
            "thatch");
        pitKiln = add(new BlockPitKiln(), "pit_kiln");
        firepit = add(new BlockFirepit(), "firepit");
        logPile = add(new BlockLogPile(), "log_pile");
        charcoal = add(new BlockCharcoal(), "charcoal_pile");
        forge = add(new BlockForge(), "forge");
        bellows = add(new BlockBellows(), "bellows");
        anvilStone = add(new BlockStoneAnvil(), "anvil_stone");
        for (PMaterial material : PMaterial.values()) {
            if (material == PMaterial.STONE) continue;
            Metal metal = material.metal;
            anvils.put(
                material,
                add(new BlockMetalAnvil(material.id(), metal.anvilTier() + 1), "anvil_" + material.id()));
            metalBars.put(metal, tinted(new BlockTint.Bars(metal), "bars_" + metal.id()));
            metalTrapdoors.put(metal, tinted(new BlockTint.Trapdoor(metal), "trapdoor_" + metal.id()));
            metalChains.put(metal, tinted(new BlockTint.Chain(metal), "chain_" + metal.id()));
            lamps.put(metal, tinted(new BlockTint.Lamp(metal), "lamp_" + metal.id()));
        }
        anvilCopper = anvils.get(PMaterial.COPPER);
        anvilBronze = anvils.get(PMaterial.BRONZE);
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
        bell = add(new BlockBell(), "bell");
        barrel = machine("barrel", Material.wood, TileBarrel::new);
        still = add(new BlockMachine("still", Material.iron, TileStill::new).bounds(0.1, 0, 0.1, 0.9, 1, 0.9), "still");
        pot = add(new BlockMachine("pot", Material.rock, TilePot::new).bounds(0.2, 0, 0.2, 0.8, 0.5, 0.8), "pot");
        grill = add(
            new BlockMachine("grill", Material.iron, TileRack.of(TileRack.Kind.GRILL)).bounds(0, 0, 0, 1, 0.1, 1),
            "grill");
        dryingRack = add(
            new BlockMachine("drying_rack", Material.wood, TileRack.of(TileRack.Kind.DRYING))
                .bounds(0, 0.8, 0, 1, 0.9, 1),
            "drying_rack");
        toolRack = add(new BlockRack("tool_rack", TileRack.of(TileRack.Kind.TOOLS), 0.1F), "tool_rack");
        shelf = add(new BlockRack("shelf", TileRack.of(TileRack.Kind.SHELF), 0.35F), "shelf");
        crate = machine(
            "crate",
            Material.wood,
            TileStorage.of(18, com.ntnewhorizons.primordium.item.Sizes.LARGE, false));
        largeVessel = add(
            new BlockMachine(
                "large_vessel",
                Material.rock,
                TileStorage.of(9, com.ntnewhorizons.primordium.item.Sizes.NORMAL, true))
                    .bounds(0.15, 0, 0.15, 0.85, 0.85, 0.85),
            "large_vessel");
        quern = add(
            new BlockMachine("quern", Material.rock, TileWorker.of(TileWorker.Kind.QUERN)).bounds(0, 0, 0, 1, 0.75, 1),
            "quern");
        loom = add(new BlockMachine("loom", Material.wood, TileWorker.of(TileWorker.Kind.LOOM)).withFront(), "loom");
        millstone = machine("millstone", Material.rock, TileWorker.of(TileWorker.Kind.MILLSTONE));
        powerLoom = add(
            new BlockMachine("power_loom", Material.wood, TileWorker.of(TileWorker.Kind.POWER_LOOM)).withFront(),
            "power_loom");
        crankshaft = machine("crankshaft", Material.wood, TileWorker.of(TileWorker.Kind.CRANKSHAFT));
        pump = machine("pump", Material.iron, TileWorker.of(TileWorker.Kind.PUMP));
        tripHammer = machine("trip_hammer", Material.wood, TileWorker.of(TileWorker.Kind.TRIP_HAMMER));
        axle = add(new BlockShaft(BlockShaft.Kind.AXLE), "axle");
        gearBox = add(new BlockShaft(BlockShaft.Kind.GEAR_BOX), "gear_box");
        clutch = add(new BlockShaft(BlockShaft.Kind.CLUTCH), "clutch");
        waterWheel = add(
            new BlockMachine("water_wheel", Material.wood, TileWheel.of(false)).withFront()
                .bounds(0.2, 0.2, 0.2, 0.8, 0.8, 0.8),
            "water_wheel");
        windmill = add(
            new BlockMachine("windmill", Material.wood, TileWheel.of(true)).withFront()
                .bounds(0.2, 0.2, 0.2, 0.8, 0.8, 0.8),
            "windmill");
        hive = machine("hive", Material.wood, TileHive::new);
        nestBox = add(
            new BlockMachine("nest_box", Material.wood, TileTrap.of(true)).bounds(0, 0, 0, 1, 0.4, 1),
            "nest_box");
        lobsterTrap = add(
            new BlockMachine("lobster_trap", Material.wood, TileTrap.of(false)).bounds(0.1, 0, 0.1, 0.9, 0.5, 0.9),
            "lobster_trap");
        sluice = add(new BlockMachine("sluice", Material.wood, TileSluice::new).bounds(0, 0, 0, 1, 0.5, 1), "sluice");
        composter = add(
            new BlockMachine("composter", Material.wood, TileComposter::new).bounds(0.1, 0, 0.1, 0.9, 0.9, 0.9),
            "composter");
        placed = add(
            new BlockMachine("placed", Material.circuits, TilePlaced::new).bounds(0, 0, 0, 1, 0.06, 1)
                .setHardness(0)
                .setCreativeTab(null),
            "placed");
        spear = add(new Simple.Spear(), "planted_spear");
        ingotPile = add(new BlockIngotPile(), "ingot_pile");
        carved = add(new BlockCarved(), "carved");
        plaster = new Simple.Plaster();
        GameRegistry.registerBlock(plaster, ItemPlaster.class, "plaster_block");
        wattle = plain("wattle", Material.wood, 1F);
        daubWall = plain("daub_wall", Material.rock, 1.5F);
        mudBricks = plain("mud_bricks", Material.rock, 1.5F);
        largeBricks = plain("large_bricks", Material.rock, 2.5F);
        roofTiles = plain("roof_tiles", Material.rock, 1.5F);
        slateTiles = plain("slate_tiles", Material.rock, 1.5F);
        copperTiles = plain("copper_tiles", Material.iron, 2F);
        Object[][] roofBlocks = { { "thatch", thatch }, { "tile", roofTiles }, { "slate", slateTiles },
            { "copper", copperTiles }, { "mud_brick", mudBricks }, { "large_brick", largeBricks } };
        for (Object[] roof : roofBlocks) roofs
            .put((String) roof[0], add(new Simple.Stairs((Block) roof[1], roof[0] + "_stairs"), roof[0] + "_stairs"));
        gravelRoad = add(new Simple.Road("gravel_road", 1.1), "gravel_road");
        stoneRoad = add(new Simple.Road("stone_road", 1.25), "stone_road");
        mortarRoad = add(new Simple.Road("mortar_road", 1.18), "mortar_road");
        torch = add(new Simple.Torch(true), "torch");
        torchOut = add(new Simple.Torch(false), "torch_out");
        candle = tinted(new Simple.Candle("candle", 0xF0E8D0), "candle");
        waxCandle = tinted(new Simple.Candle("wax_candle", 0xF0C040), "wax_candle");
        strawBed = add(new Simple.Bed("straw_bed", false, 0.25F), "straw_bed");
        teepee = add(new Simple.Bed("teepee", true, 1F), "teepee");
        ropeLadder = add(new Simple.RopeLadder(), "rope_ladder");
        climbingRope = add(new Simple.Rope(), "climbing_rope");
        supportBeam = add(new Simple.Beam(), "support_beam");
        powderKeg = add(new Simple.Keg(), "powder_keg");
        clock = add(new Simple.Meter("clock", false), "clock");
        windMeter = add(new Simple.Meter("wind_meter", true), "wind_meter");
        aqueduct = add(new Simple.Aqueduct(), "aqueduct");
        for (Crop crop : Crop.values()) add(new BlockCrop(crop), "crop_" + crop.id());
        for (Fruit fruit : Fruit.values()) add(new BlockFruit(fruit), (fruit.tree ? "leaves_" : "bush_") + fruit.id());
        fruitSapling = new BlockFruitSapling();
        GameRegistry.registerBlock(fruitSapling, BlockFruitSapling.ItemSapling.class, "fruit_sapling");
        PItems.grill = net.minecraft.item.Item.getItemFromBlock(grill);
        Object[][] tiles = { { TileBarrel.class, "barrel" }, { TileStill.class, "still" }, { TilePot.class, "pot" },
            { TileRack.class, "rack" }, { TileStorage.class, "storage" }, { TileWorker.class, "worker" },
            { TileWheel.class, "wheel" }, { TileHive.class, "hive" }, { TileTrap.class, "trap" },
            { TileSluice.class, "sluice" }, { TileComposter.class, "composter" }, { TilePlaced.class, "placed" },
            { TileCarved.class, "carved" }, { BlockIngotPile.Tile.class, "ingot_pile" } };
        for (Object[] tile : tiles) GameRegistry.registerTileEntity(
            (Class<? extends net.minecraft.tileentity.TileEntity>) tile[0],
            "primordium:" + tile[1]);
        bloomery = add(new BlockBloomery(), "bloomery");
        groundRock = add(new BlockGroundStone("rock", new ItemStack(PItems.rock)), "ground_rock");
        groundStick = add(new BlockGroundStone("stick", new ItemStack(Items.stick)), "ground_stick");
        for (String ore : PItems.ORES) {
            if (ore.equals("tin") || ore.equals("silver")) continue;
            groundOres.put(ore, add(new BlockGroundStone(ore, PItems.smallOre.stack(ore, 1)), "ground_" + ore));
        }

        GameRegistry.registerTileEntity(TileCrucible.class, "primordium:crucible");
        GameRegistry.registerTileEntity(TileMoldTable.class, "primordium:mold_table");
        GameRegistry.registerTileEntity(TileBlastFurnace.class, "primordium:blast_furnace");
        GameRegistry.registerTileEntity(TileLamp.class, "primordium:lamp");
        GameRegistry.registerTileEntity(TilePitKiln.class, "primordium:pit_kiln");
        GameRegistry.registerTileEntity(TileFirepit.class, "primordium:firepit");
        GameRegistry.registerTileEntity(TileLogPile.class, "primordium:log_pile");
        GameRegistry.registerTileEntity(TileForge.class, "primordium:forge");
        GameRegistry.registerTileEntity(TileAnvil.class, "primordium:anvil");
        GameRegistry.registerTileEntity(TileBloomery.class, "primordium:bloomery");
    }

    private static Block machine(String name, Material material,
        java.util.function.Supplier<net.minecraft.tileentity.TileEntity> tile) {
        return add(new BlockMachine(name, material, tile), name);
    }

    private static Block plain(String name, Material material, float hardness) {
        return add(
            new BlockPrim(name, material).setHardness(hardness)
                .setResistance(hardness * 5),
            name);
    }

    private static Block tinted(Block block, String name) {
        GameRegistry.registerBlock(block, BlockTint.Item.class, name);
        return block;
    }

    private static <T extends Block> T add(T block, String name) {
        GameRegistry.registerBlock(block, name);
        return block;
    }
}
