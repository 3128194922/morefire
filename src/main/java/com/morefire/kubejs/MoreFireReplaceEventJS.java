package com.morefire.kubejs;

import com.morefire.MoreFireRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class MoreFireReplaceEventJS extends dev.latvian.mods.kubejs.event.EventJS {
    private final MoreFireRuntime.FireReplaceContext context;

    public MoreFireReplaceEventJS(MoreFireRuntime.FireReplaceContext context) { this.context = context; }
    public Entity getEntity() { return context.entity(); }
    public String getCurrentFireId() { return context.currentFireId().toString(); }
    public String getAttemptFireId() { return context.attemptedFireId().toString(); }
    public String getAttemptedFireId() { return context.attemptedFireId().toString(); }
    public void setFireId(Object value) { ResourceLocation id = MoreFireBinding.id(value); if (id != null) context.setAttemptedFireId(id); }
    public int getRemainingFireTicks() { return context.remainingFireTicks(); }
    public int getFireTicks() { return context.fireTicks(); }
    public void setFireTicks(int ticks) { context.setFireTicks(ticks); }
    public void cancelEvent() { context.cancel(); }
}
