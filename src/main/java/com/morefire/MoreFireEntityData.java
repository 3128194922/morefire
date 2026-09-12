package com.morefire;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;

public final class MoreFireEntityData {
    public static final EntityDataAccessor<String> FIRE_ID =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.STRING);

    private MoreFireEntityData() {
    }
}
