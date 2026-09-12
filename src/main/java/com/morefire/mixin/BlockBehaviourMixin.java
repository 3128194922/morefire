package com.morefire.mixin;

import com.morefire.MoreFireWater;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void morefire$getFluidState(BlockState state, CallbackInfoReturnable<FluidState> callback) {
        if ((Object) this instanceof BaseFireBlock && state.hasProperty(MoreFireWater.WATERLOGGED)
                && state.getValue(MoreFireWater.WATERLOGGED)) {
            callback.setReturnValue(Fluids.WATER.getSource(false));
        }
    }
}
