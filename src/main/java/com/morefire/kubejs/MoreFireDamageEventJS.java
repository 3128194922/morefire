package com.morefire.kubejs;

import com.morefire.MoreFireRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;

public final class MoreFireDamageEventJS extends dev.latvian.mods.kubejs.event.EventJS {
    private final MoreFireRuntime.FireDamageContext context;

    public MoreFireDamageEventJS(MoreFireRuntime.FireDamageContext context) { this.context = context; }
    public Entity getEntity() { return context.entity(); }
    public Level getLevel() { return context.level(); }
    public BlockPos getPos() { return context.pos(); }
    public ResourceLocation getFireId() { return context.fireId(); }
    public float getAmount() { return context.amount(); }
    public DamageSource getDamageSource() { return context.damageSource(); }
    public String getDamageType() { return context.damageSource().typeHolder().unwrapKey().map(key -> key.location().toString()).orElse(null); }
    public void setAmount(float amount) { context.setAmount(amount); }
    public void cancelEvent() { context.cancel(); }
}
