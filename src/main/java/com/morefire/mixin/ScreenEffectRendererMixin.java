package com.morefire.mixin;

import com.morefire.MoreFireEntityAccess;
import com.morefire.MoreFireRenderMaterials;
import com.morefire.MoreFireRuntime;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    private static final Material MOREFIRE_FIRST_PERSON_FIRE_MATERIAL =
            new Material(TextureAtlas.LOCATION_BLOCKS, MoreFireRenderMaterials.ENTITY_FIRE_MASK_1);

    @Inject(method = "renderScreenEffect", at = @At("HEAD"))
    private static void morefire$beginFireOverlay(Minecraft minecraft, PoseStack pose, CallbackInfo callback) {
        Player player = minecraft.player;
        if (!(player instanceof MoreFireEntityAccess access)) return;

        boolean trackedFire = access.morefire$syncedFireId() != null;
        if (MoreFireRuntime.shouldUseFirstPersonCustomFire(
                player.isOnFire(), trackedFire, access.morefire$useVanillaEntityFireAnimation(),
                access.morefire$syncedFireColor())) {
            MoreFireRuntime.setCustomRenderMaterial(true);
            MoreFireRuntime.setRenderColor(access.morefire$syncedFireColor());
        }
    }

    @Inject(method = "renderScreenEffect", at = @At("RETURN"))
    private static void morefire$endFireOverlay(Minecraft minecraft, PoseStack pose, CallbackInfo callback) {
        MoreFireRuntime.clearRenderColor();
    }

    // 1.20.1 的 renderFire 只用 ModelBakery.FIRE_1 取一次 sprite()，Material 本身不再被使用。
    // 改为替换 sprite() 的返回值，避开与 irons_lib 对 FIRE_1 字段 @Redirect 的冲突。
    @ModifyVariable(
            method = "renderFire",
            at = @At(value = "INVOKE_ASSIGN",
                    target = "Lnet/minecraft/client/resources/model/Material;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;",
                    ordinal = 0),
            ordinal = 0)
    private static TextureAtlasSprite morefire$replaceFirstPersonFireMaterial(
            TextureAtlasSprite original, Minecraft minecraft, PoseStack pose) {
        return MoreFireRuntime.useCustomRenderMaterial()
                ? MOREFIRE_FIRST_PERSON_FIRE_MATERIAL.sprite() : original;
    }

    @ModifyArg(
            method = "renderFire",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 0)
    private static float morefire$overlayRed(float original) {
        return MoreFireRuntime.useCustomRenderMaterial()
                ? (MoreFireRuntime.renderColor() >> 16 & 255) / 255.0F : original;
    }

    @ModifyArg(
            method = "renderFire",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 1)
    private static float morefire$overlayGreen(float original) {
        return MoreFireRuntime.useCustomRenderMaterial()
                ? (MoreFireRuntime.renderColor() >> 8 & 255) / 255.0F : original;
    }

    @ModifyArg(
            method = "renderFire",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 2)
    private static float morefire$overlayBlue(float original) {
        return MoreFireRuntime.useCustomRenderMaterial()
                ? (MoreFireRuntime.renderColor() & 255) / 255.0F : original;
    }
}
