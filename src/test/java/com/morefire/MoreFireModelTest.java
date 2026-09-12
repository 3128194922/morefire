package com.morefire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.UUID;

/** 无外部测试框架的纯模型测试；由 Gradle pureTest 任务执行。 */
public final class MoreFireModelTest {
    public static void main(String[] args) {
        testColorParsing();
        testDefinitionDefaultsAndMutation();
        testEntityFireStateTransitions();
        testAttributeModifierIdentity();
    }

    private static void testColorParsing() {
        check(FireColor.parse("#12AbEf") == 0x12ABEF, "hex color parsing");
        check(FireColor.parse("0x001122") == 0x001122, "0x color parsing");
        check(FireColor.parse("ffffff") == 0xFFFFFF, "plain color parsing");
        expectFailure(() -> FireColor.parse("#1234"), "short color rejected");
    }

    private static void testDefinitionDefaultsAndMutation() {
        FireDefinition definition = new FireDefinition(new ResourceLocation("morefire", "test_fire"), 1.5F);
        check(definition.fireDamage() == 1.5F, "default damage is read from block");
        check(definition.entityFireColor() == FireColor.DEFAULT, "default entity color");
        check(definition.autoEntityFireColor(), "automatic color enabled by default");
        definition.setEntityFireColor(0x204060)
                .setAutoEntityFireColor(false)
                .setBlockWaterExtinguish(false)
                .setEntityWaterExtinguish(false)
                .setFireDamage(3.0F);
        check(definition.entityFireColor() == 0x204060, "color mutation");
        check(!definition.autoEntityFireColor(), "automatic color mutation");
        check(!definition.blockWaterExtinguish(), "block water mutation");
        check(!definition.entityWaterExtinguish(), "entity water mutation");
        check(definition.fireDamage() == 3.0F, "damage mutation");
    }

    private static void testEntityFireStateTransitions() {
        EntityFireState state = new EntityFireState();
        ResourceLocation fire = new ResourceLocation("minecraft", "fire");
        ResourceLocation soul = new ResourceLocation("minecraft", "soul_fire");
        check(state.currentFireId() == null, "empty fire state");
        state.ignite(fire, 100);
        check(state.currentFireId().equals(fire), "fire source recorded");
        check(state.remainingTicks() == 100, "fire time recorded");
        state.tick();
        check(state.remainingTicks() == 99, "fire time ticks down");
        state.ignite(soul, 200);
        check(state.currentFireId().equals(soul), "fire source replaced");
        check(state.remainingTicks() == 200, "replacement fire time recorded");
        state.clear();
        check(state.currentFireId() == null && state.remainingTicks() == 0, "fire state clears");
    }

    private static void testAttributeModifierIdentity() {
        UUID uuid = AttributeModifierDefinition.stableUuid(new ResourceLocation("minecraft", "soul_fire"), "speed");
        UUID same = AttributeModifierDefinition.stableUuid(new ResourceLocation("minecraft", "soul_fire"), "speed");
        UUID other = AttributeModifierDefinition.stableUuid(new ResourceLocation("minecraft", "fire"), "speed");
        check(uuid.equals(same), "attribute UUID is stable");
        check(!uuid.equals(other), "different fires do not share UUID");
        AttributeModifierDefinition modifier = new AttributeModifierDefinition(
                "minecraft:generic.movement_speed", uuid,
                AttributeModifier.Operation.MULTIPLY_TOTAL, -0.2D);
        check(modifier.operation() == AttributeModifier.Operation.MULTIPLY_TOTAL, "attribute operation retained");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectFailure(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }
}
