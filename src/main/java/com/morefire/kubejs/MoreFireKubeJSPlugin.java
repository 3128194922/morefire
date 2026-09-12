package com.morefire.kubejs;

import com.morefire.kubejs.block.MoreFireBlockBuilder;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import com.morefire.MoreFireMod;

public final class MoreFireKubeJSPlugin extends KubeJSPlugin {
    public static final EventGroup GROUP = EventGroup.of("MoreFireEvents");
    public static dev.latvian.mods.kubejs.event.EventHandler DAMAGE;
    public static dev.latvian.mods.kubejs.event.EventHandler FIRE_REPLACE;
    public static dev.latvian.mods.kubejs.event.EventHandler FIRE_EXTINGUISH;

    @Override
    public void init() {
        MoreFireMod.LOGGER.info("MoreFire KubeJS plugin initialized");
        RegistryInfo.BLOCK.addType("morefire", MoreFireBlockBuilder.class, MoreFireBlockBuilder::new);
        MoreFireKubeJSBridge.install();
    }

    @Override
    public void registerEvents() {
        MoreFireMod.LOGGER.info("MoreFire KubeJS events registered");
        DAMAGE = GROUP.server("damage", () -> MoreFireDamageEventJS.class).hasResult();
        FIRE_REPLACE = GROUP.server("fireReplace", () -> MoreFireReplaceEventJS.class).hasResult();
        FIRE_EXTINGUISH = GROUP.server("fireExtinguish", () -> MoreFireExtinguishEventJS.class);
        GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        MoreFireMod.LOGGER.info("MoreFire KubeJS bindings registered");
        event.add("MoreFire", new MoreFireBinding());
    }
}
