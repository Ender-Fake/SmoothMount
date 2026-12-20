package com.enderium.smoothmount.client.util;

import com.enderium.smoothmount.client.SmoothMountClient;
import com.enderium.smoothmount.client.entity.EntityContext;
import com.enderium.smoothmount.client.entity.VehicleTypes;
import com.enderium.smoothmount.client.model.animation.entity.AnimationType;
import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import com.enderium.smoothmount.state.MountState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;

public class PredictRidingManager {

    private static final Minecraft MC=Minecraft.getInstance();

    private static WeakReference<Entity> lastEntity;
    private static Vec3 calcRidingPos;
    private static int interactTick;

    public static void interactPredict(Entity entity) {
        LocalPlayer player = MC.player;
        if (player==null)return;
        lastEntity=new WeakReference<>(entity);
        MountState mountEntity = (MountState) entity;
        MountState mountPlayer = (MountState) player;
        calcRidingPos = mountEntity.smoothMount$getPassengerRidingPosition(player).subtract(mountPlayer.smoothMount$getVehicleAttachmentPoint(entity));
        interactTick = player.tickCount;
    }




    public static void onTeleported(Vec3 vec3) {
        if (MC.player==null)return;
        if (calcRidingPos==null)return;
        if (MC.player.tickCount - interactTick > 2)return;
        if (calcRidingPos.distanceToSqr(vec3)>0.1f)return;
        calcRidingPos=null;
        startRiding();
    }

    public static void startRiding() {
        assert MC.player != null;
        Entity entity = getLastEntity();
        if (entity==null)return;
        startRiding(MC.player,entity);
    }

    //? if <=1.21.1 {
    /*private static void startRiding(LocalPlayer player, Entity entity) {
        MountState selfMount = (MountState) player;
        PlayerAnimationState state = (PlayerAnimationState) player;
        if (player.tickCount-selfMount.smoothMount$lastMountTick()<2)return;
        selfMount.smoothMount$lastMountTick(player.tickCount);
        selfMount.setLastVehicle(entity);
        state.smoothMount$stopDismount();
        AnimationType type = VehicleTypes.getType(entity);
        state.animationType(type);
        if (type != null) {
            state.state(PlayerAnimationState.AnimationState.MOUNT);
            state.animationType().mount(state, (EntityContext) player, (EntityContext) entity);
        }
        selfMount.setLastPosition(SmoothMountClient.instance().lastPlayerPos());
        long time = MC.options.getCameraType().isFirstPerson() ? 300 : 450;
        CameraLerpUtils.startSmoothCamera(time);
    }
    *///?} else {
    private static void startRiding(LocalPlayer player, Entity entity) {}
    //?}

    public static Entity getLastEntity(){
        if (lastEntity==null)return null;
        return lastEntity.get();
    }

    public static Vec3 calculatedRidingPos() {
        return calcRidingPos;
    }

    public static int interactTime() {
        return interactTick;
    }

}
