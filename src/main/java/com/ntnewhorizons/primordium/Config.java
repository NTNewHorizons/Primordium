package com.ntnewhorizons.primordium;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    private static final String PROGRESSION = "progression";
    private static final String WORLD = "world";
    private static final String SURVIVAL = "survival";
    private static final String TIMES = "times";

    public static Configuration configuration;

    public static boolean removeVanillaTools = true;
    public static boolean furnaceNeedsIron = true;
    public static boolean logsNeedAxe = true;
    public static boolean planksNeedSaw = true;
    public static boolean fellTrees = true;

    public static boolean thirst = true;
    public static int waterMinutes = 30;
    public static boolean foodRots = true;
    public static int foodDays = 12;
    public static boolean pests = true;
    public static boolean chestRules = true;
    public static boolean landslides = true;
    public static float caveInChance = 0.04F;
    public static int daysPerMonth = 3;
    public static int torchDays = 3;
    public static boolean animals = true;
    public static boolean hides = true;
    public static int growDays = 4;
    public static int looseRocks = 3;
    public static boolean veinStones = true;

    public static int pitKilnTicks = 6000;
    public static int charcoalTicks = 6000;
    public static int bloomeryTicks = 6000;

    public static void init(File configFile) {
        configuration = new Configuration(configFile);
        synchronizeConfiguration();
    }

    public static void synchronizeConfiguration() {
        removeVanillaTools = bool(
            PROGRESSION,
            "removeVanillaTools",
            true,
            "Wooden and stone tools can't be crafted, knap them instead");
        furnaceNeedsIron = bool(
            PROGRESSION,
            "furnaceNeedsIron",
            true,
            "The furnace needs a wrought iron ingot. This puts the Tinkers' smeltery and NTM's machines after the bloomery");
        logsNeedAxe = bool(PROGRESSION, "logsNeedAxe", true, "Logs can't be broken without an axe");
        planksNeedSaw = bool(
            PROGRESSION,
            "planksNeedSaw",
            true,
            "A log gives 2 planks by hand and the full amount with a saw");
        fellTrees = bool(
            PROGRESSION,
            "fellTrees",
            true,
            "Primordium axes cut down the whole tree. Off when Smart Tree Felling is installed");

        thirst = bool(SURVIVAL, "thirst", true, "Players need water");
        waterMinutes = configuration
            .getInt("waterMinutes", SURVIVAL, 30, 1, 1000, "Minutes until a full player is dry");
        foodRots = bool(SURVIVAL, "foodRots", true, "Food goes bad. NTM's canned food and golden apples never do");
        foodDays = configuration
            .getInt("foodDays", SURVIVAL, 12, 1, 10000, "Days food from vanilla and other mods stays good");
        pests = bool(SURVIVAL, "pests", true, "Fresh food in chests attracts silverfish");
        chestRules = bool(SURVIVAL, "chestRules", true, "Huge things like anvils and barrels don't fit into chests");
        landslides = bool(
            SURVIVAL,
            "landslides",
            true,
            "Dirt, clay and cobblestone fall when a player digs away what holds them");
        caveInChance = configuration.getFloat(
            "caveInChance",
            SURVIVAL,
            0.04F,
            0,
            1,
            "Chance that mining rock below y 60 brings the ceiling down, 0 turns it off");
        torchDays = configuration
            .getInt("torchDays", SURVIVAL, 3, 0, 1000, "Days a primitive torch burns, 0 is forever");
        animals = bool(
            SURVIVAL,
            "animals",
            true,
            "Farm animals have a sex, get used to you and are pregnant before they give birth");
        hides = bool(SURVIVAL, "hides", true, "Animals drop raw hides instead of leather");
        growDays = configuration.getInt("growDays", SURVIVAL, 4, 1, 100, "Days until a young animal is grown up");
        daysPerMonth = configuration
            .getInt("daysPerMonth", TIMES, 3, 1, 100, "Days in a month, fruit is ripe once a year");
        looseRocks = configuration
            .getInt("looseRocks", WORLD, 3, 0, 32, "Loose rocks and sticks on the ground per chunk");
        veinStones = bool(WORLD, "veinStones", true, "Small ore stones on the ground above NTNH's rich ore veins");

        pitKilnTicks = configuration.getInt("pitKilnTicks", TIMES, 6000, 20, 1000000, "How long a pit kiln burns");
        charcoalTicks = configuration
            .getInt("charcoalTicks", TIMES, 6000, 20, 1000000, "How long a charcoal pit burns");
        bloomeryTicks = configuration.getInt("bloomeryTicks", TIMES, 6000, 20, 1000000, "How long a bloomery burns");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static boolean bool(String category, String name, boolean def, String comment) {
        return configuration.getBoolean(name, category, def, comment);
    }
}
