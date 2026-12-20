package com.enderium.smoothmount.mixin.client;

import com.enderium.smoothmount.client.render.EntityRenderExtra;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else
//import net.minecraft.client.renderer.MultiBufferSource;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    //? if >=1.21.11 {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    public void extractExtra(Entity entity, EntityRenderState entityRenderState, float f, CallbackInfo ci) {
        EntityRenderExtra state = (EntityRenderExtra) entityRenderState;
        state.setTick(entity.tickCount);
        state.setDelta(f);
    }
    //?} else {

    /*@Inject(method = "render", at = @At("HEAD"))
    public void renderExtra(Entity entity, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci) {
/^        EntityRenderExtra state = (EntityRenderExtra) entity;
        state.setTick(entity.tickCount);
        state.setDelta(f);^/
    }
    *///?}
}
