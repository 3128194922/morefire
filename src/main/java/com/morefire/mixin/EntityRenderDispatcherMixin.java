package com.morefire.mixin;

import com.morefire.MoreFireEntityAccess;
import com.morefire.MoreFireRenderMaterials;
import com.morefire.MoreFireRuntime;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = EntityRenderDispatcher.class, priority = 900)
public abstract class EntityRenderDispatcherMixin {
    private static final Material MOREFIRE_WHITE_FIRE_MATERIAL_0 =
            new Material(TextureAtlas.LOCATION_BLOCKS, MoreFireRenderMaterials.ENTITY_FIRE_MASK_0);
    private static final Material MOREFIRE_WHITE_FIRE_MATERIAL_1 =
            new Material(TextureAtlas.LOCATION_BLOCKS, MoreFireRenderMaterials.ENTITY_FIRE_MASK_1);

    @Redirect(
            method = "renderFlame",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/model/ModelBakery;FIRE_0:Lnet/minecraft/client/resources/model/Material;"))
    private Material morefire$replaceFire0() {
        return MoreFireRuntime.useCustomRenderMaterial() ? MOREFIRE_WHITE_FIRE_MATERIAL_0 : ModelBakery.FIRE_0;
    }

    @Redirect(
            method = "renderFlame",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/model/ModelBakery;FIRE_1:Lnet/minecraft/client/resources/model/Material;"))
    private Material morefire$replaceFire1() {
        return MoreFireRuntime.useCustomRenderMaterial() ? MOREFIRE_WHITE_FIRE_MATERIAL_1 : ModelBakery.FIRE_1;
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(
            method = "renderFlame",
            at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/client/resources/model/Material;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;", ordinal = 0),
            ordinal = 0)
    private net.minecraft.client.renderer.texture.TextureAtlasSprite morefire$forceGrayscaleFire0(
            net.minecraft.client.renderer.texture.TextureAtlasSprite sprite,
            PoseStack pose, MultiBufferSource buffers, Entity entity) {
        if (MoreFireRuntime.useVanillaEntityFireAnimation()) return ModelBakery.FIRE_0.sprite();
        return MoreFireRuntime.shouldForceGrayscaleEntityFireSprite()
                ? MOREFIRE_WHITE_FIRE_MATERIAL_0.sprite() : sprite;
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(
            method = "renderFlame",
            at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/client/resources/model/Material;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;", ordinal = 1),
            ordinal = 1)
    private net.minecraft.client.renderer.texture.TextureAtlasSprite morefire$forceGrayscaleFire1(
            net.minecraft.client.renderer.texture.TextureAtlasSprite sprite,
            PoseStack pose, MultiBufferSource buffers, Entity entity) {
        if (MoreFireRuntime.useVanillaEntityFireAnimation()) return ModelBakery.FIRE_1.sprite();
        return MoreFireRuntime.shouldForceGrayscaleEntityFireSprite()
                ? MOREFIRE_WHITE_FIRE_MATERIAL_1.sprite() : sprite;
    }

    @Inject(method = "renderFlame", at = @At("HEAD"))
    private void morefire$beginFlame(PoseStack pose, MultiBufferSource buffers, Entity entity, CallbackInfo callback) {
        boolean vanilla = entity instanceof MoreFireEntityAccess access
                && access.morefire$syncedFireId() != null
                && access.morefire$useVanillaEntityFireAnimation();
        boolean custom = entity instanceof MoreFireEntityAccess access && access.morefire$syncedFireId() != null
                && !vanilla && access.morefire$syncedFireColor() >= 0;
        MoreFireRuntime.setVanillaEntityFireAnimation(vanilla);
        MoreFireRuntime.setCustomRenderMaterial(custom);
        if (custom) {
            MoreFireEntityAccess access = (MoreFireEntityAccess) entity;
            MoreFireRuntime.setRenderColor(access.morefire$syncedFireColor());
        }
    }

    @Inject(method = "renderFlame", at = @At("RETURN"))
    private void morefire$endFlame(PoseStack pose, MultiBufferSource buffers, Entity entity, CallbackInfo callback) {
        MoreFireRuntime.clearRenderColor();
    }

    @ModifyArg(method = "fireVertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), index = 0)
    private static int morefire$red(int original) {
        return MoreFireRuntime.useCustomRenderMaterial() ? MoreFireRuntime.renderColor() >> 16 & 255 : original;
    }

    @ModifyArg(method = "fireVertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), index = 1)
    private static int morefire$green(int original) {
        return MoreFireRuntime.useCustomRenderMaterial() ? MoreFireRuntime.renderColor() >> 8 & 255 : original;
    }

    @ModifyArg(method = "fireVertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;color(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), index = 2)
    private static int morefire$blue(int original) {
        return MoreFireRuntime.useCustomRenderMaterial() ? MoreFireRuntime.renderColor() & 255 : original;
    }
}
