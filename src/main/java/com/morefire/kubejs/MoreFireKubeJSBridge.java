package com.morefire.kubejs;

import com.morefire.MoreFireRuntime;
import dev.latvian.mods.kubejs.script.ScriptType;

import java.util.concurrent.atomic.AtomicBoolean;

final class MoreFireKubeJSBridge {
    private static final AtomicBoolean INSTALLED = new AtomicBoolean();

    private MoreFireKubeJSBridge() {
    }

    static void install() {
        if (!INSTALLED.compareAndSet(false, true)) return;
        MoreFireRuntime.addDamageListener(context -> {
            if (MoreFireKubeJSPlugin.DAMAGE == null) return;
            MoreFireDamageEventJS event = new MoreFireDamageEventJS(context);
            var result = MoreFireKubeJSPlugin.DAMAGE.post(ScriptType.SERVER, event);
            if (result.interruptFalse()) context.cancel();
        });
        MoreFireRuntime.addReplaceListener(context -> {
            if (MoreFireKubeJSPlugin.FIRE_REPLACE == null) return;
            MoreFireReplaceEventJS event = new MoreFireReplaceEventJS(context);
            var result = MoreFireKubeJSPlugin.FIRE_REPLACE.post(ScriptType.SERVER, event);
            context.setAttemptedFireId(MoreFireBinding.id(event.getAttemptedFireId()));
            context.setFireTicks(event.getFireTicks());
            if (result.interruptFalse()) context.cancel();
        });
        MoreFireRuntime.addExtinguishListener(context -> {
            if (MoreFireKubeJSPlugin.FIRE_EXTINGUISH == null) return;
            MoreFireKubeJSPlugin.FIRE_EXTINGUISH.post(ScriptType.SERVER, new MoreFireExtinguishEventJS(context));
        });
    }
}
