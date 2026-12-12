package com.morefire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.UUID;

/** 无外部测试框架的纯模型测试；由 Gradle pureTest 任务执行。 */
public final class MoreFireModelTest {
    public static void main(String[] args) {
        check("morefire:block/entity_fire_0".equals(MoreFireRenderMaterials.ENTITY_FIRE_MASK_0.toString()), "entity fire mask 0");
        check("morefire:block/entity_fire_1".equals(MoreFireRenderMaterials.ENTITY_FIRE_MASK_1.toString()), "entity fire mask 1");
        testColorParsing();
        testDefinitionDefaultsAndMutation();
        testVanillaEntityFireAnimationOption();
        testFirstPersonFireOverlayPolicy();
        testWaterBehavior();
        testEnvironmentExtinguishPolicy();
        testEnvironmentFireTickGuard();
        testDeathFireVisualPolicy();
        testCustomEntityFlameSpritePolicy();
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
        check(!definition.useVanillaEntityFireAnimation(), "native entity flame animation disabled by default");
        definition.setUseVanillaEntityFireAnimation(true);
        check(definition.useVanillaEntityFireAnimation(), "native entity flame animation mutation");
        check(definition.damageTypeId() == null, "damage type keeps vanilla by default");
        definition.setDamageType(new ResourceLocation("morefire", "test_damage"));
        check(definition.damageTypeId().equals(new ResourceLocation("morefire", "test_damage")), "damage type mutation");

        FireDefinition soulDefinition = new FireDefinition(new ResourceLocation("minecraft", "soul_fire"), 2.0F);
        check(soulDefinition.definitionColor() == FireColor.DEFAULT,
                "Java does not hardcode compatibility colors");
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

    private static void testWaterBehavior() {
        check(MoreFireRuntime.shouldPreserveFireInWater(true, false),
                "custom fire remains lit in water when configured not to extinguish");
        check(!MoreFireRuntime.shouldPreserveFireInWater(true, true),
                "custom fire extinguishes in water when configured to extinguish");
        check(!MoreFireRuntime.shouldPreserveFireInWater(false, false),
                "custom fire policy only preserves fire in water");
        check(MoreFireRuntime.shouldWaterReplaceFire(true), "water replaces fire when block extinguishing is enabled");
        check(!MoreFireRuntime.shouldWaterReplaceFire(false), "water does not replace protected fire");
    }

    private static void testEnvironmentExtinguishPolicy() {
        check(MoreFireRuntime.shouldPreserveFireFromEnvironment(true, false, false, false),
                "water-protected entity fire remains lit in water");
        check(!MoreFireRuntime.shouldPreserveFireFromEnvironment(true, false, true, false),
                "water-enabled entity fire is extinguished in water");
        check(MoreFireRuntime.shouldPreserveFireFromEnvironment(false, true, false, false),
                "rain-protected entity fire remains lit in rain");
        check(!MoreFireRuntime.shouldPreserveFireFromEnvironment(false, true, false, true),
                "rain-enabled entity fire is extinguished in rain");
        check(!MoreFireRuntime.shouldPreserveFireFromEnvironment(false, false, false, false),
                "environment policy does not preserve fire without water or rain");
    }

    private static void testEnvironmentFireTickGuard() {
        check(MoreFireRuntime.shouldBlockEnvironmentFireClear(-20, true, true),
                "negative environmental fire tick writes are blocked for protected fire");
        check(MoreFireRuntime.shouldBlockEnvironmentFireClear(-1, true, true),
                "vanilla water fire tick writes are blocked for protected fire");
        check(!MoreFireRuntime.shouldBlockEnvironmentFireClear(-20, true, false),
                "negative environmental fire tick writes are allowed for extinguishable fire");
        check(!MoreFireRuntime.shouldBlockEnvironmentFireClear(-20, false, true),
                "negative non-environmental fire tick writes are not blocked");
        check(!MoreFireRuntime.shouldBlockEnvironmentFireClear(0, true, true),
                "natural fire expiry is not blocked");
    }

    private static void testDeathFireVisualPolicy() {
        check(MoreFireRuntime.shouldKeepDeathFireVisual(false, 20),
                "dead entity keeps custom fire visual while fire ticks remain");
        check(!MoreFireRuntime.shouldKeepDeathFireVisual(true, 20),
                "living entity does not use the death visual branch");
        check(!MoreFireRuntime.shouldKeepDeathFireVisual(false, 0),
                "dead entity does not keep visual after fire expiry");
    }

    private static void testVanillaEntityFireAnimationOption() {
        MoreFireRuntime.setVanillaEntityFireAnimation(false);
        check(!MoreFireRuntime.useVanillaEntityFireAnimation(), "custom grayscale animation is default");
        MoreFireRuntime.setVanillaEntityFireAnimation(true);
        check(MoreFireRuntime.useVanillaEntityFireAnimation(), "native entity flame animation can be selected");
        MoreFireRuntime.clearRenderColor();
    }

    private static void testFirstPersonFireOverlayPolicy() {
        check(MoreFireRuntime.shouldUseFirstPersonCustomFire(true, true, false, 0x4ED7CE),
                "custom fire uses the colored first-person overlay");
        check(!MoreFireRuntime.shouldUseFirstPersonCustomFire(true, true, true, 0x4ED7CE),
                "vanilla-animation fire keeps the vanilla first-person overlay");
        check(!MoreFireRuntime.shouldUseFirstPersonCustomFire(false, true, false, 0x4ED7CE),
                "unlit entity does not use the first-person overlay");
        check(!MoreFireRuntime.shouldUseFirstPersonCustomFire(true, false, false, 0x4ED7CE),
                "untracked fire does not use the first-person overlay");
    }

    private static void testCustomEntityFlameSpritePolicy() {
        MoreFireRuntime.setCustomRenderMaterial(false);
        check(!MoreFireRuntime.shouldForceGrayscaleEntityFireSprite(),
                "vanilla entity fire keeps its original sprite");
        MoreFireRuntime.setCustomRenderMaterial(true);
        check(MoreFireRuntime.shouldForceGrayscaleEntityFireSprite(),
                "custom entity fire overrides competing colored sprites");
        MoreFireRuntime.clearRenderColor();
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
