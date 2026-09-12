package com.morefire;

import net.minecraft.resources.ResourceLocation;

final class MoreFireColors {
    private MoreFireColors() {
    }

    static int resolve(ResourceLocation id) {
        if (id.equals(new ResourceLocation("minecraft", "soul_fire"))) return 0x4CFFF2;
        if (id.getPath().contains("living_fire")) return 0x77FF62;
        if (id.getPath().contains("ender_fire")) return 0xB15CFF;
        if (id.getPath().contains("ancient_fire")) return 0xFF4A20;
        if (id.getPath().contains("cupric_fire")) return 0x4ED7CE;
        return FireColor.DEFAULT;
    }
}
