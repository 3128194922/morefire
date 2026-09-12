package com.morefire.mixin;

import com.morefire.FireDefinition;
import com.morefire.MoreFireRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
    @Redirect(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z",
                    ordinal = 1))
    private boolean morefire$rainRemove(ServerLevel level, BlockPos pos, boolean moving) {
        BlockState state = level.getBlockState(pos);
        FireDefinition definition = MoreFireRegistry.get(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        if (definition != null && !definition.blockRainExtinguish()) return false;
        return level.removeBlock(pos, moving);
    }
}
