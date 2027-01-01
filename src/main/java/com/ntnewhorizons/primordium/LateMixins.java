package com.ntnewhorizons.primordium;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

@LateMixin
public class LateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.primordium.late.json";
    }

    @Override
    public @Nonnull List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        if (loadedMods.contains("hbm")) {
            mixins.add("MixinBrickFurnace");
            mixins.add("MixinMartianBase");
        }
        if (loadedMods.contains("TConstruct")) mixins.add("MixinSlabFurnace");
        return mixins;
    }
}
