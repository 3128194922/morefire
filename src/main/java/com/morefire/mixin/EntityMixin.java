package com.morefire.mixin;

import com.morefire.EntityFireState;
import com.morefire.MoreFireEntityAccess;
import com.morefire.MoreFireEntityData;
import com.morefire.MoreFireRuntime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mixin(Entity.class)
public abstract class EntityMixin implements MoreFireEntityAccess {
    @Unique private final EntityFireState morefire$fireState = new EntityFireState();
    @Unique private final Set<UUID> morefire$activeModifiers = new HashSet<>();
    @Unique private ResourceLocation morefire$syncedFireId;

    @Override public EntityFireState morefire$fireState() { return morefire$fireState; }
    @Override public ResourceLocation morefire$syncedFireId() { return morefire$syncedFireId; }
    @Override public Set<UUID> morefire$activeModifierIds() { return morefire$activeModifiers; }

    @Override
    public void morefire$setSyncedFireId(ResourceLocation id) {
        morefire$syncedFireId = id;
        Entity entity = (Entity) (Object) this;
        if (entity.getEntityData().get(MoreFireEntityData.FIRE_ID) != null) {
            entity.getEntityData().set(MoreFireEntityData.FIRE_ID, id == null ? "" : id.toString());
        }
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void morefire$defineData(CallbackInfo callback) {
        ((Entity) (Object) this).getEntityData().define(MoreFireEntityData.FIRE_ID, "");
    }

    @Inject(method = "onSyncedDataUpdated", at = @At("HEAD"))
    private void morefire$readData(EntityDataAccessor<?> key, CallbackInfo callback) {
        if (key.equals(MoreFireEntityData.FIRE_ID)) {
            String value = ((Entity) (Object) this).getEntityData().get(MoreFireEntityData.FIRE_ID);
            morefire$syncedFireId = value == null || value.isEmpty() ? null : ResourceLocation.tryParse(value);
            if (morefire$syncedFireId != null && morefire$fireState.currentFireId() == null) {
                morefire$fireState.ignite(morefire$syncedFireId, ((Entity) (Object) this).getRemainingFireTicks());
            }
        }
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void morefire$tick(CallbackInfo callback) {
        MoreFireRuntime.tickEntity((Entity) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void morefire$save(CompoundTag tag, CallbackInfo callback) {
        if (morefire$fireState.currentFireId() != null) tag.putString("MoreFireId", morefire$fireState.currentFireId().toString());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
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
