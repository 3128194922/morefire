package com.morefire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public record AttributeModifierDefinition(String attributeId, UUID uuid,
                                          AttributeModifier.Operation operation, double amount) {
    public static UUID stableUuid(ResourceLocation fireId, String key) {
        return UUID.nameUUIDFromBytes((fireId + "|" + key).getBytes(StandardCharsets.UTF_8));
    }
}
