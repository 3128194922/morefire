package com.morefire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MoreFireRegistry {
    private static final Map<ResourceLocation, FireDefinition> DEFINITIONS = new ConcurrentHashMap<>();
    private static volatile boolean scanned;

    private MoreFireRegistry() {
    }

    public static void scan() {
        if (scanned) return;
        synchronized (DEFINITIONS) {
            if (scanned) return;
            int discovered = 0;
            ForgeRegistries.BLOCKS.getEntries().forEach(entry -> {
                if (entry.getValue() instanceof BaseFireBlock fire) {
                    float damage = fire instanceof BaseFireBlockAccess access ? access.morefire$fireDamage() : 1.0F;
                    DEFINITIONS.putIfAbsent(entry.getKey().location(), new FireDefinition(entry.getKey().location(), fire, damage));
                }
            });
            discovered = DEFINITIONS.size();
            MoreFireMod.LOGGER.info("MoreFire discovered {} BaseFireBlock definitions", discovered);
            scanned = true;
        }
    }

    public static FireDefinition get(ResourceLocation id) {
        scan();
        FireDefinition definition = DEFINITIONS.get(id);
        if (definition != null) return definition;
        var block = ForgeRegistries.BLOCKS.getValue(id);
        if (block instanceof BaseFireBlock fire) {
            float damage = fire instanceof BaseFireBlockAccess access ? access.morefire$fireDamage() : 1.0F;
            definition = new FireDefinition(id, fire, damage);
            FireDefinition previous = DEFINITIONS.putIfAbsent(id, definition);
            return previous == null ? definition : previous;
        }
        return null;
    }

    public static boolean contains(ResourceLocation id) {
        return get(id) != null;
    }

    public static Map<ResourceLocation, FireDefinition> definitions() {
        scan();
        return Map.copyOf(DEFINITIONS);
    }

    public static void registerDefinition(FireDefinition definition) {
        DEFINITIONS.put(definition.id(), definition);
    }
}
