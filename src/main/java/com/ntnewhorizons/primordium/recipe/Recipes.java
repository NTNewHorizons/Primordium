package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;

public class Recipes {

    public static void register() {
        for (String size : new String[] { "small", "medium", "large" })
            for (String state : new String[] { "raw", "scraped", "prepared" })
                if (!size.equals("small")) OreDictionary.registerOre("primHide", m(state + "_hide_" + size));
        Knapping.register();
        AnvilRecipe.register();

        RecipeSorter.register(
            "primordium:tool",
            ToolRecipe.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        GameRegistry.addRecipe(new ToolRecipe());

        for (PMaterial material : PMaterial.values()) {
            for (ToolType type : new ToolType[] { ToolType.KNIFE, ToolType.HAMMER, ToolType.SAW, ToolType.CHISEL }) {
                Item tool = PItems.tools.get(material)
                    .get(type);
                if (tool != null) OreDictionary
                    .registerOre("primTool" + type.id(), new ItemStack(tool, 1, OreDictionary.WILDCARD_VALUE));
            }
        }

        add(new ShapedOreRecipe(PItems.firestarter, " S", "S ", 'S', "stickWood"));
        add(new ShapedOreRecipe(PBlocks.thatch, "SS", "SS", 'S', PItems.straw));
        add(new ShapelessOreRecipe(new ItemStack(PItems.straw, 4), PBlocks.thatch));
        add(new ShapedOreRecipe(new ItemStack(Blocks.cobblestone), "RR", "RR", 'R', PItems.rock));
        for (PMaterial material : PBlocks.anvils.keySet()) {
            add(
                new ShapedOreRecipe(
                    PBlocks.anvils.get(material),
                    "III",
                    " I ",
                    "III",
                    'I',
                    "ingotDouble" + material.metal.dict));
            add(
                new ShapelessOreRecipe(
                    PBlocks.lamps.get(material.metal),
                    new ItemStack(PItems.lampFrame, 1, material.metal.ordinal()),
                    PItems.lampGlass));
        }
        addMetal();
        addCraft();
        com.ntnewhorizons.primordium.mech.TileWorker.register();
        Brewing.register();
        RecipeSorter
            .register("primordium:dye", DyeRecipe.class, RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        GameRegistry.addRecipe(new DyeRecipe());
        add(new ShapedOreRecipe(PBlocks.bloomery, "III", "I I", "III", 'I', "ingotBronze"));
        add(new ShapedOreRecipe(PBlocks.bellows, "PPP", "LLL", "PPP", 'P', "plankWood", 'L', Items.leather));
        add(new ShapelessOreRecipe(new ItemStack(Items.stick, 4), "logWood", "primToolhammer"));

        for (int i = 0; i < PItems.ORES.length; i++) {
            ItemStack ore = oreOf(i);
            if (ore != null)
                GameRegistry.addRecipe(new ShapedOreRecipe(ore, "SS", "SS", 'S', new ItemStack(PItems.smallOre, 1, i)));
        }
    }

    private static Item m(String name) {
        return PItems.material.get(name);
    }

    private static void addMetal() {
        add(new ShapelessOreRecipe(new ItemStack(m("flux"), 2), PItems.rock, PItems.rock, "primToolhammer"));
        add(new ShapedOreRecipe(PBlocks.fireBricks, "BB", "BB", 'B', m("fire_brick")));
        add(new ShapedOreRecipe(PBlocks.blastFurnace, "SBS", "B B", "SBS", 'S', "sheetIron", 'B', fireBrick()));
        add(new ShapedOreRecipe(new ItemStack(PBlocks.channel, 6), "B B", "BBB", 'B', Items.brick));
        add(new ShapedOreRecipe(PBlocks.moldTable, "BBB", "B B", 'B', Items.brick));
        add(new ShapedOreRecipe(PItems.sling, "CL", " C", 'C', m("cordage"), 'L', Items.leather));
        add(new ShapelessOreRecipe(new ItemStack(m("cordage"), 2), PItems.straw, PItems.straw, PItems.straw));
        add(
            new ShapedOreRecipe(
                Items.fishing_rod,
                "  S",
                " SC",
                "SHC",
                'S',
                "stickWood",
                'C',
                Items.string,
                'H',
                m("fish_hook")));
    }

    private static void shaped(Object out, Object... recipe) {
        add(
            out instanceof ItemStack ? new ShapedOreRecipe((ItemStack) out, recipe)
                : out instanceof Block ? new ShapedOreRecipe((Block) out, recipe)
                    : new ShapedOreRecipe((Item) out, recipe));
    }

    private static void mixed(Object out, Object... recipe) {
        add(
            out instanceof ItemStack ? new ShapelessOreRecipe((ItemStack) out, recipe)
                : out instanceof Block ? new ShapelessOreRecipe((Block) out, recipe)
                    : new ShapelessOreRecipe((Item) out, recipe));
    }

    private static ItemStack many(Object out, int count) {
        return out instanceof Block ? new ItemStack((Block) out, count) : new ItemStack((Item) out, count);
    }

    private static void addCraft() {
        String knife = "primToolknife";
        String saw = "primToolsaw";
        String hammer = "primToolhammer";
        // stone age
        shaped(PItems.bowDrill, " SC", "SPS", " S ", 'S', "stickWood", 'C', m("cordage"), 'P', "plankWood");
        mixed(PItems.flintPyrite, Items.flint, PItems.smallOre.stack("iron", 1));
        mixed(many(m("pole"), 1), "stickWood", "stickWood", m("cordage"));
        shaped(PItems.staff, "P", "P", 'P', m("pole"));
        mixed(PItems.spear, m("pole"), knife);
        shaped(PItems.macuahuitl, "SPS", "SPS", " C ", 'S', m("obsidian_shard"), 'P', "stickWood", 'C', m("cordage"));
        shaped(PBlocks.strawBed, "TT", "SS", 'T', PBlocks.thatch, 'S', PItems.straw);
        shaped(PBlocks.teepee, " P ", "HPH", "HPH", 'P', m("pole"), 'H', "primHide");
        shaped(Items.bow, " SC", "S C", " SC", 'S', "stickWood", 'C', m("cordage"));
        shaped(many(m("bow_limb"), 1), "HS", "GH", 'H', m("horn"), 'S', m("sinew"), 'G', m("glue"));
        shaped(PItems.compositeBow, " LS", "P S", " LS", 'L', m("bow_limb"), 'S', m("sinew"), 'P', m("leather_strap"));
        mixed(many(m("tannin_bark"), 2), "logWood", knife);
        // hides
        for (String size : new String[] { "small", "medium", "large" })
            mixed(many(m("scraped_hide_" + size), 1), m("soaked_hide_" + size), knife);
        mixed(many(m("parchment"), 2), m("scraped_hide_small"), m("lime"));
        mixed(many(m("rennet"), 1), m("raw_hide_small"), m("salt"), knife);
        // cloth
        mixed(many(m("spindle"), 1), m("spindle_head"), "stickWood");
        mixed(many(m("wool_yarn"), 4), new ItemStack(Blocks.wool, 1, OreDictionary.WILDCARD_VALUE), m("spindle"));
        mixed(many(m("needle"), 2), Items.bone, knife);
        for (String cloth : new String[] { "wool", "silk", "linen", "burlap", "cotton" })
            addClothes(cloth, m(cloth + "_cloth"));
        addClothes("fur", m("raw_hide_medium"));
        shaped(PItems.sack, "BCB", "B B", "BBB", 'B', m("burlap_cloth"), 'C', m("cordage"));
        // storage and farm
        shaped(PBlocks.barrel, "P P", "PSP", "PPP", 'P', "plankWood", 'S', m("resin"));
        shaped(PItems.woodenBucket, "PCP", " P ", 'P', "plankWood", 'C', m("cordage"));
        shaped(PBlocks.crate, "PSP", "P P", "PSP", 'P', "plankWood", 'S', "stickWood");
        shaped(PBlocks.toolRack, "PPP", "S S", "PPP", 'P', "plankWood", 'S', "stickWood");
        shaped(PBlocks.shelf, "PPP", "S S", 'P', "plankWood", 'S', "stickWood");
        shaped(PBlocks.dryingRack, "SCS", "S S", 'S', "stickWood", 'C', m("cordage"));
        shaped(
            PBlocks.hive,
            "TTT",
            "SWS",
            "PPP",
            'T',
            PBlocks.thatch,
            'S',
            PItems.straw,
            'W',
            m("wicker"),
            'P',
            "plankWood");
        shaped(PBlocks.nestBox, "PSP", "PPP", 'P', "plankWood", 'S', PItems.straw);
        shaped(PBlocks.lobsterTrap, "WWW", "WCW", "WWW", 'W', m("wicker"), 'C', m("cordage"));
        shaped(PBlocks.composter, "P P", "P P", "PSP", 'P', "plankWood", 'S', PItems.straw);
        shaped(PBlocks.sluice, "  S", " SP", "SPP", 'S', "stickWood", 'P', "plankWood");
        shaped(many(PBlocks.aqueduct, 4), "B B", "BMB", 'B', Items.brick, 'M', m("mortar"));
        mixed(many(m("wood_ash"), 2), new ItemStack(Items.coal, 1, 1), hammer);
        mixed(many(m("potash"), 1), m("wood_ash"), m("wood_ash"), m("wood_ash"), m("wood_ash"));
        mixed(PItems.food.stack("honey", 1), m("honeycomb"), PItems.jar);
        // food
        for (String grain : new String[] { "wheat", "barley", "rye", "oat", "rice", "maize" }) {
            ItemStack dough = PItems.food.stack(grain + "_dough", 2);
            for (Item water : new Item[] { Items.water_bucket })
                mixed(dough, PItems.food.stack(grain + "_flour", 1), PItems.food.stack(grain + "_flour", 1), water);
            add(new WaterRecipe(dough, PItems.food.stack(grain + "_flour", 1)));
            GameRegistry.addSmelting(
                PItems.food.stack(grain + "_dough", 1),
                grain.equals("wheat") ? new ItemStack(Items.bread) : PItems.food.stack(grain + "_bread", 1),
                0.1F);
        }
        GameRegistry.addSmelting(PItems.food.stack("shellfish", 1), PItems.food.stack("cooked_shellfish", 1), 0.2F);
        GameRegistry.addSmelting(PItems.food.stack("lobster", 1), PItems.food.stack("cooked_lobster", 1), 0.2F);
        GameRegistry.addSmelting(PItems.food.stack("peanut", 1), PItems.food.stack("roasted_peanut", 1), 0.1F);
        mixed(PItems.food.stack("sandwich", 2), "primBread", "primBread", "primCookedMeat", "primVegetable", knife);
        mixed(
            PItems.food.stack("sandwich", 2),
            "primBread",
            "primBread",
            PItems.food.stack("cheese", 1),
            "primVegetable",
            knife);
        mixed(PItems.food.stack("fruit_salad", 1), "primFruit", "primFruit", "primFruit", Items.bowl);
        mixed(PItems.food.stack("vegetable_salad", 1), "primVegetable", "primVegetable", "primVegetable", Items.bowl);
        add(new KeepRecipe());
        // light, glue, paper
        mixed(many(PBlocks.candle, 2), m("tallow"), m("tallow"), Items.string);
        mixed(many(PBlocks.waxCandle, 2), m("beeswax"), Items.string);
        mixed(many(m("papyrus_strip"), 2), m("papyrus"), knife);
        shaped(many(Items.paper, 3), "PPP", 'P', m("pulp"));
        mixed(many(Items.paper, 1), m("parchment"));
        mixed(many(m("ink"), 1), new ItemStack(Items.coal, 1, 1), m("resin"));
        mixed(new ItemStack(Items.dye), m("ink"));
        // building
        mixed(many(m("daub"), 2), Items.clay_ball, PItems.straw, Blocks.dirt);
        mixed(many(m("mud_brick"), 2), Blocks.dirt, PItems.straw);
        shaped(PBlocks.mudBricks, "BB", "BB", 'B', m("mud_brick"));
        shaped(many(PBlocks.wattle, 2), "SSS", "CCC", "SSS", 'S', "stickWood", 'C', m("cordage"));
        mixed(PBlocks.daubWall, PBlocks.wattle, m("daub"), m("daub"));
        mixed(many(m("plaster"), 4), m("lime"), Blocks.sand, m("lime"));
        mixed(PBlocks.plaster, Blocks.cobblestone, m("plaster"));
        shaped(many(PBlocks.largeBricks, 4), "BMB", "MBM", "BMB", 'B', Blocks.brick_block, 'M', m("mortar"));
        shaped(PBlocks.roofTiles, "TT", "TT", 'T', m("roof_tile"));
        mixed(many(m("slate"), 2), PItems.rock, PItems.rock, PItems.rock, "primToolchisel");
        shaped(PBlocks.slateTiles, "TT", "TT", 'T', m("slate"));
        shaped(many(PBlocks.copperTiles, 4), "SS", "SS", 'S', "sheetCopper");
        Object[][] stairs = { { "thatch", PBlocks.thatch }, { "tile", PBlocks.roofTiles },
            { "slate", PBlocks.slateTiles }, { "copper", PBlocks.copperTiles }, { "mud_brick", PBlocks.mudBricks },
            { "large_brick", PBlocks.largeBricks } };
        for (Object[] stair : stairs) shaped(many(PBlocks.roofs.get(stair[0]), 4), "B  ", "BB ", "BBB", 'B', stair[1]);
        shaped(many(PBlocks.gravelRoad, 4), "GG", "DD", 'G', Blocks.gravel, 'D', Blocks.dirt);
        shaped(many(PBlocks.mortarRoad, 4), "MGM", "GGG", 'G', Blocks.gravel, 'M', m("mortar"));
        shaped(many(PBlocks.stoneRoad, 4), "SMS", "GGG", 'S', "stone", 'M', m("mortar"), 'G', Blocks.gravel);
        shaped(many(PBlocks.supportBeam, 4), "L", "L", "S", 'L', "logWood", 'S', saw);
        String[] dyes = { "White", "Orange", "Magenta", "LightBlue", "Yellow", "Lime", "Pink", "Gray", "LightGray",
            "Cyan", "Purple", "Blue", "Brown", "Green", "Red", "Black" };
        for (int i = 0; i < 16; i++) mixed(
            new ItemStack(PBlocks.plaster, 4, i),
            wild(PBlocks.plaster),
            wild(PBlocks.plaster),
            wild(PBlocks.plaster),
            wild(PBlocks.plaster),
            "dye" + dyes[i]);
        // mining and travel
        shaped(PBlocks.powderKeg, "PGP", "GGG", "PGP", 'P', "plankWood", 'G', Items.gunpowder);
        shaped(many(PBlocks.ropeLadder, 3), "C C", "SSS", "C C", 'C', m("cordage"), 'S', "stickWood");
        shaped(many(PBlocks.climbingRope, 4), "CC", "CC", "CC", 'C', m("cordage"));
        shaped(PItems.coracle, "H H", "PHP", 'H', "primHide", 'P', m("pole"));
        shaped(PItems.sextant, " R ", "RLR", "BBB", 'R', "rodBrass", 'L', PItems.lens, 'B', "ingotBrass");
        for (int i = 0; i < 11; i++)
            mixed(new ItemStack(PItems.gem, 1, i), new ItemStack(PItems.roughGem, 1, i), "primToolchisel");
        // glass
        mixed(many(m("glass_batch"), 4), Blocks.sand, Blocks.sand, Blocks.sand, Blocks.sand, m("potash"), m("lime"));
        // machines
        shaped(many(m("handstone"), 1), "S  ", "RRR", 'S', "stickWood", 'R', PItems.rock);
        shaped(PBlocks.quern, "RRR", "SSS", 'R', PItems.rock, 'S', "stone");
        shaped(PBlocks.loom, "SSS", "SCS", "P P", 'S', "stickWood", 'C', m("cordage"), 'P', "plankWood");
        shaped(many(m("wood_gear"), 1), " S ", "SPS", " S ", 'S', "stickWood", 'P', "plankWood");
        shaped(many(m("bronze_gear"), 1), " R ", "RGR", " R ", 'R', "rodBronze", 'G', m("wood_gear"));
        shaped(many(m("sail"), 1), "CC", "CC", "CC", 'C', "clothAny");
        shaped(many(m("paddle_wheel"), 1), "PSP", "S S", "PSP", 'P', "plankWood", 'S', "stickWood");
        shaped(many(PBlocks.axle, 4), "L", "L", 'L', "logWood");
        shaped(PBlocks.gearBox, "PGP", "GAG", "PGP", 'P', "plankWood", 'G', m("wood_gear"), 'A', PBlocks.axle);
        shaped(PBlocks.clutch, "GRG", 'G', PBlocks.gearBox, 'R', Items.redstone);
        shaped(PBlocks.waterWheel, "WWW", "WAW", "WWW", 'W', m("paddle_wheel"), 'A', PBlocks.axle);
        shaped(PBlocks.windmill, "S S", " A ", "S S", 'S', m("sail"), 'A', PBlocks.axle);
        shaped(
            PBlocks.millstone,
            " A ",
            "RGR",
            "SSS",
            'A',
            PBlocks.axle,
            'R',
            m("handstone"),
            'G',
            m("bronze_gear"),
            'S',
            "stone");
        shaped(PBlocks.powerLoom, " A ", "GLG", 'A', PBlocks.axle, 'G', m("bronze_gear"), 'L', PBlocks.loom);
        shaped(
            PBlocks.crankshaft,
            "RGR",
            "PAP",
            'R',
            "rodBronze",
            'G',
            m("bronze_gear"),
            'P',
            "plankWood",
            'A',
            PBlocks.axle);
        shaped(
            PBlocks.tripHammer,
            "GPP",
            "I P",
            "P P",
            'G',
            m("bronze_gear"),
            'P',
            "plankWood",
            'I',
            "ingotDoubleIron");
        shaped(PBlocks.pump, "SGS", "SRS", "S S", 'S', "sheetSteel", 'G', m("bronze_gear"), 'R', "rodSteel");
        shaped(PBlocks.still, " S ", "S S", "SSS", 'S', "sheetCopper");
        shaped(PBlocks.clock, "PBP", "BRB", "PBP", 'P', "plankWood", 'B', "ingotBrass", 'R', Items.redstone);
        shaped(
            PBlocks.windMeter,
            "FFF",
            " R ",
            "PSP",
            'F',
            Items.feather,
            'R',
            "rodBrass",
            'P',
            "plankWood",
            'S',
            Items.redstone);
        // music
        Map<String, Item> music = PItems.instruments;
        mixed(music.get("flute"), Items.bone, Items.bone, knife);
        shaped(music.get("lyre"), "SSS", "CCC", "PPP", 'S', "stickWood", 'C', Items.string, 'P', "plankWood");
        mixed(music.get("ox_horn"), m("horn"), knife);
        mixed(
            music.get("conch"),
            PItems.food.stack("shellfish", 1),
            PItems.food.stack("shellfish", 1),
            PItems.food.stack("shellfish", 1),
            hammer);
        shaped(music.get("bugle"), "  B", "BB ", 'B', "ingotBrass");
        shaped(music.get("drum"), "HHH", "P P", "PPP", 'H', "primHide", 'P', "plankWood");
        shaped(music.get("small_drum"), "HH", "PP", 'H', "primHide", 'P', "plankWood");
        if (GameRegistry.findItem("hbm", "item.ball_fireclay") == null) mixed(
            many(PItems.fireClay, 4),
            Items.clay_ball,
            Items.clay_ball,
            Items.clay_ball,
            Items.clay_ball,
            Blocks.sand);
        else mixed(many(PItems.fireClay, 1), GameRegistry.findItem("hbm", "item.ball_fireclay"));
    }

    private static ItemStack wild(Block block) {
        return new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE);
    }

    private static void addClothes(String name, Item cloth) {
        Item[] set = PItems.clothes.get(name);
        shaped(set[0], "CCC", "CNC", 'C', cloth, 'N', m("needle"));
        shaped(set[1], "CNC", "CCC", "CCC", 'C', cloth, 'N', m("needle"));
        shaped(set[2], "CCC", "CNC", "C C", 'C', cloth, 'N', m("needle"));
        shaped(set[3], "CNC", "C C", 'C', cloth, 'N', m("needle"));
    }

    /** NTM's firebrick if it is there, so the blast furnace waits for it and for the smeltery on NTNH */
    private static Object fireBrick() {
        Item brick = GameRegistry.findItem("hbm", "item.ingot_firebrick");
        return brick == null ? m("fire_brick") : brick;
    }

    public static boolean isFlux(ItemStack stack) {
        return stack != null && (stack.getItem() == m("flux") || isOre(stack, "dustBorax"));
    }

    public static boolean isLampFuel(ItemStack stack) {
        return stack != null && (stack.getItem() == m("tallow") || isOre(stack, "lampFuel"));
    }

    private static ItemStack oreOf(int ore) {
        List<ItemStack> ores = OreDictionary.getOres("ore" + PItems.oreDict(ore));
        if (ores.isEmpty()) return null;
        ItemStack best = ores.get(0);
        for (ItemStack stack : ores) if (isFrom(stack, "minecraft") || isFrom(stack, "hbm")) {
            best = stack;
            break;
        }
        ItemStack out = best.copy();
        out.stackSize = 1;
        if (out.getItemDamage() == OreDictionary.WILDCARD_VALUE) out.setItemDamage(0);
        return out;
    }

    private static void add(IRecipe recipe) {
        GameRegistry.addRecipe(recipe);
    }

    private static boolean isFrom(ItemStack stack, String mod) {
        UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(stack.getItem());
        return id != null && id.modId.equals(mod);
    }

    /** One ingot per metal: NTM's or vanilla's if there is one, then any other mod's, ours last */
    public static ItemStack ingot(Metal metal) {
        ItemStack best = null;
        for (ItemStack stack : OreDictionary.getOres("ingot" + metal.getOreName())) {
            if (isFrom(stack, "minecraft") || isFrom(stack, "hbm")) {
                best = stack;
                break;
            }
            if (best == null || isFrom(best, Primordium.MODID)) best = stack;
        }
        if (best == null) return null;
        ItemStack out = best.copy();
        out.stackSize = 1;
        if (out.getItemDamage() == OreDictionary.WILDCARD_VALUE) out.setItemDamage(0);
        return out;
    }

    public static boolean isIngot(ItemStack stack) {
        for (int id : OreDictionary.getOreIDs(stack)) if (OreDictionary.getOreName(id)
            .startsWith("ingot")) return true;
        return false;
    }

    public static boolean isLog(ItemStack stack) {
        return isOre(stack, "logWood");
    }

    public static boolean isOre(ItemStack stack, String name) {
        if (stack == null || stack.getItem() == null) return false;
        for (int id : OreDictionary.getOreIDs(stack)) if (OreDictionary.getOreName(id)
            .equals(name)) return true;
        return false;
    }

    /** Runs last, when every other mod has added its recipes */
    @SuppressWarnings("unchecked")
    public static void gateProgression() {
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        List<Item> removed = new ArrayList<>();
        if (Config.removeVanillaTools) {
            java.util.Collections.addAll(
                removed,
                Items.wooden_axe,
                Items.wooden_hoe,
                Items.wooden_pickaxe,
                Items.wooden_shovel,
                Items.wooden_sword,
                Items.stone_axe,
                Items.stone_hoe,
                Items.stone_pickaxe,
                Items.stone_shovel,
                Items.stone_sword);
        }
        // NTM's brick furnace smelts just as well and only asks for bricks
        Block brickFurnace = GameRegistry.findBlock("hbm", "tile.machine_furnace_brick_off");
        if (Config.furnaceNeedsIron) {
            removed.add(Item.getItemFromBlock(Blocks.furnace));
            if (brickFurnace != null) removed.add(Item.getItemFromBlock(brickFurnace));
        }

        List<IRecipe> saw = new ArrayList<>();
        Iterator<IRecipe> it = recipes.iterator();
        while (it.hasNext()) {
            IRecipe recipe = it.next();
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null) continue;
            if (removed.contains(out.getItem())) {
                it.remove();
                continue;
            }
            if (Config.planksNeedSaw && recipe.getRecipeSize() == 1 && out.stackSize > 2 && isOre(out, "plankWood")) {
                ItemStack log = singleInput(recipe);
                if (log == null || !isOre(log, "logWood")) continue;
                saw.add(new ShapelessOreRecipe(out.copy(), log, "primToolsaw"));
                out.stackSize = 2;
            }
        }
        recipes.addAll(saw);
        if (Config.furnaceNeedsIron) recipes.add(
            0,
            new ShapedOreRecipe(Blocks.furnace, "CCC", "CIC", "CCC", 'C', "cobblestone", 'I', Items.iron_ingot));
        if (Config.furnaceNeedsIron && brickFurnace != null) recipes.add(
            new ShapedOreRecipe(
                brickFurnace,
                "BBB",
                "BIB",
                "SSS",
                'B',
                Items.brick,
                'I',
                Items.iron_ingot,
                'S',
                "stone"));
    }

    private static ItemStack singleInput(IRecipe recipe) {
        Object input = null;
        if (recipe instanceof net.minecraft.item.crafting.ShapedRecipes) {
            input = ((net.minecraft.item.crafting.ShapedRecipes) recipe).recipeItems[0];
        } else if (recipe instanceof net.minecraft.item.crafting.ShapelessRecipes) {
            input = ((net.minecraft.item.crafting.ShapelessRecipes) recipe).recipeItems.get(0);
        } else if (recipe instanceof ShapedOreRecipe) {
            input = ((ShapedOreRecipe) recipe).getInput()[0];
        } else if (recipe instanceof ShapelessOreRecipe) {
            input = ((ShapelessOreRecipe) recipe).getInput()
                .get(0);
        }
        return input instanceof ItemStack ? ((ItemStack) input).copy() : null;
    }
}
