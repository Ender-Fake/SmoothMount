package com.enderium.smoothmount.mixin.client;


import com.enderium.smoothmount.client.animation.AnimationPack;
import com.enderium.smoothmount.client.animation.definition.ModelAnimation;
import com.enderium.smoothmount.client.data.ModelData;
import com.enderium.smoothmount.client.model.ModelFix;
import com.enderium.smoothmount.client.model.ModelPartChildren;
import com.enderium.smoothmount.client.model.ModelPivot;
import com.enderium.smoothmount.client.model.animation.entity.AnimationContext;
import com.enderium.smoothmount.client.model.animation.entity.AnimationType;
import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import com.enderium.smoothmount.client.model.compat.EMFModelCompat;
import com.enderium.smoothmount.compat.ModelCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
//? if >=1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import net.minecraft.client.model.PlayerModel;
*///?}


import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;

@Mixin(value = PlayerModel.class, priority = 5000)
//? if >=1.21.11 {
public class PlayerModelMixin extends HumanoidModel<AvatarRenderState> {
//?} else
//public class PlayerModelMixin<T extends LivingEntity> extends HumanoidModel<T> implements ModelData {

    //? if <1.21.11 {
    /*@Shadow
    @Final
    private List<ModelPart> parts;

    @Shadow
    @Final
    public ModelPart leftPants;
    @Shadow
    @Final
    public ModelPart rightPants;
    @Shadow
    @Final
    public ModelPart leftSleeve;
    @Shadow
    @Final
    public ModelPart rightSleeve;
    @Shadow
    @Final
    public ModelPart jacket;
    @Shadow
    @Final
    private ModelPart cloak;
    @Shadow
    @Final
    private ModelPart ear;

    @Unique
    private ModelPart rootPart;

    *///?}
    @Unique
    private Entry[] animations;

/*    @Unique
    private final List<ModelPivot> smPivotParts = new ArrayList<>();*/

    @Unique
    private ModelPivot rootPivot;

    /* @Unique
    private final List<ModelPart> smBodyPartsResetMount = List.of(leftLeg, rightLeg, leftArm, rightArm);
    @Unique
    private final List<ModelPart> smBodyPartsResetDismount = List.of(leftLeg, rightLeg);
    */

    @Mutable
    @Final
    @Unique
    private Runnable emfCompat;

    private boolean isPlayerModel;

    public PlayerModelMixin(ModelPart modelPart) {
        super(modelPart);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    public void init(ModelPart modelPart, boolean bl, CallbackInfo ci) {
        //? if >=1.21.11 {
        isPlayerModel=true;
        //?} else {
        /*isPlayerModel=getClass().equals(PlayerModel.class);
        rootPart=modelPart;
        *///?}
        if (!isPlayerModel)return;
        animations = Arrays.stream(AnimationType.ANIMATIONS_M).map(e -> new Entry(e.bake(modelPart), AnimationType.INDEX_ANIMATION.getInt(e))).toArray(Entry[]::new);

        //? if <=1.21.1 {

/*//        ModelPivot.of(body, ModelPivot.from(leftLeg, rightLeg, leftArm, rightArm, head, jacket, cloak));
        ModelPivot bodyPivot = ModelPivot.of(body,
                ModelPivot.of(leftLeg, leftPants),
                ModelPivot.of(rightLeg, rightPants),
                ModelPivot.of(leftArm, leftSleeve),
                ModelPivot.of(rightArm, rightSleeve),
                ModelPivot.of(head, ear, hat)
        );
        bodyPivot.children().addAll(ModelPivot.from(jacket/^, cloak^/));
        bodyPivot.offsetPivot().sub(0,12,0);

        rootPivot=ModelPivot.of(modelPart,bodyPivot);

//        ModelPivot.addAllNoExists(rootPivot);



        *///?} else {
        rootPivot=ModelPivot.of(body, ModelPivot.from(leftLeg, rightLeg, leftArm, rightArm, head));
        rootPivot.offsetPivot().sub(0,12,0);
        //?}

        emfCompat = EMFModelCompat.getModelFunction(modelPart);

    }


    //? if >=1.21.11 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At(value = "HEAD"), cancellable = true
    )
    public void setAnim(AvatarRenderState avatarRenderState, CallbackInfo ci) {
        if (!isPlayerModel)return;
        PlayerAnimationState pState = (PlayerAnimationState) avatarRenderState;
        boolean b = pState.smoothMount$IsStopped();


//        if (root instanceof OtherRenderPart part) part.enableVanilla(!b);


        if (b) {
            ModelCompat.animationStop();
            return;
        }
        ModelCompat.animationStart();
        ci.cancel();
        resetPose();

        rotateHead(avatarRenderState);
        AnimationPack pack = pState.animationPack();
        AnimationContext context = pState.getContext();

        //if (pack.isStarted()) for (ModelPart part : smBodyPartsResetMount) ((ModelPartChildren) part).resetPoseAndChildren();

        float ageInTicks = avatarRenderState.ageInTicks;

        if (pack.isStarted() && pState.getIndex() != -1) {
            animations[pState.getIndex()].update(pack,ageInTicks, context.timeScale());
        }

        rootPivot.apply();

        emfCompat.run();


    }

    @Unique
    private void rotateHead(AvatarRenderState state) {
        float f = state.swimAmount;
        boolean bl = state.isFallFlying;
        this.head.xRot = state.xRot * ((float) Math.PI / 180);
        this.head.yRot = state.yRot * ((float) Math.PI / 180);
        if (bl) {
            this.head.xRot = -0.7853982f;
        } else if (f > 0.0f) {
            this.head.xRot = Mth.rotLerpRad(f, this.head.xRot, -0.7853982f);
        }
    }

    //?} else {

    /*@Unique
    private boolean lastStarted;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At(value = "HEAD"), cancellable = true
    )
    public void setAnim(T livingEntity, float f, float g, float ageInTicksP, float i, float j, CallbackInfo ci) {
        if (!isPlayerModel)return;
        if (!ModelFix.startedPlayerRender)return;
        PlayerAnimationState pState = (PlayerAnimationState) livingEntity;
        boolean b = pState.smoothMount$IsStopped();

        if (b) {
            ModelCompat.animationStop();
            if (lastStarted){
                lastStarted=false;
                resetModelPose();
            }
            return;
        }
        ModelCompat.animationStart();
        ci.cancel();
        resetModelPose();

//        rotateHead(avatarRenderState);
        AnimationPack pack = pState.animationPack();
        AnimationContext context = pState.getContext();

        //if (pack.isStarted()) for (ModelPart part : smBodyPartsResetMount) ((ModelPartChildren) part).resetPoseAndChildren();

        float ageInTicks = ageInTicksP;
        if (pack.isStarted() && pState.getIndex() != -1) {
            lastStarted=true;
            animations[pState.getIndex()].update(pack,ageInTicks, context.timeScale());
        }



        rootPivot.apply();


        emfCompat.run();

    }


    *///?}


    @Unique
    public void resetModelPose() {

        //? if <=1.21.1 {
        /*((ModelPartChildren)(Object) rootPart).resetPoseAndChildren();
        *///?} else
        resetPose();

    }

    @Unique
    public ModelPart smoothmount$root() {
        //? if <=1.21.1 {
        /*return rootPart;
        *///?} else
        return root;
    }



    public record Entry(ModelAnimation animation, int index) {

        public void update(AnimationPack pack, float time, float scale){
            pack.update(index,animation,time,scale);
        }

    }


}
