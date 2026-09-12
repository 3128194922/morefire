package com.morefire.mixin;

import com.morefire.BaseFireBlockAccess;
import net.minecraft.world.level.block.BaseFireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BaseFireBlock.class)
public interface BaseFireBlockAccessMixin extends BaseFireBlockAccess {
    @Override
    @Accessor("fireDamage")
    float morefire$fireDamage();
}
