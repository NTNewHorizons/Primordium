package com.ntnewhorizons.primordium.item;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.ntnewhorizons.primordium.Primordium;
import com.ntnewhorizons.primordium.heat.Metal;

import cpw.mods.fml.common.registry.GameRegistry;

public class PItems {

    /** NTNH's 21 rich ores, then tin, which only comes from panning */
    public static final String[] ORES = { "iron", "copper", "aluminium", "asbestos", "beryllium", "coal", "diamond",
        "fluorite", "gold", "lapis", "lead", "lignite", "lithium", "niter", "redstone", "sulfur", "thorium", "titanium",
        "tungsten", "uranium", "zinc", "tin" };
    private static final String[] ORE_DICT = { "Iron", "Copper", "Aluminum", "Asbestos", "Beryllium", "Coal", "Diamond",
        "Fluorite", "Gold", "Lapis", "Lead", "Lignite", "Lithium", "Saltpeter", "Redstone", "Sulfur", "Thorium",
        "Titanium", "Tungsten", "Uranium", "Zinc", "Tin" };

    public static final String[] INGOTS = { "copper", "tin", "bronze", "zinc", "lead", "pig_iron", "steel" };
    private static final String[] MATERIALS = { "flux", "fire_brick", "resin", "cordage", "raw_hide_small",
        "raw_hide_medium", "raw_hide_large", "soaked_hide_small", "soaked_hide_medium", "soaked_hide_large",
        "scraped_hide_small", "scraped_hide_medium", "scraped_hide_large", "prepared_hide_small",
        "prepared_hide_medium", "prepared_hide_large", "tannin_bark", "handstone", "horn" };
    private static final String[] POTTERY = { "jug", "bowl", "brick", "pot", "crucible", "fire_brick" };

    public static Item rock;
    public static Item straw;
    public static Item horseMeat;
    public static Item cookedHorseMeat;
    public static Item liquid;
    public static Item firestarter;
    public static Item bowDrill;
    public static Item flintPyrite;
    public static Item bloom;
    public static Item tuyere;
    public static Item grill;
    public static Item pot;
    public static Item spear;
    public static Item fireClay;
    public static Item jug;
    public static Item woodenBucket;
    public static Item pan;
    public static ItemMulti smallOre;
    public static ItemMulti ingot;
    public static ItemMulti unfired;
    public static ItemVessel vessel;
    public static ItemMold mold;
    /** Plain items without any behaviour, by name */
    public static final Map<String, Item> material = new LinkedHashMap<>();
    public static final Map<ItemPart.Kind, ItemPart> parts = new EnumMap<>(ItemPart.Kind.class);
    public static final Map<PMaterial, Item[]> armor = new EnumMap<>(PMaterial.class);
    public static final Map<PMaterial, Item> shields = new EnumMap<>(PMaterial.class);
    public static final Map<PMaterial, Item> shears = new EnumMap<>(PMaterial.class);
    public static final Map<String, Item> instruments = new java.util.HashMap<>();
    public static final Map<ToolType, ItemToolHead> heads = new EnumMap<>(ToolType.class);
    public static final Map<PMaterial, Map<ToolType, Item>> tools = new EnumMap<>(PMaterial.class);

    public static void register() {
        rock = add(new ItemKnappable("rock"), "rock");
        straw = add(new ItemPrim("straw"), "straw");
        horseMeat = add(meat("horse_meat", 3, 0.3F), "horse_meat");
        cookedHorseMeat = add(meat("cooked_horse_meat", 8, 0.8F), "cooked_horse_meat");
        firestarter = add(new ItemFirestarter("firestarter", 8, 50), "firestarter");
        bowDrill = add(new ItemFirestarter("bow_drill", 40, 80), "bow_drill");
        flintPyrite = add(new ItemFirestarter("flint_pyrite", 64, 100), "flint_pyrite");
        smallOre = add(new ItemMulti("small_ore", ORES), "small_ore");
        ingot = add(new ItemMulti("ingot", INGOTS), "ingot");
        bloom = add(new ItemPrim("bloom"), "bloom");
        for (String name : MATERIALS) material.put(name, add(new ItemPrim(name), name));
        for (ItemPart.Kind kind : ItemPart.Kind.values()) parts.put(kind, add(new ItemPart(kind), kind.id()));
        tuyere = add(
            new ItemPrim("tuyere").setMaxStackSize(1)
                .setMaxDamage(240),
            "tuyere");
        grill = add(new ItemPrim("grill").setMaxStackSize(16), "grill");
        pot = add(new ItemPrim("pot").setMaxStackSize(16), "pot");
        spear = add(new ItemSpear(), "wooden_spear");
        fireClay = add(new ItemKnappable("fire_clay"), "fire_clay");
        jug = add(new ItemDrinkware("jug", 4), "jug");
        woodenBucket = add(new ItemDrinkware("wooden_bucket", 4), "wooden_bucket");

        liquid = add(new ItemLiquid(), "liquid");

        instrument("flute", "note.harp", 1, 12);
        instrument("lyre", "note.harp", 0.5F, 24);
        instrument("ox_horn", "note.bass", 0.5F, 24);
        instrument("conch", "note.bass", 0.5F, 18);
        instrument("bugle", "note.pling", 0.5F, 24);
        instrument("drum", "note.bd", 0.5F, 24);
        instrument("small_drum", "note.snare", 0.5F, 24);

        int molds = ToolType.values().length + 1;
        String[] clay = new String[molds + 2 + POTTERY.length];
        clay[0] = "vessel";
        clay[1] = "pan";
        for (int i = 0; i < molds; i++) clay[i + 2] = "mold_" + ItemMold.name(i);
        System.arraycopy(POTTERY, 0, clay, molds + 2, POTTERY.length);
        unfired = add(new ItemMulti("unfired", clay), "unfired");
        unfired.setMaxStackSize(16);
        vessel = add(new ItemVessel(), "vessel");
        pan = add(new ItemPan(), "pan");
        mold = add(new ItemMold(), "mold");

        for (ToolType type : ToolType.values()) heads.put(type, add(new ItemToolHead(type), "head_" + type.id()));
        for (PMaterial metal : PMaterial.values()) if (metal != PMaterial.STONE) registerGear(metal);
        for (PMaterial material : PMaterial.values()) {
            Map<ToolType, Item> set = new EnumMap<>(ToolType.class);
            for (ToolType type : ToolType.values()) {
                if (material.has(type)) set.put(type, add(createTool(type, material), type.id() + "_" + material.id()));
            }
            tools.put(material, set);
        }

        for (int i = 0; i < ORES.length; i++)
            OreDictionary.registerOre("oreSmall" + ORE_DICT[i], new ItemStack(smallOre, 1, i));
        for (String name : new String[] { "listAllmeatraw", "listAllhorseraw" })
            OreDictionary.registerOre(name, horseMeat);
        for (String name : new String[] { "listAllmeatcooked", "listAllhorsecooked" })
            OreDictionary.registerOre(name, cookedHorseMeat);
        for (int i = 0; i < INGOTS.length; i++)
            OreDictionary.registerOre("ingot" + ingotMetal(i).dict, new ItemStack(ingot, 1, i));
        for (ItemPart part : parts.values()) for (Metal metal : Metal.values()) if (ItemPart.exists(metal))
            OreDictionary.registerOre(part.kind.dict + metal.dict, new ItemStack(part, 1, metal.ordinal()));
    }

    private static void instrument(String name, String sound, float lowest, int notes) {
        instruments.put(name, add(new ItemInstrument(name, sound, lowest, notes), name));
    }

    /** As filling as beef */
    private static Item meat(String name, int hunger, float saturation) {
        return new ItemFood(hunger, saturation, true).setUnlocalizedName(Primordium.MODID + "." + name)
            .setTextureName(Primordium.MODID + ":" + name)
            .setCreativeTab(Primordium.TAB);
    }

    private static void registerGear(PMaterial metal) {
        shields.put(metal, add(new ItemShield(metal), "shield_" + metal.id()));
        shears.put(
            metal,
            add(
                new ItemShears().setMaxDamage(metal.tool.getMaxUses())
                    .setUnlocalizedName(Primordium.MODID + ".shears_" + metal.id())
                    .setTextureName("shears")
                    .setCreativeTab(Primordium.TAB),
                "shears_" + metal.id()));
        if (metal == PMaterial.IRON) {
            armor.put(
                metal,
                new Item[] { Items.iron_helmet, Items.iron_chestplate, Items.iron_leggings, Items.iron_boots });
            return;
        }
        Item[] set = new Item[4];
        ArmorMaterial armorMaterial = metal.armorMaterial();
        for (int i = 0; i < 4; i++)
            set[i] = add(new ItemPrimArmor(armorMaterial, i, metal), ItemPrimArmor.PIECES[i] + "_" + metal.id());
        armor.put(metal, set);
    }

    public static Metal ingotMetal(int meta) {
        return Metal.valueOf(INGOTS[meta].toUpperCase());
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
