package com.morefire;

import net.minecraft.resources.ResourceLocation;

public final class EntityFireState {
    private ResourceLocation currentFireId;
    private int remainingTicks;
    private int totalTicks;
    private int age;

    public void ignite(ResourceLocation fireId, int ticks) {
        currentFireId = fireId;
        remainingTicks = Math.max(0, ticks);
        totalTicks = remainingTicks;
        age = 0;
    }

    public void tick() {
        if (remainingTicks > 0) {
            remainingTicks--;
            age++;
        }
        if (remainingTicks <= 0) {
            clear();
        }
    }

    public void syncRemaining(int ticks) {
        if (currentFireId == null) return;
        remainingTicks = Math.max(0, ticks);
        age = Math.max(0, totalTicks - remainingTicks);
        if (remainingTicks == 0) clear();
    }

    public void clear() {
        currentFireId = null;
        remainingTicks = 0;
        totalTicks = 0;
        age = 0;
    }

    public ResourceLocation currentFireId() {
        return currentFireId;
    }

    public int remainingTicks() {
        return remainingTicks;
    }

    public int totalTicks() {
        return totalTicks;
    }

    public int age() {
        return age;
    }
}
