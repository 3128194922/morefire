package com.morefire.mixin;

import com.morefire.EntityFireState;
import com.morefire.MoreFireEntityAccess;
import com.morefire.MoreFireEntityData;
import com.morefire.MoreFireRuntime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mixin(Entity.class)
public abstract class EntityMixin implements MoreFireEntityAccess {
    @Unique private final EntityFireState morefire$fireState = new EntityFireState();
    @Unique private final Set<UUID> morefire$activeModifiers = new HashSet<>();
    @Unique private ResourceLocation morefire$syncedFireId;
    @Unique private int morefire$syncedFireColor = -1;
    @Unique private boolean morefire$useVanillaEntityFireAnimation;
    @Unique private boolean morefire$entityWaterExtinguish = true;
    @Unique private boolean morefire$entityRainExtinguish = true;

    @Override public EntityFireState morefire$fireState() { return morefire$fireState; }
    @Override public ResourceLocation morefire$syncedFireId() { return morefire$syncedFireId; }
    @Override public int morefire$syncedFireColor() { return morefire$syncedFireColor; }
    @Override public boolean morefire$useVanillaEntityFireAnimation() { return morefire$useVanillaEntityFireAnimation; }
    @Override public boolean morefire$entityWaterExtinguish() { return morefire$entityWaterExtinguish; }
    @Override public boolean morefire$entityRainExtinguish() { return morefire$entityRainExtinguish; }
    @Override public Set<UUID> morefire$activeModifierIds() { return morefire$activeModifiers; }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void morefire$initializeData(CallbackInfo callback) {
        MoreFireEntityData.initialize();
    }

    @Override
    public void morefire$setSyncedFireId(ResourceLocation id) {
        morefire$syncedFireId = id;
        Entity entity = (Entity) (Object) this;
        if (entity.getEntityData().get(MoreFireEntityData.FIRE_ID) != null) {
            entity.getEntityData().set(MoreFireEntityData.FIRE_ID, id == null ? "" : id.toString());
        }
    }

    @Override
    public void morefire$setSyncedFireColor(int color) {
        morefire$syncedFireColor = color < 0 ? -1 : color & 0xFFFFFF;
        Entity entity = (Entity) (Object) this;
        if (entity.getEntityData().get(MoreFireEntityData.FIRE_COLOR) != null) {
            entity.getEntityData().set(MoreFireEntityData.FIRE_COLOR, morefire$syncedFireColor);
        }
    }

    @Override
    public void morefire$setUseVanillaEntityFireAnimation(boolean value) {
        morefire$useVanillaEntityFireAnimation = value;
        Entity entity = (Entity) (Object) this;
        if (entity.getEntityData().get(MoreFireEntityData.VANILLA_ENTITY_FIRE_ANIMATION) != null) {
            entity.getEntityData().set(MoreFireEntityData.VANILLA_ENTITY_FIRE_ANIMATION, value);
        }
    }

    @Override
    public void morefire$setEntityExtinguishPolicy(boolean water, boolean rain) {
        morefire$entityWaterExtinguish = water;
        morefire$entityRainExtinguish = rain;
        Entity entity = (Entity) (Object) this;
        if (entity.getEntityData().get(MoreFireEntityData.ENTITY_WATER_EXTINGUISH) != null) {
            entity.getEntityData().set(MoreFireEntityData.ENTITY_WATER_EXTINGUISH, water);
        }
        if (entity.getEntityData().get(MoreFireEntityData.ENTITY_RAIN_EXTINGUISH) != null) {
            entity.getEntityData().set(MoreFireEntityData.ENTITY_RAIN_EXTINGUISH, rain);
        }
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("TAIL"))
    private void morefire$defineData(CallbackInfo callback) {
        ((Entity) (Object) this).getEntityData().define(MoreFireEntityData.FIRE_ID, "");
        ((Entity) (Object) this).getEntityData().define(MoreFireEntityData.FIRE_COLOR, -1);
        ((Entity) (Object) this).getEntityData().define(MoreFireEntityData.VANILLA_ENTITY_FIRE_ANIMATION, false);
        ((Entity) (Object) this).getEntityData().define(MoreFireEntityData.ENTITY_WATER_EXTINGUISH, true);
        ((Entity) (Object) this).getEntityData().define(MoreFireEntityData.ENTITY_RAIN_EXTINGUISH, true);
    }

    @Inject(method = "onSyncedDataUpdated(Lnet/minecraft/network/syncher/EntityDataAccessor;)V", at = @At("HEAD"))
    private void morefire$readData(EntityDataAccessor<?> key, CallbackInfo callback) {
        if (key.equals(MoreFireEntityData.FIRE_ID)) {
            String value = ((Entity) (Object) this).getEntityData().get(MoreFireEntityData.FIRE_ID);
            morefire$syncedFireId = value == null || value.isEmpty() ? null : ResourceLocation.tryParse(value);
            if (morefire$syncedFireId == null) {
                morefire$fireState.clear();
            } else if (morefire$fireState.currentFireId() == null) {
                morefire$fireState.ignite(morefire$syncedFireId, ((Entity) (Object) this).getRemainingFireTicks());
            }
        }
        if (key.equals(MoreFireEntityData.FIRE_COLOR)) {
            morefire$syncedFireColor = ((Entity) (Object) this).getEntityData().get(MoreFireEntityData.FIRE_COLOR);
        }
        if (key.equals(MoreFireEntityData.VANILLA_ENTITY_FIRE_ANIMATION)) {
            morefire$useVanillaEntityFireAnimation = ((Entity) (Object) this).getEntityData()
                    .get(MoreFireEntityData.VANILLA_ENTITY_FIRE_ANIMATION);
        }
        if (key.equals(MoreFireEntityData.ENTITY_WATER_EXTINGUISH)) {
            morefire$entityWaterExtinguish = ((Entity) (Object) this).getEntityData()
                    .get(MoreFireEntityData.ENTITY_WATER_EXTINGUISH);
        }
        if (key.equals(MoreFireEntityData.ENTITY_RAIN_EXTINGUISH)) {
            morefire$entityRainExtinguish = ((Entity) (Object) this).getEntityData()
                    .get(MoreFireEntityData.ENTITY_RAIN_EXTINGUISH);
        }
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void morefire$tick(CallbackInfo callback) {
        MoreFireRuntime.tickEntity((Entity) (Object) this);
    }

    @Inject(method = "clearFire", at = @At("HEAD"), cancellable = true)
    private void morefire$preserveWaterFire(CallbackInfo callback) {
        if (MoreFireRuntime.shouldPreserveFireFromEnvironment((Entity) (Object) this)) callback.cancel();
    }

    @Inject(method = "extinguishFire", at = @At("HEAD"), cancellable = true)
    private void morefire$preserveEnvironmentFire(CallbackInfo callback) {
        if (MoreFireRuntime.shouldPreserveFireFromEnvironment((Entity) (Object) this)) callback.cancel();
    }

    @Inject(method = "playEntityOnFireExtinguishedSound", at = @At("HEAD"), cancellable = true)
    private void morefire$suppressEnvironmentExtinguishSound(CallbackInfo callback) {
        if (MoreFireRuntime.shouldPreserveFireFromEnvironment((Entity) (Object) this)) callback.cancel();
    }

    @Inject(method = "setRemainingFireTicks", at = @At("HEAD"), cancellable = true)
    private void morefire$preserveNegativeEnvironmentFireTicks(int ticks, CallbackInfo callback) {
        Entity entity = (Entity) (Object) this;
        if (MoreFireRuntime.shouldBlockEnvironmentFireClear(
                ticks,
                entity.isInWaterRainOrBubble(),
                MoreFireRuntime.shouldPreserveFireFromEnvironment(entity))) {
            callback.cancel();
        }
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
            method = "baseTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setRemainingFireTicks(I)V"))
    private void morefire$environmentFireTicks(Entity entity, int ticks) {
        if (MoreFireRuntime.shouldBlockEnvironmentFireClear(
                ticks,
                entity.isInWaterRainOrBubble(),
                MoreFireRuntime.shouldPreserveFireFromEnvironment(entity))) {
            return;
        }
        entity.setRemainingFireTicks(ticks);
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
            method = "baseTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean morefire$customBaseTickDamage(Entity entity, DamageSource source, float amount) {
        return MoreFireRuntime.handleEntityFireDamage(entity, source, amount);
    }

    @Inject(method = "saveWithoutId(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"))
    private void morefire$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> callback) {
        if (morefire$fireState.currentFireId() != null) tag.putString("MoreFireId", morefire$fireState.currentFireId().toString());
    }

    @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
    private void morefire$load(CompoundTag tag, CallbackInfo callback) {
        if (tag.contains("MoreFireId") && ((Entity) (Object) this).getRemainingFireTicks() > 0) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("MoreFireId"));
            if (id != null) {
                morefire$fireState.ignite(id, ((Entity) (Object) this).getRemainingFireTicks());
                morefire$syncedFireId = id;
            }
        }
    }
}
