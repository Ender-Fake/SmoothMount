package com.enderium.smoothmount.mixin.client;

import com.enderium.smoothmount.client.animation.TransformChannel;
import com.enderium.smoothmount.client.animation.definition.EntityAnimation;
import com.enderium.smoothmount.client.entity.EntityContext;
import com.enderium.smoothmount.client.model.ModelFix;
import com.enderium.smoothmount.client.model.animation.entity.AnimationContext;
import com.enderium.smoothmount.client.model.animation.entity.AnimationType;
import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import com.enderium.smoothmount.state.MountState;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
//?} else {
/*import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.MultiBufferSource;

*///?}
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

//? if >=1.21.11 {
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin<AvatarlikeEntity extends Avatar> {
//?} else {
/*@Mixin(PlayerRenderer.class)
public class AvatarRendererMixin {
*///?}
    @Unique
    private Entry[] animations;


    @Inject(method = "<init>", at = @At("TAIL"))
    public void init(EntityRendererProvider.Context context, boolean bl, CallbackInfo ci) {

        animations = Arrays.stream(AnimationType.ANIMATIONS_E).map(e -> new Entry(e.bake(), AnimationType.INDEX_ANIMATION.getInt(e))).toArray(Entry[]::new);
    }



    //? if >=1.21.11 {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    public void setRidingTime(AvatarlikeEntity avatar, AvatarRenderState avatarRenderState, float f, CallbackInfo ci) {
        MountState state = (MountState) avatarRenderState;
        PlayerAnimationState pState = (PlayerAnimationState) avatarRenderState;
        MountState mountState = (MountState) avatar;
        PlayerAnimationState playerState = (PlayerAnimationState) avatar;
        state.setPlayerPos(mountState.getPlayerPos(f));
        state.setLastPosition(new Vec3(avatarRenderState.x, avatarRenderState.y, avatarRenderState.z));
        state.setLastVehicle(mountState.getLastVehicle().orElse(null));
        if (avatar.getVehicle() != null) {
            float rotation = avatar.getVehicle().getPreciseBodyRotation(f);
            state.setMountYaw(rotation);
        }

        float ageInTicks = avatarRenderState.ageInTicks;
        playerState.smoothMount$checkAndStop();
        pState.smoothMount$copyFrom(playerState);

        AnimationContext context = pState.getContext();

        Vector3f rotateOffset = new Vector3f();

        if (playerState.animationPack().isStarted() && playerState.getIndex() != -1) {
            Entry entry = animations[playerState.getIndex()];
            EntityAnimation animation = entry.animation();
            pState.animationPack().update(entry.index(), animation, ageInTicks, context.timeScale());
            if (pState.state() == PlayerAnimationState.AnimationState.MOUNT) {
                TransformChannel channel = animation.offsetTransform();
                channel.position().currentValue.div(16, rotateOffset).rotateY(org.joml.Math.toRadians(state.getMountYaw()));
            } else {
                Optional<Entity> vehicle = mountState.getLastVehicle();
                if (vehicle.isPresent()) {
                    Entity entity = vehicle.get();


                    MountState eState = (MountState) entity;
                    Vec3 vec = entity.getPosition(f);
                    Vec3 pVec = eState.smoothMount$getPassengerAttachmentPoint(avatar, f);
                    Vec3 vVec = mountState.smoothMount$getVehicleAttachmentPoint(avatar);
                    double pX = avatarRenderState.x;
                    double pY = avatarRenderState.y;
                    double pZ = avatarRenderState.z;
                    TransformChannel channel = animation.offsetTransform();
                    channel.getPosition().div(16, rotateOffset);
                    avatarRenderState.x = vec.x + pVec.x - vVec.x;
                    avatarRenderState.y = vec.y + pVec.y - vVec.y;
                    avatarRenderState.z = vec.z + pVec.z - vVec.z;


                    state.setMountYaw((float) Math.toDegrees(Math.atan2(pZ - vec.z, pX - vec.x)) + 90f);


                    state.setMountYaw(state.getMountYaw() + channel.getRotation().y);


                    float x = (float) (pX - avatarRenderState.x);
                    float z = (float) (pZ - avatarRenderState.z);

                    float off = org.joml.Math.sqrt(x * x + z * z);
                    rotateOffset.z *= off;


                    TransformChannel motion = animation.get("mount_motion");
                    if (motion != null) {
                        float y = motion.getPosition().y;
                        avatarRenderState.y += (avatarRenderState.y - pY) * y + 0.01; // > 1?
                        rotateOffset.rotateY(org.joml.Math.toRadians(state.getMountYaw()));

                        float rOffset = Mth.wrapDegrees(avatarRenderState.bodyRot - state.getMountYaw());
                        state.setMountYaw(state.getMountYaw() + rOffset * -y);
                    }
                }

            }

        }

        avatarRenderState.x += rotateOffset.x;
        avatarRenderState.y += rotateOffset.y;
        avatarRenderState.z -= rotateOffset.z;

    }
    //?} else {

    /*@Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    public void setRidingTime(AbstractClientPlayer abstractClientPlayer, float yaw, float dF, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci) {
        MountState state = (MountState) abstractClientPlayer;
        PlayerAnimationState pState = (PlayerAnimationState) abstractClientPlayer;

        MountState mountState = state;
        PlayerAnimationState playerState = pState;

/^        MountState mountState = (MountState) abstractClientPlayer;
        PlayerAnimationState playerState = (PlayerAnimationState) abstractClientPlayer;^/
/^        state.setPlayerPos(mountState.getPlayerPos(f));
        state.setLastPosition(new Vec3(avatarRenderState.x, avatarRenderState.y, avatarRenderState.z));
        state.setLastVehicle(mountState.getLastVehicle().orElse(null));^/
        if (abstractClientPlayer.getVehicle() != null) {
            float rotation = ((EntityContext)abstractClientPlayer.getVehicle()).smoothmount$getPreciseBodyRotation(dF);
            state.setMountYaw(rotation);
        }

        float ageInTicks = abstractClientPlayer.tickCount+dF;
        playerState.smoothMount$checkAndStop();
//        pState.smoothMount$copyFrom(playerState);

        AnimationContext context = pState.getContext();

        Vector3f rotateOffset = new Vector3f();
        Vec3 pos = abstractClientPlayer.getPosition(dF);
        double sX = pos.x;
        double sY = pos.y;
        double sZ = pos.z;

        if (playerState.animationPack().isStarted() && playerState.getIndex() != -1) {
            Entry entry = animations[playerState.getIndex()];
            EntityAnimation animation = entry.animation();

            pState.animationPack().update(entry.index(), animation, ageInTicks, context.timeScale());

            if (pState.state() == PlayerAnimationState.AnimationState.MOUNT) {
                if (abstractClientPlayer.getVehicle()==null)return;
                TransformChannel channel = animation.offsetTransform();
                channel.position().currentValue.div(16, rotateOffset).rotateY(org.joml.Math.toRadians(state.getMountYaw()));
            } else {
                Optional<Entity> vehicle = mountState.getLastVehicle();
                if (vehicle.isPresent()) {
                    Entity entity = vehicle.get();


                    MountState eState = (MountState) entity;
                    Vec3 vec = entity.getPosition(dF);
                    Vec3 pVec = eState.smoothMount$getPassengerAttachmentPoint(abstractClientPlayer, dF);
                    Vec3 vVec = mountState.smoothMount$getVehicleAttachmentPoint(abstractClientPlayer);
                    double pX = sX;
                    double pY = sY;
                    double pZ = sZ;
                    TransformChannel channel = animation.offsetTransform();
                    channel.getPosition().div(16, rotateOffset);
                    sX = vec.x + pVec.x - vVec.x;
                    sY = vec.y + pVec.y - vVec.y;
                    sZ = vec.z + pVec.z - vVec.z;


                    state.setMountYaw((float) Math.toDegrees(Math.atan2(pZ - vec.z, pX - vec.x)) + 90f);
                    state.setMountYaw(state.getMountYaw() + channel.getRotation().y);


                    float x = (float) (pX - sX);
                    float z = (float) (pZ - sZ);

                    float off = org.joml.Math.sqrt(x * x + z * z);
                    rotateOffset.z *= off;


                    TransformChannel motion = animation.get("mount_motion");
                    if (motion != null) {
                        float y = motion.getPosition().y;
                        sY += (sY - pY) * y + 0.01; // > 1?

                        rotateOffset.rotateY(org.joml.Math.toRadians(state.getMountYaw()));

                        float rOffset = Mth.wrapDegrees(abstractClientPlayer.yBodyRot - state.getMountYaw());

                        state.setMountYaw(state.getMountYaw() + rOffset * -y);
//                        poseStack.mulPose(new Quaternionf().rotateY(rOffset * (1+y) * Mth.DEG_TO_RAD));
                    }
                }

            }

            sX -= pos.x;
            sY -= pos.y;
            sZ -= pos.z;

            sX += rotateOffset.x;
            sY += rotateOffset.y;
            sZ -= rotateOffset.z;

            poseStack.translate(sX,sY,sZ);


        }


    }

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", shift = At.Shift.BEFORE, target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    public void setStart(AbstractClientPlayer abstractClientPlayer, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci){
        ModelFix.startedPlayerRender=true;
    }


    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    public void setStop(AbstractClientPlayer abstractClientPlayer, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci){
        ModelFix.startedPlayerRender=false;
    }


    //? if >=1.21.1 {
    @ModifyVariable(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", index = 4, at = @At(value = "HEAD"), argsOnly = true)
    //?} else
    //@ModifyVariable(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V", index = 4, at = @At(value = "HEAD"), argsOnly = true)

    public float addRot(float value, @Local(argsOnly = true) AbstractClientPlayer abstractClientPlayer) {
        PlayerAnimationState pState = (PlayerAnimationState) abstractClientPlayer;
        if (pState.smoothMount$isInit()) {
            MountState mState = (MountState) abstractClientPlayer;
            if (!pState.smoothMount$IsStopped()){
                return mState.getMountYaw();
            }
        }
        return value;
    }

/^    @ModifyVariable(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", index = 4, at = @At(value = "HEAD"), argsOnly = true)
    public float addRot(float value, @Local(argsOnly = true) AbstractClientPlayer abstractClientPlayer) {
        PlayerAnimationState pState = (PlayerAnimationState) abstractClientPlayer;
        if (pState.smoothMount$isInit()) {
            MountState mState = (MountState) abstractClientPlayer;
            if (!pState.smoothMount$IsStopped()){
                return mState.getMountYaw();
            }
        }
        return value;
    }^/

    *///?}


    //? if >=1.21.11 {
    @ModifyVariable(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", index = 3, at = @At(value = "HEAD"), argsOnly = true)
    public float addRot(float value, @Local(argsOnly = true) AvatarRenderState state) {
        PlayerAnimationState pState = (PlayerAnimationState) state;
        if (pState.smoothMount$isInit()) {
            MountState mState = (MountState) state;
            if (!pState.smoothMount$IsStopped()) return mState.getMountYaw();
        }
        return value;
    }
    //?}

    public record Entry(EntityAnimation animation, int index) {
    }

}
