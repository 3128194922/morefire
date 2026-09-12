package com.morefire.kubejs;

import com.morefire.kubejs.block.MoreFireBlockBuilder;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import dev.latvian.mods.kubejs.script.BindingsEvent;

public final class MoreFireKubeJSPlugin extends KubeJSPlugin {
    public static final EventGroup GROUP = EventGroup.of("MoreFireEvents");
    public static dev.latvian.mods.kubejs.event.EventHandler DAMAGE;
    public static dev.latvian.mods.kubejs.event.EventHandler FIRE_REPLACE;

    @Override
    public void init() {
        RegistryInfo.BLOCK.addType("morefire", MoreFireBlockBuilder.class, MoreFireBlockBuilder::new);
        MoreFireKubeJSBridge.install();
    }

    @Override
    public void registerEvents() {
        DAMAGE = GROUP.server("damage", () -> MoreFireDamageEventJS.class).hasResult();
        FIRE_REPLACE = GROUP.server("fireReplace", () -> MoreFireReplaceEventJS.class).hasResult();
        GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("MoreFire", new MoreFireBinding());
    }
}
