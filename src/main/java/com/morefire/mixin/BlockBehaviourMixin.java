package com.morefire.mixin;

import com.morefire.MoreFireRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
    @Inject(method = "onPlace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V", at = @At("TAIL"))
    private void morefire$trackPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston, org.spongepowered.asm.mixin.injection.callback.CallbackInfo callback) {
        MoreFireRuntime.trackBlock(level, pos, state);
    }

    @Inject(method = "onRemove(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V", at = @At("HEAD"))
    private void morefire$trackRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston, org.spongepowered.asm.mixin.injection.callback.CallbackInfo callback) {
        if (state.getBlock() instanceof BaseFireBlock && state.getBlock() != newState.getBlock()) {
            MoreFireRuntime.onFireBlockRemoved(state, level, pos, newState);
            MoreFireRuntime.untrackBlock(level, pos);
        }
    }
}
