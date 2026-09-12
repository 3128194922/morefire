package com.morefire;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;
import java.util.UUID;

public interface MoreFireEntityAccess {
    EntityFireState morefire$fireState();
    ResourceLocation morefire$syncedFireId();
    void morefire$setSyncedFireId(ResourceLocation id);
    Set<UUID> morefire$activeModifierIds();
}
