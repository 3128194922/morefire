package com.morefire.mixin;

import com.morefire.MoreFireRegistry;
import com.morefire.MoreFireEntityAccess;
import com.morefire.MoreFireRuntime;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.ModifyArgs;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void morefire$beginRender(Entity entity, double x, double y, double z, float yaw, float partialTick,
                                      com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers,
                                      int light, CallbackInfo callback) {
        if (entity instanceof MoreFireEntityAccess access && access.morefire$syncedFireId() != null) {
            var definition = MoreFireRegistry.get(access.morefire$syncedFireId());
            if (definition != null) MoreFireRuntime.setRenderColor(definition.entityFireColor());
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void morefire$endRender(Entity entity, double x, double y, double z, float yaw, float partialTick,
                                    com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers,
                                    int light, CallbackInfo callback) {
        MoreFireRuntime.clearRenderColor();
    }

    @ModifyArgs(method = "fireVertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static void morefire$colorFlame(Args args) {
        int color = MoreFireRuntime.renderColor();
        args.set(0, color >> 16 & 255);
        args.set(1, color >> 8 & 255);
        args.set(2, color & 255);
    }
}
