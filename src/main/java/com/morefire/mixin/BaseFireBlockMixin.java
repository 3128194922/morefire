package com.morefire.mixin;

import com.morefire.MoreFireRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BaseFireBlock.class)
public abstract class BaseFireBlockMixin implements LiquidBlockContainer {
    @Override
    public boolean canPlaceLiquid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        var definition = com.morefire.MoreFireRegistry.get(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        return fluid == Fluids.WATER && state.hasProperty(com.morefire.MoreFireWater.WATERLOGGED)
                && !state.getValue(com.morefire.MoreFireWater.WATERLOGGED)
                && definition != null && !definition.blockWaterExtinguish();
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        if (fluidState.getType() != Fluids.WATER || state.getValue(com.morefire.MoreFireWater.WATERLOGGED)) return false;
        level.setBlock(pos, state.setValue(com.morefire.MoreFireWater.WATERLOGGED, true), 3);
        level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
        return true;
    }

}
