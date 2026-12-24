package com.ntnewhorizons.primordium;

import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/** Twelve months, starts in June. Only decides when plants flower and carry fruit. */
public class Calendar {

    public static long day(World world) {
        return world.getTotalWorldTime() / 24000;
    }

    public static int month(World world) {
        return (int) ((day(world) / Config.daysPerMonth + 5) % 12);
    }

    public static int dayOfMonth(World world) {
        return (int) (day(world) % Config.daysPerMonth) + 1;
    }

    public static int year(World world) {
        return 1000 + (int) ((day(world) / Config.daysPerMonth + 5) / 12);
    }

    /** 0 spring, 1 summer, 2 autumn, 3 winter */
    public static int season(World world) {
        return (month(world) + 10) % 12 / 3;
    }

    public static String describe(World world) {
        return StatCollector.translateToLocalFormatted(
            "calendar.primordium.date",
            dayOfMonth(world),
            StatCollector.translateToLocal("calendar.primordium.month." + month(world)),
            year(world),
            StatCollector.translateToLocal("calendar.primordium.season." + season(world)));
    }
}
