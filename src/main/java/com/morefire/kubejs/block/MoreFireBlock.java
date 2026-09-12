package com.morefire.kubejs.block;

import com.morefire.MoreFireWater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class MoreFireBlock extends BaseFireBlock {
    private final boolean canBurn;

    public MoreFireBlock(BlockBehaviour.Properties properties, float fireDamage, boolean canBurn) {
        super(properties, fireDamage);
        this.canBurn = canBurn;
        registerDefaultState(stateDefinition.any().setValue(MoreFireWater.WATERLOGGED, false));
    }

    @Override
    protected boolean canBurn(BlockState state) {
        return canBurn;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
