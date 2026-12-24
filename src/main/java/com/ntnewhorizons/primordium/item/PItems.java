package com.ntnewhorizons.primordium.item;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.common.registry.GameRegistry;

public class PItems {

    /** NTNH's 21 rich ores, then tin, which only comes from panning */
    public static final String[] ORES = { "iron", "copper", "aluminium", "asbestos", "beryllium", "coal", "diamond",
        "fluorite", "gold", "lapis", "lead", "lignite", "lithium", "niter", "redstone", "sulfur", "thorium", "titanium",
        "tungsten", "uranium", "zinc", "tin", "silver" };
    private static final String[] ORE_DICT = { "Iron", "Copper", "Aluminum", "Asbestos", "Beryllium", "Coal", "Diamond",
        "Fluorite", "Gold", "Lapis", "Lead", "Lignite", "Lithium", "Saltpeter", "Redstone", "Sulfur", "Thorium",
        "Titanium", "Tungsten", "Uranium", "Zinc", "Tin", "Silver" };

    private static final String[] INGOTS = { "copper", "tin", "bronze", "silver", "zinc", "lead", "black_bronze",
        "brass", "rose_gold", "sterling_silver", "pewter", "pig_iron", "steel", "black_steel", "red_steel",
        "blue_steel" };
    private static final String[] MATERIALS = { "fish_hook", "flux", "fire_brick", "resin", "cordage", "pole", "wicker",
        "raw_hide_small", "raw_hide_medium", "raw_hide_large", "soaked_hide_small", "soaked_hide_medium",
        "soaked_hide_large", "scraped_hide_small", "scraped_hide_medium", "scraped_hide_large", "prepared_hide_small",
        "prepared_hide_medium", "prepared_hide_large", "parchment", "tannin_bark", "sinew", "wool_yarn", "wool_cloth",
        "silk_cloth", "linen_cloth", "burlap_cloth", "cotton_cloth", "jute_fiber", "flax_fiber", "cotton",
        "papyrus_strip", "spindle", "needle", "glue", "tallow", "beeswax", "honeycomb", "salt", "wood_ash", "lime",
        "compost", "potash", "mortar", "mud_brick", "daub", "plaster", "roof_tile", "slate", "glass_batch", "gem_dust",
        "bow_limb", "leather_strap", "wood_gear", "handstone", "sail", "paddle_wheel", "bronze_gear", "pulp",
        "wool_felt", "olive_paste", "ink", "blubber", "rennet", "horn", "spindle_head", "jute", "flax", "madder",
        "weld", "woad", "obsidian_shard", "agave", "papyrus", "canola", "alfalfa" };

    public static Item rock;
    public static Item straw;
    public static Item firestarter;
    public static Item bloom;
    public static final Map<ItemPart.Kind, ItemPart> parts = new EnumMap<>(ItemPart.Kind.class);
    public static final Map<PMaterial, Item[]> armor = new EnumMap<>(PMaterial.class);
    public static final Map<PMaterial, Item> shields = new EnumMap<>(PMaterial.class);
    public static final Map<PMaterial, Item> shears = new EnumMap<>(PMaterial.class);
    /** Plain items without any behaviour, by name */
    public static final Map<String, Item> material = new java.util.LinkedHashMap<>();
    public static Item tuyere;
    public static Item grill;
    public static Item redBucket;
    public static Item blueBucket;
    public static Item sling;
    public static Item spear;
    public static Item macuahuitl;
    public static ItemPrimFood food;
    public static ItemMulti seeds;
    public static ItemMulti cutting;
    public static ItemMulti roughGem;
    public static ItemMulti gem;
    public static Item fireClay;
    public static Item jar;
    public static Item lens;
    public static Item lampGlass;
    public static Item jug;
    public static Item waterskin;
    public static Item woodenBucket;
    public static Item basket;
    public static Item sack;
    public static Item leatherBag;
    public static Item quiver;
    public static Item blowpipe;
    public static Item coracle;
    public static Item sextant;
    public static Item compositeBow;
    public static Item staff;
    public static Item bowDrill;
    public static Item flintPyrite;
    public static final Map<String, Item> instruments = new java.util.LinkedHashMap<>();
    /** Hat, shirt, trousers and shoes by cloth */
    public static final Map<String, Item[]> clothes = new java.util.LinkedHashMap<>();
    private static final String[] GEMS = { "agate", "amethyst", "beryl", "garnet", "jade", "jasper", "opal", "ruby",
        "sapphire", "topaz", "tourmaline" };
    private static final String[] POTTERY = { "jug", "large_vessel", "bowl", "flower_pot", "brick", "spindle_head",
        "roof_tile", "blowpipe", "pot", "crucible", "fire_brick" };
    public static Item lampFrame;
    public static ItemMulti smallOre;
    public static ItemMulti ingot;
    public static ItemMulti unfired;
    public static ItemVessel vessel;
    public static ItemMold mold;
    public static Item pan;

    public static final Map<ToolType, ItemToolHead> heads = new EnumMap<>(ToolType.class);
    public static final Map<PMaterial, Map<ToolType, Item>> tools = new EnumMap<>(PMaterial.class);

    public static void register() {
        rock = add(new ItemKnappable("rock"), "rock");
        straw = add(new ItemPrim("straw"), "straw");
        firestarter = add(new ItemFirestarter("firestarter", 8, 50), "firestarter");
        smallOre = add(new ItemMulti("small_ore", ORES), "small_ore");
        ingot = add(new ItemMulti("ingot", INGOTS), "ingot");
        bloom = add(new ItemPrim("bloom"), "bloom");
        for (String name : MATERIALS) material.put(name, add(new ItemPrim(name), name));
        for (ItemPart.Kind kind : ItemPart.Kind.values()) parts.put(kind, add(new ItemPart(kind), kind.id()));
        lampFrame = parts.get(ItemPart.Kind.LAMP_FRAME);
        tuyere = add(
            new ItemPrim("tuyere").setMaxStackSize(1)
                .setMaxDamage(240),
            "tuyere");
        redBucket = add(
            new ItemSteelBucket(
                "red_steel_bucket",
                net.minecraft.init.Blocks.water,
                net.minecraft.init.Blocks.flowing_water),
            "red_steel_bucket");
        blueBucket = add(
            new ItemSteelBucket(
                "blue_steel_bucket",
                net.minecraft.init.Blocks.lava,
                net.minecraft.init.Blocks.flowing_lava),
            "blue_steel_bucket");
        sling = add(new ItemSling(), "sling");
        spear = add(new ItemSpear(), "wooden_spear");
        macuahuitl = add(
            new net.minecraft.item.ItemSword(
                net.minecraftforge.common.util.EnumHelper.addToolMaterial("PRIMORDIUM_OBSIDIAN", 0, 90, 4F, 2F, 5))
                    .setUnlocalizedName(Primordium.MODID + ".macuahuitl")
                    .setTextureName(Primordium.MODID + ":macuahuitl")
                    .setCreativeTab(Primordium.TAB),
            "macuahuitl");
        food = add(new ItemPrimFood(), "food");
        seeds = add(new ItemSeeds(), "seeds");
        String[] fruits = new String[com.ntnewhorizons.primordium.farm.Fruit.values().length];
        for (int i = 0; i < fruits.length; i++) fruits[i] = com.ntnewhorizons.primordium.farm.Fruit.values()[i].id();
        cutting = add(new ItemMulti("cutting", java.util.Arrays.copyOf(fruits, 13)), "cutting");
        roughGem = add(new ItemMulti("rough_gem", GEMS), "rough_gem");
        gem = add(new ItemMulti("gem", GEMS), "gem");
        fireClay = add(new ItemKnappable("fire_clay"), "fire_clay");
        jar = add(new ItemPrim("jar"), "jar");
        lens = add(new ItemPrim("lens"), "lens");
        lampGlass = add(new ItemPrim("lamp_glass"), "lamp_glass");
        jug = add(new ItemDrinkware("jug", 4), "jug");
        waterskin = add(new ItemDrinkware("waterskin", 8), "waterskin");
        woodenBucket = add(new ItemDrinkware("wooden_bucket", 4), "wooden_bucket");
        basket = add(new ItemBag("basket", 8, false), "basket");
        sack = add(new ItemBag("sack", 12, false), "sack");
        leatherBag = add(new ItemBag("leather_bag", 18, false), "leather_bag");
        quiver = add(new ItemBag("quiver", 8, true), "quiver");
        blowpipe = add(new ItemUtility.Blowpipe(), "blowpipe");
        coracle = add(new ItemUtility.Coracle(), "coracle");
        sextant = add(new ItemUtility.Sextant(), "sextant");
        compositeBow = add(new ItemUtility.Bow(), "composite_bow");
        staff = add(
            new net.minecraft.item.ItemSword(PMaterial.STONE.tool).setUnlocalizedName(Primordium.MODID + ".staff")
                .setTextureName(Primordium.MODID + ":staff")
                .setCreativeTab(Primordium.TAB),
            "staff");
        bowDrill = add(new ItemFirestarter("bow_drill", 40, 80), "bow_drill");
        flintPyrite = add(new ItemFirestarter("flint_pyrite", 64, 100), "flint_pyrite");
        Object[][] sounds = { { "flute", "note.harp", 2F }, { "lyre", "note.harp", 1F }, { "ox_horn", "note.bass", 1F },
            { "conch", "note.bass", 0.7F }, { "bugle", "note.pling", 1F }, { "drum", "note.bd", 1F },
            { "small_drum", "note.snare", 1F } };
        for (Object[] sound : sounds) instruments.put(
            (String) sound[0],
            add(new ItemUtility.Instrument((String) sound[0], (String) sound[1], (Float) sound[2]), (String) sound[0]));
        Object[][] cloths = { { "straw", 0xD9C25A, 1 }, { "wool", 0xE8E4DC, 3 }, { "silk", 0xF4F0F8, 2 },
            { "linen", 0xD8CDA8, 2 }, { "burlap", 0xB09060, 1 }, { "cotton", 0xF4F4F0, 2 }, { "fur", 0x7A5A3C, 4 } };
        for (Object[] cloth : cloths) {
            int warm = (Integer) cloth[2];
            net.minecraft.item.ItemArmor.ArmorMaterial armorMaterial = net.minecraftforge.common.util.EnumHelper
                .addArmorMaterial(
                    "PRIMORDIUM_CLOTH_" + cloth[0],
                    3 + warm * 2,
                    new int[] { warm > 3 ? 1 : 0, warm > 1 ? 2 : 1, 1, warm > 2 ? 1 : 0 },
                    15);
            Item[] set = new Item[4];
            for (int i = 0; i < 4; i++) {
                String name = cloth[0] + "_" + new String[] { "hat", "shirt", "trousers", "shoes" }[i];
                set[i] = add(
                    new ItemPrimArmor(armorMaterial, i, name, cloth[0].equals("burlap") ? 0xC0A070 : 0xFFFFFF, true),
                    name);
            }
            clothes.put((String) cloth[0], set);
        }

        String[] clay = new String[ToolType.values().length + 3 + POTTERY.length];
        clay[0] = "vessel";
        clay[1] = "pan";
        for (int i = 0; i <= ToolType.values().length; i++) clay[i + 2] = "mold_" + ItemMold.name(i);
        System.arraycopy(POTTERY, 0, clay, ToolType.values().length + 3, POTTERY.length);
        unfired = add(new ItemMulti("unfired", clay), "unfired");
        unfired.setMaxStackSize(16);
        vessel = add(new ItemVessel(), "vessel");
        pan = add(new ItemPan(), "pan");
        mold = add(new ItemMold(), "mold");

        for (ToolType type : ToolType.values()) heads.put(type, add(new ItemToolHead(type), "head_" + type.id()));
        for (PMaterial metal : PMaterial.values()) {
            if (metal == PMaterial.STONE) continue;
            shields.put(metal, add(new ItemShield(metal), "shield_" + metal.id()));
            shears.put(
                metal,
                add(
                    new net.minecraft.item.ItemShears().setMaxDamage(metal.tool.getMaxUses())
                        .setUnlocalizedName(Primordium.MODID + ".shears_" + metal.id())
                        .setTextureName("shears")
                        .setCreativeTab(Primordium.TAB),
                    "shears_" + metal.id()));
            Item[] set = new Item[4];
            if (metal == PMaterial.IRON) {
                set = new Item[] { net.minecraft.init.Items.iron_helmet, net.minecraft.init.Items.iron_chestplate,
                    net.minecraft.init.Items.iron_leggings, net.minecraft.init.Items.iron_boots };
            } else {
                net.minecraft.item.ItemArmor.ArmorMaterial armorMaterial = metal.armorMaterial();
                for (int i = 0; i < 4; i++) {
                    String name = ItemPrimArmor.PIECES[i] + "_" + metal.id();
                    set[i] = add(new ItemPrimArmor(armorMaterial, i, name, metal.color, false), name);
                }
            }
            armor.put(metal, set);
        }
        for (PMaterial material : PMaterial.values()) {
            Map<ToolType, Item> set = new EnumMap<>(ToolType.class);
            for (ToolType type : ToolType.values()) {
                if (material.has(type)) set.put(type, add(createTool(type, material), type.id() + "_" + material.id()));
            }
            tools.put(material, set);
        }

        for (int i = 0; i < ORES.length; i++)
            OreDictionary.registerOre("oreSmall" + ORE_DICT[i], new ItemStack(smallOre, 1, i));
        for (int i = 0; i < INGOTS.length; i++) OreDictionary.registerOre(
            "ingot" + com.ntnewhorizons.primordium.heat.Metal.valueOf(INGOTS[i].toUpperCase()).dict,
            new ItemStack(ingot, 1, i));
        for (ItemPart part : parts.values())
            for (com.ntnewhorizons.primordium.heat.Metal metal : com.ntnewhorizons.primordium.heat.Metal.values()) {
                if (part.kind.dict != null && ItemPart.exists(metal))
                    OreDictionary.registerOre(part.kind.dict + metal.dict, new ItemStack(part, 1, metal.ordinal()));
            }
    }

    /** Names other mods' recipes know, called once everything is there */
    public static void registerOres() {
        for (int i = 0; i < GEMS.length; i++) OreDictionary.registerOre(
            "gem" + Character.toUpperCase(GEMS[i].charAt(0)) + GEMS[i].substring(1),
            new ItemStack(gem, 1, i));
        OreDictionary.registerOre("lampFuel", new ItemStack(material.get("tallow")));
        OreDictionary.registerOre("lampFuel", new ItemStack(material.get("olive_paste")));
        OreDictionary.registerOre("clayFire", new ItemStack(fireClay));
        OreDictionary.registerOre("clothAny", new ItemStack(material.get("burlap_cloth")));
        for (String cloth : new String[] { "wool", "silk", "linen", "cotton" })
            OreDictionary.registerOre("clothAny", new ItemStack(material.get(cloth + "_cloth")));
        for (String flour : new String[] { "wheat", "barley", "rye", "oat", "rice", "maize" })
            OreDictionary.registerOre("foodFlour", food.stack(flour + "_flour", 1));
        for (String bread : new String[] { "barley", "rye", "oat", "rice", "maize" })
            OreDictionary.registerOre("primBread", food.stack(bread + "_bread", 1));
        OreDictionary.registerOre("primBread", net.minecraft.init.Items.bread);
        for (String plant : new String[] { "tomato", "onion", "cabbage", "yellow_pepper", "red_pepper", "squash",
            "beet", "radish" }) OreDictionary.registerOre("primVegetable", food.stack(plant, 1));
        OreDictionary.registerOre("primVegetable", net.minecraft.init.Items.carrot);
        for (com.ntnewhorizons.primordium.farm.Fruit fruit : com.ntnewhorizons.primordium.farm.Fruit.values())
            OreDictionary.registerOre("primFruit", fruit.getFruit(1));
        for (Item meat : new Item[] { net.minecraft.init.Items.cooked_beef, net.minecraft.init.Items.cooked_porkchop,
            net.minecraft.init.Items.cooked_chicken }) OreDictionary.registerOre("primCookedMeat", meat);
        OreDictionary.registerOre(
            "primCookedMeat",
            new ItemStack(net.minecraft.init.Items.cooked_fished, 1, OreDictionary.WILDCARD_VALUE));
        for (Item[] set : clothes.values()) for (Item piece : set)
            OreDictionary.registerOre("primClothes", new ItemStack(piece, 1, OreDictionary.WILDCARD_VALUE));
    }

    public static String oreDict(int ore) {
        return ORE_DICT[ore];
    }

    private static Item createTool(ToolType type, PMaterial material) {
        switch (type) {
            case PICKAXE:
                return new PrimPickaxe(material);
            case AXE:
                return new PrimAxe(material);
            case SHOVEL:
                return new PrimShovel(material);
            case HOE:
                return new PrimHoe(material);
            case SWORD:
                return new PrimSword(material);
            case KNIFE:
                return new PrimHandTool(type, material, 2F);
            case HAMMER:
                return new PrimHandTool(type, material, 3F);
            case MACE:
                return new PrimHandTool(type, material, 5F);
            case JAVELIN:
                return new ItemJavelin(material);
            case SCYTHE:
                return new ItemScythe(material);
            case CHISEL:
                return new ItemChisel(material);
            case TROWEL:
                return new ItemUtility.Trowel(material);
            case PROPICK:
                return new ItemPropick(material);
            default:
                return new PrimHandTool(type, material, 1F);
        }
    }

    private static <T extends Item> T add(T item, String name) {
        GameRegistry.registerItem(item, name);
        return item;
    }
}
