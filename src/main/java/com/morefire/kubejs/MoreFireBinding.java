package com.morefire.kubejs;

import com.morefire.AttributeModifierDefinition;
import com.morefire.FireColor;
import com.morefire.FireDefinition;
import com.morefire.MoreFireRegistry;
import com.morefire.MoreFireRuntime;
import com.morefire.MoreFireMod;
import dev.latvian.mods.rhino.BaseFunction;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.Scriptable;
import dev.latvian.mods.rhino.ScriptableObject;
import dev.latvian.mods.kubejs.script.ScriptManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class MoreFireBinding {
    private static final Set<ResourceLocation> LOGGED_LOOKUPS = ConcurrentHashMap.newKeySet();
    private static final Set<ResourceLocation> LOGGED_MISSES = ConcurrentHashMap.newKeySet();

    public FireDefinitionJS get(Object value) {
        ResourceLocation id = id(value);
        if (id == null) return null;
        FireDefinition definition = MoreFireRegistry.get(id);
        if (definition == null) {
            if (LOGGED_MISSES.add(id)) MoreFireMod.LOGGER.warn("MoreFire KubeJS definition not found: {}", id);
            return null;
        }
        if (LOGGED_LOOKUPS.add(id)) {
            MoreFireMod.LOGGER.info("MoreFire KubeJS definition lookup succeeded: {}", id);
        }
        return new FireDefinitionJS(definition);
    }

    public boolean exists(Object value) {
        ResourceLocation id = id(value);
        boolean exists = id != null && MoreFireRegistry.contains(id);
        if (id != null && !exists && LOGGED_MISSES.add(id)) {
            MoreFireMod.LOGGER.warn("MoreFire KubeJS definition not found: {}", id);
        }
        return exists;
    }
    public List<String> list() { return MoreFireRegistry.definitions().keySet().stream().map(ResourceLocation::toString).sorted().toList(); }
    public String getBurningFire(Entity entity) { ResourceLocation id = MoreFireRuntime.currentFire(entity); return id == null ? null : id.toString(); }
    public int getFireTime(Entity entity) { return MoreFireRuntime.fireTime(entity); }
    public int getFireTime(Entity entity, Object value) { ResourceLocation id = id(value); return id == null ? 0 : MoreFireRuntime.fireTime(entity, id); }
    public boolean setFireTime(Entity entity, Object value, int ticks) { ResourceLocation id = id(value); return id != null && MoreFireRuntime.ignite(entity, id, ticks); }
    public boolean addFireTime(Entity entity, Object value, int ticks) { ResourceLocation id = id(value); return id != null && MoreFireRuntime.addFireTime(entity, id, ticks); }
    public void clearFire(Entity entity) { MoreFireRuntime.extinguish(entity); }
    public boolean ignite(Entity entity, Object value, int ticks) { return setFireTime(entity, value, ticks); }
    public boolean damage(Entity entity, Object value, double amount) {
        ResourceLocation id = id(value);
        return id != null && MoreFireRuntime.damage(entity, id, (float) amount);
    }

    static ResourceLocation id(Object value) {
        if (value instanceof ResourceLocation resourceLocation) return resourceLocation;
        if (value == null) return null;
        return ResourceLocation.tryParse(String.valueOf(value));
    }

    public static final class FireDefinitionJS {
        private final FireDefinition definition;
        public FireDefinitionJS(FireDefinition definition) { this.definition = definition; }
        public String getId() { return definition.id().toString(); }
        public float getDamage() { return definition.fireDamage(); }
        public String getDamageType() { return definition.damageTypeId() == null ? null : definition.damageTypeId().toString(); }
        public String getEffectiveDamageType() { return definition.damageTypeId() == null ? "minecraft:in_fire" : definition.damageTypeId().toString(); }
        public int getDefinitionColor() { return definition.definitionColor(); }
        public int getEntityFireColor() { return definition.entityFireColor(); }
        public boolean getAutoEntityFireColor() { return definition.autoEntityFireColor(); }
        public boolean getUseVanillaEntityFireAnimation() { return definition.useVanillaEntityFireAnimation(); }
        public boolean getBlockRainExtinguish() { return definition.blockRainExtinguish(); }
        public boolean getBlockWaterExtinguish() { return definition.blockWaterExtinguish(); }
        public boolean getEntityRainExtinguish() { return definition.entityRainExtinguish(); }
        public boolean getEntityWaterExtinguish() { return definition.entityWaterExtinguish(); }
        public FireDefinitionJS setDefinitionColor(Object value) { definition.setDefinitionColor(color(value)); return this; }
        public FireDefinitionJS setEntityFireColor(Object value) { definition.setEntityFireColor(color(value)); return this; }
        public FireDefinitionJS setAutoEntityFireColor(boolean value) { definition.setAutoEntityFireColor(value); return this; }
        public FireDefinitionJS setUseVanillaEntityFireAnimation(boolean value) { definition.setUseVanillaEntityFireAnimation(value); return this; }
        public FireDefinitionJS setBlockRainExtinguish(boolean value) { definition.setBlockRainExtinguish(value); return this; }
        public FireDefinitionJS setBlockWaterExtinguish(boolean value) { definition.setBlockWaterExtinguish(value); return this; }
        public FireDefinitionJS setEntityRainExtinguish(boolean value) { definition.setEntityRainExtinguish(value); return this; }
        public FireDefinitionJS setEntityWaterExtinguish(boolean value) { definition.setEntityWaterExtinguish(value); return this; }
        public FireDefinitionJS setDamage(double value) { definition.setFireDamage((float) value); return this; }
        public FireDefinitionJS setDamageType(Object value) { definition.setDamageType(value == null ? null : MoreFireBinding.id(value)); return this; }
        public FireDefinitionJS clearDamageType() { definition.setDamageType(null); return this; }
        public FireDefinitionJS setFireTicks(int ticks) { definition.setDefaultFireTicks(ticks); return this; }

        public FireDefinitionJS addAttributeModifier(Object options) {
            String attribute = String.valueOf(option(options, "attribute", ""));
            String key = String.valueOf(option(options, "uuid", attribute));
            UUID uuid = parseUuid(key, definition.id(), attribute);
            AttributeModifier.Operation operation = operation(String.valueOf(option(options, "operation", "addition")));
            double amount = number(option(options, "amount", 0.0D));
            definition.addAttributeModifier(new AttributeModifierDefinition(attribute, uuid, operation, amount));
            return this;
        }

        public FireDefinitionJS addDynamicAttributeModifier(Object options) {
            String attribute = String.valueOf(option(options, "attribute", ""));
            String key = String.valueOf(option(options, "uuid", attribute));
            UUID uuid = parseUuid(key, definition.id(), attribute);
            AttributeModifier.Operation operation = operation(String.valueOf(option(options, "operation", "addition")));
            Object callback = option(options, "amount", null);
            if (!(callback instanceof BaseFunction function)) throw new IllegalArgumentException("dynamic amount must be a function");
            definition.addDynamicAttributeModifier(new FireDefinition.DynamicAttributeModifier(
                    new AttributeModifierDefinition(attribute, uuid, operation, 0.0D), context -> {
                Context rhino = ScriptManager.getCurrentContext();
                Object result = function.call(rhino, function.getParentScope(), null,
                        new Object[]{new DynamicAttributeEventJS(context)});
                return result instanceof Number number ? number.doubleValue() : 0.0D;
            }));
            return this;
        }
    }

    private static int color(Object value) {
        if (value instanceof Number number) return number.intValue() & 0xFFFFFF;
        return FireColor.parse(String.valueOf(value));
    }

    private static Object option(Object options, String key, Object fallback) {
        if (options instanceof Map<?, ?> map) return map.containsKey(key) ? map.get(key) : fallback;
        if (options instanceof Scriptable scriptable) {
            Object value = ScriptableObject.getProperty(scriptable, key, ScriptManager.getCurrentContext());
            return value == Scriptable.NOT_FOUND ? fallback : value;
        }
        return fallback;
    }

    private static double number(Object value) {
        if (value instanceof Number number) return number.doubleValue();
        return Double.parseDouble(String.valueOf(value));
    }

    private static UUID parseUuid(String value, ResourceLocation fireId, String attribute) {
        try { return UUID.fromString(value); } catch (IllegalArgumentException ignored) {
            return AttributeModifierDefinition.stableUuid(fireId, attribute + ":" + value);
        }
    }

    private static AttributeModifier.Operation operation(String value) {
        return switch (value.toLowerCase().replace('-', '_')) {
            case "multiply_base", "multiplybase" -> AttributeModifier.Operation.MULTIPLY_BASE;
            case "multiply_total", "multiplytotal" -> AttributeModifier.Operation.MULTIPLY_TOTAL;
            default -> AttributeModifier.Operation.ADDITION;
        };
    }
}
