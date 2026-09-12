package com.morefire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.BaseFireBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

public final class FireDefinition {
    private final ResourceLocation id;
    private final BaseFireBlock block;
    private final float defaultFireDamage;
    private float fireDamage;
    /** null means keep vanilla's original minecraft:in_fire damage type. */
    private ResourceLocation damageTypeId;
    private int definitionColor;
    private int entityFireColor;
    private boolean autoEntityFireColor = true;
    private boolean useVanillaEntityFireAnimation;
    private boolean blockRainExtinguish = true;
    private boolean blockWaterExtinguish = true;
    private boolean entityRainExtinguish = true;
    private boolean entityWaterExtinguish = true;
    private int defaultFireTicks = 160;
    private final List<AttributeModifierDefinition> attributeModifiers = new ArrayList<>();
    private final List<DynamicAttributeModifier> dynamicAttributeModifiers = new ArrayList<>();

    public FireDefinition(ResourceLocation id, BaseFireBlock block, float defaultFireDamage) {
        this.id = id;
        this.block = block;
        this.defaultFireDamage = defaultFireDamage;
        this.fireDamage = defaultFireDamage;
        // 具体火焰颜色由 KubeJS 兼容脚本配置；Java 端只提供统一默认值。
        this.definitionColor = FireColor.DEFAULT;
        this.entityFireColor = definitionColor;
    }

    public FireDefinition(ResourceLocation id, float defaultFireDamage) {
        this(id, null, defaultFireDamage);
    }

    public ResourceLocation id() { return id; }
    public BaseFireBlock block() { return block; }
    public float defaultFireDamage() { return defaultFireDamage; }
    public float fireDamage() { return fireDamage; }
    public ResourceLocation damageTypeId() { return damageTypeId; }
    public int definitionColor() { return definitionColor; }
    public int entityFireColor() { return autoEntityFireColor ? definitionColor : entityFireColor; }
    public boolean autoEntityFireColor() { return autoEntityFireColor; }
    public boolean useVanillaEntityFireAnimation() { return useVanillaEntityFireAnimation; }
    public boolean blockRainExtinguish() { return blockRainExtinguish; }
    public boolean blockWaterExtinguish() { return blockWaterExtinguish; }
    public boolean entityRainExtinguish() { return entityRainExtinguish; }
    public boolean entityWaterExtinguish() { return entityWaterExtinguish; }
    public int defaultFireTicks() { return defaultFireTicks; }
    public List<AttributeModifierDefinition> attributeModifiers() { return List.copyOf(attributeModifiers); }
    public List<DynamicAttributeModifier> dynamicAttributeModifiers() { return List.copyOf(dynamicAttributeModifiers); }

    public FireDefinition setEntityFireColor(int color) { this.entityFireColor = color & 0xFFFFFF; return this; }
    public FireDefinition setDefinitionColor(int color) { this.definitionColor = color & 0xFFFFFF; return this; }
    public FireDefinition setAutoEntityFireColor(boolean value) { this.autoEntityFireColor = value; return this; }
    public FireDefinition setUseVanillaEntityFireAnimation(boolean value) { this.useVanillaEntityFireAnimation = value; return this; }
    public FireDefinition setBlockRainExtinguish(boolean value) { this.blockRainExtinguish = value; return this; }
    public FireDefinition setBlockWaterExtinguish(boolean value) { this.blockWaterExtinguish = value; return this; }
    public FireDefinition setEntityRainExtinguish(boolean value) { this.entityRainExtinguish = value; return this; }
    public FireDefinition setEntityWaterExtinguish(boolean value) { this.entityWaterExtinguish = value; return this; }
    public FireDefinition setFireDamage(float value) { this.fireDamage = Math.max(0.0F, value); return this; }
    public FireDefinition setDamageType(ResourceLocation value) { this.damageTypeId = value; return this; }
    public FireDefinition setDefaultFireTicks(int value) { this.defaultFireTicks = Math.max(0, value); return this; }

    public FireDefinition addAttributeModifier(AttributeModifierDefinition modifier) {
        attributeModifiers.removeIf(existing -> existing.uuid().equals(modifier.uuid()));
        attributeModifiers.add(modifier);
        return this;
    }

    public FireDefinition removeAttributeModifier(java.util.UUID uuid) {
        attributeModifiers.removeIf(existing -> existing.uuid().equals(uuid));
        return this;
    }

    public FireDefinition addDynamicAttributeModifier(DynamicAttributeModifier modifier) {
        dynamicAttributeModifiers.removeIf(existing -> existing.definition().uuid().equals(modifier.definition().uuid()));
        dynamicAttributeModifiers.add(modifier);
        return this;
    }

    public FireDefinition removeDynamicAttributeModifier(java.util.UUID uuid) {
        dynamicAttributeModifiers.removeIf(existing -> existing.definition().uuid().equals(uuid));
        return this;
    }

    @FunctionalInterface
    public interface DynamicAmount extends ToDoubleFunction<DynamicContext> {
        @Override
        double applyAsDouble(DynamicContext context);
    }

    public record DynamicContext(Entity entity, ResourceLocation fireId, int remainingFireTicks,
                                 int totalFireTicks, int age) {
    }

    public record DynamicAttributeModifier(AttributeModifierDefinition definition, DynamicAmount amount) {
    }
}
