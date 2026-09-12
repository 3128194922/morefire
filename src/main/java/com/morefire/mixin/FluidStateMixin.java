package com.morefire.mixin;

import com.morefire.FireDefinition;
import com.morefire.MoreFireRegistry;
import com.morefire.MoreFireRuntime;
import com.morefire.kubejs.block.MoreFireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraftforge.registries.ForgeRegistries;

@Mixin(FluidState.class)
public abstract class FluidStateMixin {
    @Inject(method = "canBeReplacedWith", at = @At("HEAD"), cancellable = true)
    private void morefire$waterCanReplaceFire(BlockGetter level, BlockPos pos, Fluid incoming,
                                               Direction direction, CallbackInfoReturnable<Boolean> callback) {
        if (!MoreFireRuntime.isWaterFluid(incoming)) return;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BaseFireBlock)) return;
        if (state.getBlock() instanceof MoreFireBlock) {
            // MoreFireBlock handles either replacement or native waterlogging in placeLiquid.
            callback.setReturnValue(true);
            return;
        }
        FireDefinition definition = MoreFireRegistry.get(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        if (definition != null) callback.setReturnValue(definition.blockWaterExtinguish());
    }
}
