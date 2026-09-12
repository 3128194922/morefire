package com.morefire;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;

public final class MoreFireEntityData {
    public static final EntityDataAccessor<String> FIRE_ID =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> FIRE_COLOR =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Boolean> VANILLA_ENTITY_FIRE_ANIMATION =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> ENTITY_WATER_EXTINGUISH =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> ENTITY_RAIN_EXTINGUISH =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);

    /** Forces the accessors to be allocated while Entity is initializing, before subclasses reserve IDs. */
    public static void initialize() {
    }

    private MoreFireEntityData() {
    }
}
