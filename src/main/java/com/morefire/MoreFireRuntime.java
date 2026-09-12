package com.morefire;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;

public final class MoreFireRuntime {
    private static final List<FireDamageListener> DAMAGE_LISTENERS = new CopyOnWriteArrayList<>();
    private static final List<FireReplaceListener> REPLACE_LISTENERS = new CopyOnWriteArrayList<>();
    private static final Set<TrackedBlock> TRACKED_BLOCKS = ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<Integer> RENDER_COLOR = new ThreadLocal<>();

    private MoreFireRuntime() {
    }

    public static void addDamageListener(FireDamageListener listener) { DAMAGE_LISTENERS.add(listener); }
    public static void addReplaceListener(FireReplaceListener listener) { REPLACE_LISTENERS.add(listener); }
    public static void setRenderColor(int color) { RENDER_COLOR.set(color & 0xFFFFFF); }
    public static void clearRenderColor() { RENDER_COLOR.remove(); }
    public static int renderColor() { return RENDER_COLOR.get() == null ? 0xFFFFFF : RENDER_COLOR.get(); }

    public static boolean handleFireContact(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(state.getBlock() instanceof BaseFireBlock)) return true;
        ResourceLocation attemptedId = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        FireDefinition definition = MoreFireRegistry.get(attemptedId);
        if (definition == null || entity.level().isClientSide) return true;
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        ResourceLocation currentId = access.morefire$fireState().currentFireId();
        boolean sourceChanged = currentId == null || !currentId.equals(attemptedId);
        if (currentId != null && !currentId.equals(attemptedId)) {
            FireReplaceContext context = new FireReplaceContext(entity, currentId, attemptedId,
                    access.morefire$fireState().remainingTicks(), definition.defaultFireTicks());
            for (FireReplaceListener listener : REPLACE_LISTENERS) listener.onReplace(context);
            if (context.cancelled()) return false;
            attemptedId = context.attemptedFireId();
            definition = MoreFireRegistry.get(attemptedId);
            if (definition == null) return false;
            sourceChanged = true;
        }
        boolean inWater = entity.isInWaterOrBubble();
        boolean inRain = isRainingOnEntity(entity);
        if ((inWater && definition.entityWaterExtinguish()) || (inRain && definition.entityRainExtinguish())) {
            extinguish(entity);
            return false;
        }
        int ticks = Math.max(1, contextTicks(definition, entity, attemptedId));
        if (entity.getRemainingFireTicks() <= 0 || sourceChanged) {
            entity.setSecondsOnFire(Math.max(1, (int) Math.ceil(ticks / 20.0D)));
        }
        if (sourceChanged) {
            if (currentId != null) removeAttributes(entity, currentId);
            access.morefire$fireState().ignite(attemptedId, Math.max(ticks, entity.getRemainingFireTicks()));
            access.morefire$setSyncedFireId(attemptedId);
        } else {
            access.morefire$fireState().syncRemaining(entity.getRemainingFireTicks());
        }
        applyAttributes(entity, definition, access.morefire$fireState());
        return true;
    }

    public static boolean ignite(Entity entity, ResourceLocation fireId, int ticks) {
        FireDefinition definition = MoreFireRegistry.get(fireId);
        if (definition == null || entity.level().isClientSide) return false;
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        ResourceLocation currentId = access.morefire$fireState().currentFireId();
        if (currentId != null && !currentId.equals(fireId)) {
            FireReplaceContext context = new FireReplaceContext(entity, currentId, fireId,
                    access.morefire$fireState().remainingTicks(), ticks);
            for (FireReplaceListener listener : REPLACE_LISTENERS) listener.onReplace(context);
            if (context.cancelled()) return false;
            fireId = context.attemptedFireId();
            ticks = context.fireTicks();
            definition = MoreFireRegistry.get(fireId);
            if (definition == null) return false;
        }
        if (ticks <= 0) {
            extinguish(entity);
            return true;
        }
        if (currentId != null && !currentId.equals(fireId)) removeAttributes(entity, currentId);
        entity.setSecondsOnFire(Math.max(1, (int) Math.ceil(Math.max(0, ticks) / 20.0D)));
        access.morefire$fireState().ignite(fireId, Math.max(0, ticks));
        access.morefire$setSyncedFireId(fireId);
        applyAttributes(entity, definition, access.morefire$fireState());
        return true;
    }

    public static ResourceLocation currentFire(Entity entity) {
        return ((MoreFireEntityAccess) entity).morefire$fireState().currentFireId();
    }

    public static int fireTime(Entity entity) {
        return ((MoreFireEntityAccess) entity).morefire$fireState().remainingTicks();
    }

    public static int fireTime(Entity entity, ResourceLocation fireId) {
        return fireId.equals(currentFire(entity)) ? fireTime(entity) : 0;
    }

    public static boolean addFireTime(Entity entity, ResourceLocation fireId, int ticks) {
        int current = fireTime(entity, fireId);
        return ignite(entity, fireId, Math.max(0, current + ticks));
    }

    private static int contextTicks(FireDefinition definition, Entity entity, ResourceLocation id) {
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        ResourceLocation current = access.morefire$fireState().currentFireId();
        return current != null && current.equals(id) ? Math.max(definition.defaultFireTicks(), access.morefire$fireState().remainingTicks()) : definition.defaultFireTicks();
    }

    public static void handleFireDamage(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(state.getBlock() instanceof BaseFireBlock)) return;
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        FireDefinition definition = MoreFireRegistry.get(id);
        if (definition == null || level.isClientSide) return;
        FireDamageContext context = new FireDamageContext(entity, level, pos, id, definition.fireDamage());
        for (FireDamageListener listener : DAMAGE_LISTENERS) listener.onDamage(context);
        if (context.cancelled()) return;
        entity.hurt(level.damageSources().inFire(), Math.max(0.0F, context.amount()));
    }

    public static boolean damage(Entity entity, ResourceLocation fireId, float amount) {
        FireDefinition definition = MoreFireRegistry.get(fireId);
        if (definition == null || entity.level().isClientSide) return false;
        FireDamageContext context = new FireDamageContext(entity, entity.level(), entity.blockPosition(), fireId, amount);
        for (FireDamageListener listener : DAMAGE_LISTENERS) listener.onDamage(context);
        if (context.cancelled()) return false;
        return entity.hurt(entity.level().damageSources().inFire(), Math.max(0.0F, context.amount()));
    }

    public static void tickEntity(Entity entity) {
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        EntityFireState state = access.morefire$fireState();
        if (state.currentFireId() == null) return;
        if (entity.getRemainingFireTicks() <= 0 || (!entity.isAlive() && !entity.level().isClientSide)) {
            removeAttributes(entity, state.currentFireId());
            state.clear();
            access.morefire$setSyncedFireId(null);
            return;
        }
        state.syncRemaining(entity.getRemainingFireTicks());
        FireDefinition definition = MoreFireRegistry.get(state.currentFireId());
        if (definition != null) applyAttributes(entity, definition, state);
    }

    public static void extinguish(Entity entity) {
        entity.clearFire();
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        ResourceLocation id = access.morefire$fireState().currentFireId();
        if (id != null) removeAttributes(entity, id);
        access.morefire$fireState().clear();
        access.morefire$setSyncedFireId(null);
    }

    public static boolean isRainingOnEntity(Entity entity) {
        BlockPos pos = entity.blockPosition();
        return entity.level().isRainingAt(pos) || entity.level().isRainingAt(BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ()));
    }

    public static void trackBlock(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof BaseFireBlock) TRACKED_BLOCKS.add(new TrackedBlock(level, pos.immutable()));
    }

    public static void untrackBlock(Level level, BlockPos pos) { TRACKED_BLOCKS.remove(new TrackedBlock(level, pos.immutable())); }

    public static void tickBlocks(Level level) {
        if (!level.isRaining()) return;
        List<TrackedBlock> stale = new ArrayList<>();
        for (TrackedBlock tracked : TRACKED_BLOCKS) {
            if (tracked.level() != level) continue;
            BlockState state = level.getBlockState(tracked.pos());
            FireDefinition definition = state.getBlock() instanceof BaseFireBlock ? MoreFireRegistry.get(ForgeRegistries.BLOCKS.getKey(state.getBlock())) : null;
            if (definition == null) {
                stale.add(tracked);
            } else if (definition.blockRainExtinguish() && isNearRain(level, tracked.pos())) {
                level.removeBlock(tracked.pos(), false);
                stale.add(tracked);
            }
        }
        TRACKED_BLOCKS.removeAll(stale);
    }

    private static boolean isNearRain(Level level, BlockPos pos) {
        return level.isRainingAt(pos) || level.isRainingAt(pos.above()) || level.isRainingAt(pos.east())
                || level.isRainingAt(pos.west()) || level.isRainingAt(pos.north()) || level.isRainingAt(pos.south());
    }

    private static void applyAttributes(Entity entity, FireDefinition definition, EntityFireState state) {
        if (!(entity instanceof LivingEntity living)) return;
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        for (AttributeModifierDefinition modifier : definition.attributeModifiers()) {
            AttributeInstance instance = living.getAttribute(ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(modifier.attributeId())));
            if (instance != null && instance.getModifier(modifier.uuid()) == null) {
                instance.addTransientModifier(new AttributeModifier(modifier.uuid(), "MoreFire " + definition.id(), modifier.amount(), modifier.operation()));
                access.morefire$activeModifierIds().add(modifier.uuid());
            }
        }
        for (FireDefinition.DynamicAttributeModifier modifier : definition.dynamicAttributeModifiers()) {
            AttributeModifierDefinition data = modifier.definition();
            AttributeInstance instance = living.getAttribute(ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(data.attributeId())));
            if (instance != null) {
                double amount;
                try {
                    amount = modifier.amount().applyAsDouble(new FireDefinition.DynamicContext(entity, definition.id(), state.remainingTicks(), state.totalTicks(), state.age()));
                } catch (RuntimeException exception) {
                    MoreFireMod.LOGGER.warn("Dynamic MoreFire attribute failed for {}", definition.id(), exception);
                    amount = 0.0D;
                }
                instance.removeModifier(data.uuid());
                instance.addTransientModifier(new AttributeModifier(data.uuid(), "MoreFire dynamic " + definition.id(), amount, data.operation()));
                access.morefire$activeModifierIds().add(data.uuid());
            }
        }
    }

    private static void removeAttributes(Entity entity, ResourceLocation fireId) {
        if (!(entity instanceof LivingEntity living)) return;
        MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
        for (UUID uuid : Set.copyOf(access.morefire$activeModifierIds())) {
            for (var attribute : ForgeRegistries.ATTRIBUTES.getValues()) {
                AttributeInstance instance = living.getAttribute(attribute);
                if (instance != null && instance.getModifier(uuid) != null) instance.removeModifier(uuid);
            }
            access.morefire$activeModifierIds().remove(uuid);
        }
    }

    public record TrackedBlock(Level level, BlockPos pos) { }

    @FunctionalInterface public interface FireDamageListener { void onDamage(FireDamageContext context); }
    @FunctionalInterface public interface FireReplaceListener { void onReplace(FireReplaceContext context); }

    public static final class FireDamageContext {
        private final Entity entity; private final Level level; private final BlockPos pos; private final ResourceLocation fireId; private float amount; private boolean cancelled;
        public FireDamageContext(Entity entity, Level level, BlockPos pos, ResourceLocation fireId, float amount) { this.entity = entity; this.level = level; this.pos = pos; this.fireId = fireId; this.amount = amount; }
        public Entity entity() { return entity; } public Level level() { return level; } public BlockPos pos() { return pos; } public ResourceLocation fireId() { return fireId; } public float amount() { return amount; } public void setAmount(float amount) { this.amount = amount; } public boolean cancelled() { return cancelled; } public void cancel() { cancelled = true; }
    }

    public static final class FireReplaceContext {
        private final Entity entity; private final ResourceLocation currentFireId; private ResourceLocation attemptedFireId; private final int remainingFireTicks; private int fireTicks; private boolean cancelled;
        public FireReplaceContext(Entity entity, ResourceLocation currentFireId, ResourceLocation attemptedFireId, int remainingFireTicks, int fireTicks) { this.entity = entity; this.currentFireId = currentFireId; this.attemptedFireId = attemptedFireId; this.remainingFireTicks = remainingFireTicks; this.fireTicks = fireTicks; }
        public Entity entity() { return entity; } public ResourceLocation currentFireId() { return currentFireId; } public ResourceLocation attemptedFireId() { return attemptedFireId; } public void setAttemptedFireId(ResourceLocation id) { attemptedFireId = id; } public int remainingFireTicks() { return remainingFireTicks; } public int fireTicks() { return fireTicks; } public void setFireTicks(int ticks) { fireTicks = Math.max(0, ticks); } public boolean cancelled() { return cancelled; } public void cancel() { cancelled = true; }
    }
}
