package com.enderium.smoothmount.mixin.client;

import com.enderium.smoothmount.client.animation.AnimationPack;
import com.enderium.smoothmount.client.model.animation.entity.AnimationContext;
import com.enderium.smoothmount.client.model.animation.entity.AnimationType;
import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
//? if >=1.21.11 {
import net.minecraft.world.entity.Avatar;
//?} else {
/*import net.minecraft.world.entity.player.Player;
*///?}
import com.enderium.smoothmount.client.util.PredictRidingManager;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;


//? if >=1.21.11 {
@Mixin(Avatar.class)
//?} else
//@Mixin(Player.class)
public class AvatarMixin implements PlayerAnimationState {

    @Unique
    private AnimationPack animationPack = AnimationPack.of(AnimationType.ANIMATIONS);

    @Unique
    private AnimationType animationType = AnimationType.DefaultAnimation;

    @Unique
    private AnimationState animationState;

    @Unique
    private int animationIndex = -1;
    @Unique
    private AnimationContext context = AnimationContext.DEFAULT;


    @Override
    public boolean smoothMount$isInit() {
        return true;
    }

    @Override
    public AnimationType animationType() {
        return animationType;
    }

    @Override
    public void animationType(AnimationType type) {
        animationType = type;
    }

    @Override
    public void setIndex(int state) {
        animationIndex = state;
    }

    @Override
    public int getIndex() {
        return animationIndex;
    }

    @Override
    public AnimationState state() {
        return animationState;
    }

    @Override
    public void state(AnimationState state) {
        animationState = state;
    }

    @Override
    public AnimationContext getContext() {
        return context;
    }

    @Override
    public void setContext(AnimationContext context) {
        this.context = context;
    }

    @Override
    public AnimationPack animationPack() {
        return animationPack;
    }

    @Override
    public void animationPack(AnimationPack pack) {

    }


    //? if <=1.21.1 {
    /*@ModifyExpressionValue(method = "interactOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    public InteractionResult predictionRidingOnMob(InteractionResult original, @Local(argsOnly = true) Entity entity){
        if (original.consumesAction() && entity.level().isClientSide && ((Object) this) == Minecraft.getInstance().player){
            PredictRidingManager.interactPredict(entity);
        }
        return original;
    }
    *///?}


}
