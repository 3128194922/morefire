package com.morefire.mixin;

import com.morefire.MoreFireRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @Inject(method = "canBeReplaced(Lnet/minecraft/world/level/material/Fluid;)Z", at = @At("HEAD"), cancellable = true)
    private void morefire$waterCanReplace(Fluid fluid, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> callback) {
        BlockState state = (BlockState) (Object) this;
        if (state.getBlock() instanceof BaseFireBlock && (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER)) {
            var id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
            var definition = com.morefire.MoreFireRegistry.get(id);
            callback.setReturnValue(definition != null
                    && MoreFireRuntime.shouldWaterReplaceFire(definition.blockWaterExtinguish()));
        }
    }

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void morefire$entityInside(Level level, BlockPos pos, Entity entity, CallbackInfo callback) {
        BlockState state = (BlockState) (Object) this;
        if (!(state.getBlock() instanceof BaseFireBlock) || level.isClientSide) return;
        if (!MoreFireRuntime.handleFireContact(state, level, pos, entity)) {
            callback.cancel();
            return;
        }
        MoreFireRuntime.handleFireDamage(state, level, pos, entity);
        callback.cancel();
    }
}
