package com.enderium.smoothmount.mixin.client.layer;

import com.enderium.smoothmount.client.model.ModelPartChildren;
import com.enderium.smoothmount.client.model.compat.ModelCompat;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import com.enderium.smoothmount.client.util.ModelUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.geom.ModelPart;


//? if <=1.21.1 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.model.ElytraModel;



@Mixin(ElytraLayer.class)
public abstract class ElytraLayerMixin<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {


    @Shadow
    @Final
    private ElytraModel<T> elytraModel;

    public ElytraLayerMixin(RenderLayerParent<T, M> renderLayerParent) {
        super(renderLayerParent);
    }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    public void offsetToBody(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, T livingEntity, float f, float g, float h, float j, float k, float l, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy) {
        if (!(getParentModel() instanceof HumanoidModel<?> model)) return;
        if (!(livingEntity instanceof PlayerAnimationState state)) return;
        if (state.smoothMount$IsStopped())return;
        poseStack.pushPose();
        offsetToBdy.set(true);
        ModelPart body = model.body;
        ModelUtils.offsetPart(poseStack,body);

        ModelCompat.offset(elytraModel,poseStack);

    }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    public void offsetToBodyPop(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, T livingEntity, float f, float g, float h, float j, float k, float l, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy) {
        if (offsetToBdy.get())poseStack.popPose();

    }


}
*///?} else {

import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.object.equipment.ElytraModel;


@Mixin(WingsLayer.class)
public abstract class ElytraLayerMixin<S extends HumanoidRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {


    @Shadow
    @Final
    private ElytraModel elytraModel;

    @Shadow
    @Final
    private ElytraModel elytraBabyModel;

    public ElytraLayerMixin(RenderLayerParent<S, M> renderLayerParent) {
        super(renderLayerParent);
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    public void offsetToBody(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, HumanoidRenderState humanoidRenderState, float f, float g, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy) {
        if (!(getParentModel() instanceof HumanoidModel<?> model)) return;
        if (!(humanoidRenderState instanceof PlayerAnimationState state)) return;
        if (state.smoothMount$IsStopped())return;
/*        elytraModel.resetPose();
        elytraBabyModel.resetPose();*/
        poseStack.pushPose();
        offsetToBdy.set(true);
        ElytraModel currentModel = humanoidRenderState.isBaby ? this.elytraBabyModel : this.elytraModel;

        ModelUtils.offsetPart(poseStack,model.root());
        ModelUtils.offsetPart(poseStack,model.body);
        ModelCompat.offset(currentModel,poseStack);

    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    public void offsetToBodyClose(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, HumanoidRenderState humanoidRenderState, float f, float g, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy) {
        if (offsetToBdy.get())poseStack.popPose();
    }

}
//?}
