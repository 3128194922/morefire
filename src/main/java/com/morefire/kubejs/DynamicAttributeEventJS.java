package com.morefire.kubejs;

import com.morefire.FireDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class DynamicAttributeEventJS {
    private final FireDefinition.DynamicContext context;

    public DynamicAttributeEventJS(FireDefinition.DynamicContext context) { this.context = context; }
    public Entity getEntity() { return context.entity(); }
    public ResourceLocation getFireId() { return context.fireId(); }
    public int getRemainingFireTicks() { return context.remainingFireTicks(); }
    public int getTotalFireTicks() { return context.totalFireTicks(); }
    public int getAge() { return context.age(); }
}
