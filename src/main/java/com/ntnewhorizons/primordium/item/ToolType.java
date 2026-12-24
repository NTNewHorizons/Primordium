package com.ntnewhorizons.primordium.item;

public enum ToolType {

    PICKAXE(false, 100, "XXXXX", "X   X", "     ", "     ", "     "),
    AXE(true, 100, " X   ", "XXXX ", "XXXXX", "XXXX ", " X   "),
    SHOVEL(true, 100, " XXX ", " XXX ", " XXX ", " XXX ", "  X  "),
    HOE(true, 100, "XXXXX", "   XX", "     ", "     ", "     "),
    SWORD(false, 200, "    X", "   XX", " XXX ", "XXX  ", " X   "),
    KNIFE(true, 100, " X   ", " XX  ", " XX  ", " XX  ", " XX  "),
    HAMMER(true, 100, "XXXXX", "XXXXX", "  X  ", "     ", "     "),
    SAW(false, 100, "X    ", "XX   ", "XXX  ", " XXX ", "  XX "),
    JAVELIN(true, 100, "XXX  ", "XXXX ", "XXXXX", " XXX ", "  X  "),
    MACE(false, 200, "  X  ", " XXX ", " XXX ", " XXX ", "  X  "),
    CHISEL(false, 100, "  X  ", "  X  ", "  X  ", "  X  ", "  X  "),
    SCYTHE(false, 100, "XXXX ", " XXXX", "   XX", "    X", "     "),
    PROPICK(false, 100, "XXXXX", "X    ", "X    ", "     ", "     "),
    TROWEL(false, 100, "  X  ", " XXX ", " XXX ", "XXXXX", "XXXXX");

    public final boolean stone;
    public final boolean metal = true;
    public final int units;
    public final String[] pattern;

    ToolType(boolean stone, int units, String... pattern) {
        this.stone = stone;
        this.units = units;
        this.pattern = pattern;
    }

    public String id() {
        return name().toLowerCase();
    }
}
