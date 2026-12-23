package com.enderium.smoothmount.mixin.client.layer;

import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import com.enderium.smoothmount.client.util.ModelUtils;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <=1.21.1 {
/*import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public CapeLayerMixin(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderLayerParent) {
        super(renderLayerParent);
    }


    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    public void offsetToBody(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, AbstractClientPlayer livingEntity, float f, float g, float h, float j, float k, float l, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy) {
        if (!(livingEntity instanceof PlayerAnimationState state)) return;
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        if (state.smoothMount$IsStopped())return;
        poseStack.pushPose();
        offsetToBdy.set(true);
        ModelPart body = model.body;
        ModelUtils.offsetPart(poseStack,body);


    }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    public void offsetToBodyClose(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, AbstractClientPlayer abstractClientPlayer, float f, float g, float h, float j, float k, float l, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy) {
        if (offsetToBdy.get())poseStack.popPose();
    }


}
*///?} else {

import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.resources.model.EquipmentAssetManager;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin extends RenderLayer<AvatarRenderState, PlayerModel> {


    @Shadow
    @Final
    private HumanoidModel<AvatarRenderState> model;

    @Unique
    private boolean isFresh;

    public CapeLayerMixin(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    public void afterInit(RenderLayerParent renderer, EntityModelSet modelSet, EquipmentAssetManager equipmentAssets, CallbackInfo ci){

        isFresh=ModelUtils.getPart(model.root(),"body.cape.EMF_cape.EMF_cloak.EMF_Created_by_FreshLX_for_Fresh_Animations").isPresent();

    }


    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    public void fix(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState renderState, float yRot, float xRot, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy){
        if (!(renderState instanceof PlayerAnimationState state)) return;
        PlayerModel model = getParentModel();
        if (state.smoothMount$IsStopped())return;
        if (!isFresh)return;
        poseStack.pushPose();
        offsetToBdy.set(true);

        ModelPart root = model.root();

        Vector3f capeOffset = new Vector3f(0, 0, 0.175f).rotate(new Quaternionf().rotationZYX(root.zRot, root.yRot, root.xRot));
        poseStack.translate(capeOffset.x,capeOffset.y,capeOffset.z);

//        ModelUtils.offsetPart(poseStack,body);

    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    public void fixAfter(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci, @Share("offsetTobdy") LocalBooleanRef offsetToBdy){
        if (offsetToBdy.get())poseStack.popPose();

    }

}
//?}
