package com.morefire;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;
import java.util.UUID;

public interface MoreFireEntityAccess {
    EntityFireState morefire$fireState();
    ResourceLocation morefire$syncedFireId();
    void morefire$setSyncedFireId(ResourceLocation id);
    int morefire$syncedFireColor();
    void morefire$setSyncedFireColor(int color);
    boolean morefire$useVanillaEntityFireAnimation();
    void morefire$setUseVanillaEntityFireAnimation(boolean value);
    boolean morefire$entityWaterExtinguish();
    boolean morefire$entityRainExtinguish();
    void morefire$setEntityExtinguishPolicy(boolean water, boolean rain);
    Set<UUID> morefire$activeModifierIds();
}
