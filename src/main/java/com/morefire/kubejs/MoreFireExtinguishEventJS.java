package com.morefire.kubejs;

import com.morefire.MoreFireRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Locale;

public final class MoreFireExtinguishEventJS extends dev.latvian.mods.kubejs.event.EventJS {
    private final MoreFireRuntime.FireExtinguishContext context;

    public MoreFireExtinguishEventJS(MoreFireRuntime.FireExtinguishContext context) {
        this.context = context;
    }

    public Entity getEntity() { return context.entity(); }
    public Level getLevel() { return context.level(); }
    public BlockPos getPos() { return context.pos(); }
    public String getFireId() { return context.fireId().toString(); }
    public String getCause() { return context.cause().name().toLowerCase(Locale.ROOT); }
    public boolean isEntityFire() { return context.entityFire(); }
    public boolean isBlockFire() { return !context.entityFire(); }
}
