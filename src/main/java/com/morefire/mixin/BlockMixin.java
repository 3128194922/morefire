package com.morefire.mixin;

import com.morefire.MoreFireWater;
import com.morefire.MoreFireRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "createBlockStateDefinition", at = @At("HEAD"))
    private void morefire$addWaterlogged(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder, CallbackInfo callback) {
        if ((Object) this instanceof BaseFireBlock) builder.add(MoreFireWater.WATERLOGGED);
    }

    @Inject(method = "onPlace", at = @At("TAIL"))
    private void morefire$trackPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston, CallbackInfo callback) {
        MoreFireRuntime.trackBlock(level, pos, state);
    }

    @Inject(method = "onRemove", at = @At("HEAD"))
    private void morefire$trackRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston, CallbackInfo callback) {
        if (state.getBlock() instanceof BaseFireBlock && state.getBlock() != newState.getBlock()) MoreFireRuntime.untrackBlock(level, pos);
    }
}
