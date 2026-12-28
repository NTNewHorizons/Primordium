package com.ntnewhorizons.primordium.recipe;

import java.util.ArrayList;
import java.util.Arrays;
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
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.compat.Harvest;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.PMaterial;
import com.ntnewhorizons.primordium.item.ToolType;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;

public class Recipes {

    public static boolean hasNtm() {
        return Loader.isModLoaded("hbm");
    }

    /** One of our metals that another mod has as well, nobody has to see ours then */
    public static boolean isStandIn(ItemStack stack) {
        if (hasNtm() && (stack.getItem() == PItems.fireClay || stack.getItem() == m("fire_brick")
            || stack.getItem() == Item.getItemFromBlock(PBlocks.fireBricks)
            || stack.getItem() == PItems.unfired && PItems.unfired.name(stack)
                .equals("fire_brick")))
            return true;
        if (stack.getItem() != PItems.ingot) return false;
        ItemStack used = ingot(PItems.ingotMetal(stack.getItemDamage()));
        return used != null && used.getItem() != PItems.ingot;
    }

    public static void register() {
        Item ntmClay = GameRegistry.findItem("hbm", "item.ball_fireclay");
        if (ntmClay != null) {
            OreDictionary.registerOre("clayFire", ntmClay);
            PItems.fireClay.setCreativeTab(null);
            m("fire_brick").setCreativeTab(null);
            PBlocks.fireBricks.setCreativeTab(null);
        }
        OreDictionary.registerOre("clayFire", PItems.fireClay);
        for (String state : new String[] { "raw", "scraped", "prepared" })
            for (String size : new String[] { "medium", "large" })
                OreDictionary.registerOre("primHide", m(state + "_hide_" + size));
        GameRegistry.addSmelting(PItems.horseMeat, new ItemStack(PItems.cookedHorseMeat), 0.35F);
        for (PMaterial material : PMaterial.values())
            for (ToolType type : new ToolType[] { ToolType.KNIFE, ToolType.HAMMER, ToolType.SAW }) {
                Item tool = PItems.tools.get(material)
                    .get(type);
                if (tool != null) OreDictionary
                    .registerOre("primTool" + type.id(), new ItemStack(tool, 1, OreDictionary.WILDCARD_VALUE));
            }

        Firing.register();
        Knapping.register();
        AnvilRecipe.register();
        Brewing.register();
        Grinding.register();
        Cooking.register();

        RecipeSorter.register(
            "primordium:tool",
            ToolRecipe.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        RecipeSorter.register(
            "primordium:water",
            Harvest.WaterRecipe.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        Harvest.register();
        for (PMaterial material : PMaterial.values()) for (Map.Entry<ToolType, Item> tool : PItems.tools.get(material)
            .entrySet()) {
                ItemStack head = new ItemStack(PItems.heads.get(tool.getKey()), 1, material.ordinal());
                add(new ToolRecipe(tool.getValue(), head, "stickWood"));
                add(new ToolRecipe(tool.getValue(), head, Items.bone));
            }

        String knife = "primToolknife";
        String saw = "primToolsaw";
        String hammer = "primToolhammer";
        Item cordage = m("cordage");
        // stone age
        shaped(PItems.firestarter, " S", "S ", 'S', "stickWood");
        mixed(PItems.bowDrill, "stickWood", cordage, cordage, knife);
        mixed(PItems.flintPyrite, Items.flint, PItems.smallOre.stack("iron", 1));
        shaped(new ItemStack(Blocks.cobblestone), "RR", "RR", 'R', PItems.rock);
        mixed(new ItemStack(Items.stick, 4), "logWood", hammer);
        mixed(new ItemStack(cordage, 2), PItems.straw, PItems.straw, PItems.straw);
        shaped(PBlocks.thatch, "SS", "SS", 'S', PItems.straw);
        mixed(PItems.spear, "stickWood", "stickWood", cordage, knife);
        mixed(new ItemStack(m("flux"), 2), PItems.rock, PItems.rock, hammer);
        shaped(new ItemStack(m("handstone")), "S  ", "RRR", 'S', "stickWood", 'R', PItems.rock);
        shaped(PBlocks.quern, "RRR", "SSS", 'R', PItems.rock, 'S', "stone");
        // hides
        mixed(new ItemStack(m("tannin_bark"), 2), "logWood", knife);
        for (String size : new String[] { "small", "medium", "large" })
            mixed(new ItemStack(m("scraped_hide_" + size)), m("soaked_hide_" + size), knife);
        // wood
        shaped(PBlocks.barrel, "P P", "PSP", "PPP", 'P', "plankWood", 'S', m("resin"));
        shaped(PItems.woodenBucket, "PCP", " P ", 'P', "plankWood", 'C', cordage);
        shaped(PBlocks.sluice, "  S", " SP", "SPP", 'S', "stickWood", 'P', "plankWood");
        shaped(PBlocks.bellows, "PPP", "LLL", "PPP", 'P', "plankWood", 'L', Items.leather);
        // music
        Map<String, Item> music = PItems.instruments;
        mixed(music.get("flute"), Items.bone, Items.bone, knife);
        shaped(music.get("lyre"), "SSS", "CCC", "PPP", 'S', "stickWood", 'C', Items.string, 'P', "plankWood");
        mixed(music.get("ox_horn"), m("horn"), knife);
        Item clam = Harvest.find("clamrawItem");
        if (clam != null) mixed(music.get("conch"), clam, clam, clam, hammer);
        shaped(music.get("bugle"), "  B", "BB ", 'B', "ingotBronze");
        shaped(music.get("drum"), "HHH", "P P", "PPP", 'H', "primHide", 'P', "plankWood");
        shaped(music.get("small_drum"), "HH", "PP", 'H', "primHide", 'P', "plankWood");
        // metal
        for (Map.Entry<PMaterial, Block> anvil : PBlocks.anvils.entrySet())
            shaped(anvil.getValue(), "III", " I ", "III", 'I', "ingotDouble" + anvil.getKey().metal.dict);
        shaped(PBlocks.bloomery, "III", "I I", "III", 'I', "ingotBronze");
        shaped(new ItemStack(PBlocks.channel, 6), "B B", "BBB", 'B', Items.brick);
        shaped(PBlocks.moldTable, "BBB", "B B", 'B', Items.brick);
        shaped(PBlocks.blastFurnace, "SBS", "B B", "SBS", 'S', "sheetIron", 'B', fireBrick());
        if (!hasNtm()) {
            shaped(PBlocks.fireBricks, "BB", "BB", 'B', m("fire_brick"));
            mixed(
                new ItemStack(PItems.fireClay, 4),
                Items.clay_ball,
                Items.clay_ball,
                Items.clay_ball,
                Items.clay_ball,
                Blocks.sand);
        }

        for (int i = 0; i < PItems.ORES.length; i++) {
            ItemStack ore = oreOf(i);
            if (ore != null) shaped(ore, "SS", "SS", 'S', new ItemStack(PItems.smallOre, 1, i));
        }
    }

    private static Item m(String name) {
        return PItems.material.get(name);
    }

    private static void shaped(Object out, Object... recipe) {
        add(new ShapedOreRecipe(stack(out), recipe));
    }

    private static void mixed(Object out, Object... recipe) {
        add(new ShapelessOreRecipe(stack(out), recipe));
    }

    private static ItemStack stack(Object out) {
        return out instanceof ItemStack ? (ItemStack) out
            : out instanceof Block ? new ItemStack((Block) out) : new ItemStack((Item) out);
    }

    /** NTM's firebrick if it is there, so the blast furnace waits for it and for the smeltery on NTNH */
    private static Object fireBrick() {
        Item brick = GameRegistry.findItem("hbm", "item.ingot_firebrick");
        return brick == null ? m("fire_brick") : brick;
    }

    public static boolean isFlux(ItemStack stack) {
        return stack != null
            && (stack.getItem() == m("flux") || isOre(stack, "dustBorax") || isNtmFlux(stack.getItem()));
    }

    /** Null without NTM */
    public static Item ntmFlux() {
        return GameRegistry.findItem("hbm", "item.powder_flux");
    }

    private static boolean isNtmFlux(Item item) {
        return item != null && item == ntmFlux();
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

    private static final List<String> FIRST = Arrays
        .asList("minecraft", "hbm", "ProjRed|Core", "ProjRed|Exploration", "TConstruct");

    private static int rank(ItemStack stack) {
        UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(stack.getItem());
        if (id == null || id.modId.equals(Primordium.MODID)) return 100;
        return FIRST.contains(id.modId) ? FIRST.indexOf(id.modId) : 50;
    }

    /** One ingot per metal: vanilla's, NTM's, ProjectRed's or Tinkers', then any other mod's, ours last */
    public static ItemStack ingot(Metal metal) {
        ItemStack best = null;
        for (ItemStack stack : OreDictionary.getOres("ingot" + metal.dict))
            if (best == null || rank(stack) < rank(best)) best = stack;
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
        Block slabFurnace = GameRegistry.findBlock("TConstruct", "FurnaceSlab");
        if (Config.furnaceNeedsIron) {
            removed.add(Item.getItemFromBlock(Blocks.furnace));
            if (brickFurnace != null) removed.add(Item.getItemFromBlock(brickFurnace));
            if (slabFurnace != null) removed.add(Item.getItemFromBlock(slabFurnace));
        }
        Block press = Config.pressNeedsSheets ? GameRegistry.findBlock("hbm", "tile.machine_press") : null;
        if (press != null) removed.add(Item.getItemFromBlock(press));

        Item berries = GameRegistry.findItem("TConstruct", "oreBerries");
        ItemStack berry = Config.furnaceNeedsIron && berries != null ? new ItemStack(berries) : null;
        Item tables = Config.partBuilderNeedsCopper ? GameRegistry.findItem("TConstruct", "ToolStationBlock") : null;
        Item pattern = GameRegistry.findItem("TConstruct", "blankPattern");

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
            if (berry != null && out.getItem() == Items.iron_ingot && !takeOut(recipe, berry)
                || pattern != null && out.getItem() == tables && isPartBuilder(out)) {
                it.remove();
                continue;
            }
            if (Config.planksNeedSaw && recipe.getRecipeSize() == 1 && isOre(out, "plankWood")) {
                ItemStack log = singleInput(recipe);
                if (log == null || !isOre(log, "logWood")) continue;
                saw.add(new ShapelessOreRecipe(out.copy(), log, "primToolsaw"));
                it.remove();
            }
        }
        recipes.addAll(saw);
        if (tables != null && pattern != null) {
            for (int wood = 1; wood < 4; wood++)
                recipes.add(partBuilder(tables, wood + 1, pattern, new ItemStack(Blocks.log, 1, wood)));
            recipes.add(partBuilder(tables, 1, pattern, "logWood"));
        }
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
        if (Config.furnaceNeedsIron && slabFurnace != null) recipes.add(
            new ShapedOreRecipe(
                slabFurnace,
                "SSS",
                "SIS",
                "SSS",
                'S',
                new ItemStack(Blocks.stone_slab, 1, 3),
                'I',
                Items.iron_ingot));
        if (press != null) recipes.add(
            new ShapedOreRecipe(
                press,
                "SSS",
                "FPB",
                'S',
                "sheetIron",
                'F',
                Blocks.furnace,
                'P',
                Blocks.piston,
                'B',
                "blockIron"));
    }

    /** Tinkers' has one for each vanilla wood */
    private static boolean isPartBuilder(ItemStack stack) {
        return stack.getItemDamage() >= 1 && stack.getItemDamage() <= 4;
    }

    private static IRecipe partBuilder(Item tables, int meta, Item pattern, Object log) {
        return new ShapedOreRecipe(
            new ItemStack(tables, 1, meta),
            "P",
            "C",
            "L",
            'P',
            pattern,
            'C',
            "ingotCopper",
            'L',
            log);
    }

    /** Makes the recipe refuse this item, false when it can't be made without it */
    @SuppressWarnings("unchecked")
    private static boolean takeOut(IRecipe recipe, ItemStack item) {
        List<Object> inputs;
        if (recipe instanceof ShapedOreRecipe) inputs = Arrays.asList(((ShapedOreRecipe) recipe).getInput());
        else if (recipe instanceof ShapelessOreRecipe) inputs = ((ShapelessOreRecipe) recipe).getInput();
        else if (recipe instanceof ShapedRecipes)
            inputs = Arrays.asList((Object[]) ((ShapedRecipes) recipe).recipeItems);
        else if (recipe instanceof ShapelessRecipes)
            inputs = (List<Object>) (List<?>) ((ShapelessRecipes) recipe).recipeItems;
        else return true;
        for (int i = 0; i < inputs.size(); i++) {
            Object input = inputs.get(i);
            if (input instanceof ItemStack && OreDictionary.itemMatches((ItemStack) input, item, false)) return false;
            if (!(input instanceof List)) continue;
            List<ItemStack> left = new ArrayList<>((List<ItemStack>) input);
            if (!left.removeIf(stack -> OreDictionary.itemMatches(stack, item, false))) continue;
            if (left.isEmpty()) return false;
            inputs.set(i, left);
        }
        return true;
    }

    private static ItemStack singleInput(IRecipe recipe) {
        Object input = null;
        if (recipe instanceof ShapedRecipes) {
            input = ((ShapedRecipes) recipe).recipeItems[0];
        } else if (recipe instanceof ShapelessRecipes) {
            input = ((ShapelessRecipes) recipe).recipeItems.get(0);
        } else if (recipe instanceof ShapedOreRecipe) {
            input = ((ShapedOreRecipe) recipe).getInput()[0];
        } else if (recipe instanceof ShapelessOreRecipe) {
            input = ((ShapelessOreRecipe) recipe).getInput()
                .get(0);
        }
        if (input instanceof List && !((List<?>) input).isEmpty()) input = ((List<?>) input).get(0);
        return input instanceof ItemStack ? ((ItemStack) input).copy() : null;
    }
}
