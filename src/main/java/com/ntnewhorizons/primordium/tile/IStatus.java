package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.util.IChatComponent;

/** What a block tells about itself in Waila, asked on the server */
public interface IStatus {

    void addStatus(List<IChatComponent> lines);
}
