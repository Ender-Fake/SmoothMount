package com.enderium.smoothmount.mixin.client;

import com.enderium.smoothmount.client.SmoothMountClient;
import com.enderium.smoothmount.client.entity.EntityContext;
import com.enderium.smoothmount.client.entity.VehicleTypes;
import com.enderium.smoothmount.client.model.animation.entity.AnimationType;
import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import com.enderium.smoothmount.client.util.CameraLerpUtils;
import com.enderium.smoothmount.client.util.EntityUtils;
import com.enderium.smoothmount.client.util.PredictRidingManager;
import com.enderium.smoothmount.state.MountState;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.BlockTags;
//? if >=1.21.11 {
import net.minecraft.world.entity.Avatar;
//?} else
//import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.ref.WeakReference;
import java.util.Optional;

@Mixin(Entity.class)
public abstract class EntityMixin implements MountState, EntityContext {


    @Shadow
    private EntityDimensions dimensions;

    //? if >=1.21.1 {
    @Shadow
    protected abstract Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions entityDimensions, float f);

    @Shadow
    public abstract Vec3 getVehicleAttachmentPoint(Entity entity);

    @Shadow
    public abstract Vec3 getPassengerRidingPosition(Entity passenger);

    @Shadow
    public abstract float getPreciseBodyRotation(float f);
    //?} else {

    /*@Shadow
    public abstract double getPassengersRidingOffset();

    @Shadow
    public abstract double getMyRidingOffset();

    @Shadow
    public abstract float getViewYRot(float a);

    *///?}

    @Shadow
    private Entity vehicle;
    @Shadow
    private float yRot;

    @Shadow
    public abstract Vec3 position();

    @Shadow
    public abstract void setPos(Vec3 vec3);

    @Shadow
    public abstract Vec3 getPosition(float f);

    @Shadow
    private Vec3 position;
    @Shadow
    private float xRot;
    @Shadow
    public int tickCount;

    @Shadow
    public abstract float getYRot();



    @Unique
    private Vec3 lastMountPos = Vec3.ZERO;

    @Unique
    private WeakReference<Entity> lastVehicle = new WeakReference<>(null);

    @Unique
    private int lastMountTime;


    //? if >=1.21.11 {
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setPose(Lnet/minecraft/world/entity/Pose;)V"))
    public void startRide(Entity entity, boolean bl, boolean bl2, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Avatar player)) return;
        if (!player.level().isClientSide()) return;
        if (tickCount()-lastMountTime<2)return;
        lastMountTime=tickCount();
        lastVehicle = new WeakReference<>(entity);
        PlayerAnimationState state = (PlayerAnimationState) player;
        state.smoothMount$stopDismount();

        AnimationType type = VehicleTypes.getType(entity);
        state.animationType(type);
        if (type != null) {
            state.state(PlayerAnimationState.AnimationState.MOUNT);
            state.animationType().mount(state, (EntityContext) player, (EntityContext) entity);
        }

        Minecraft instance = Minecraft.getInstance();
        if (player != instance.player) {
            lastMountPos = player.oldPosition();
            return;
        }

        lastMountPos = SmoothMountClient.instance().lastPlayerPos();

        long time = instance.options.getCameraType().isFirstPerson() ? 300 : 450;
        CameraLerpUtils.startSmoothCamera(time);


    }

    //?} else {
    /*@Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setPose(Lnet/minecraft/world/entity/Pose;)V"))
    public void startRide(Entity entity, boolean bl, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player player)) return;
        if (!player.level().isClientSide()) return;
        if (player == Minecraft.getInstance().player){
//            if (lastVehicle!=null&&lastVehicle.get()==entity&& PredictRidingManager.getLastEntity()==entity) return;
            lastVehicle = new WeakReference<>(entity);
            return;
        }
        if (tickCount()-lastMountTime<2)return;
        lastMountTime=tickCount();
        lastVehicle = new WeakReference<>(entity);
        PlayerAnimationState state = (PlayerAnimationState) player;
        state.smoothMount$stopDismount();

        AnimationType type = VehicleTypes.getType(entity);
        state.animationType(type);
        if (type != null) {
            state.state(PlayerAnimationState.AnimationState.MOUNT);
            state.animationType().mount(state, (EntityContext) player, (EntityContext) entity);
        }
        lastMountPos = EntityUtils.oldPosition(player);
    }
    *///?}

    @Inject(method = "stopRiding", at = @At("HEAD"))
    public void stopRide(CallbackInfo ci) {
        //? if >=1.21.11 {
        if (!(((Object) this) instanceof Avatar player)) return;
        //?} else
        //if (!(((Object) this) instanceof Player player)) return;
        if (!player.level().isClientSide()) return;
        if (vehicle==null)return;
        if (tickCount()-lastMountTime<1)return;
        lastMountPos = EntityUtils.oldPosition(player);
        PlayerAnimationState state = (PlayerAnimationState) player;
        state.smoothMount$stopMount();

        AnimationType type = state.animationType();
        if (type != null) {
            Vec3 findPos = findPosition(vehicle, player);
            state.state(PlayerAnimationState.AnimationState.DISMOUNT);
            type.dismount(state, (EntityContext) player, (EntityContext) vehicle, findPos);
        }

        if (player != Minecraft.getInstance().player) return;
        //long time = 3000;
        long time = 250;
        CameraLerpUtils.startSmoothCamera(time);

    }


    @Override
    public Vec3 getPlayerPos(float delta) {
        return getPosition(delta);
    }

    @Override
    public void setPlayerPos(Vec3 vec) {
        setPos(vec);
    }

    @Override
    public Vec3 getLastPosition() {
        return lastMountPos;
    }

    @Override
    public void setLastPosition(Vec3 vec) {
        lastMountPos = vec;
    }

    //? if <1.21.11 {
    /*@Unique
    private float mountYaw;
    *///?}

    @Override
    public float getMountYaw() {
        //? if <1.21.11 {
        /*return mountYaw;
        *///?} else
        return 0;
    }

    @Override
    public void setMountYaw(float yaw) {
        //? if <1.21.11
        //mountYaw=yaw;
    }

    @Override
    public Optional<Entity> getLastVehicle() {
        return Optional.ofNullable(lastVehicle.get());
    }

    @Override
    public void setLastVehicle(Entity vehicle) {
        lastVehicle = new WeakReference<>(vehicle);
    }

    @Override
    public Vec3 smoothMount$getPassengerAttachmentPoint(Entity entity, float d) {
        //? if >=1.21.1 {
        return getPassengerAttachmentPoint(entity, dimensions, d);
        //?} else
        //return new Vec3(0,getPassengersRidingOffset(),0);
    }

    @Override
    public Vec3 smoothMount$getVehicleAttachmentPoint(Entity entity) {
        //? if >=1.21.1 {
        return getVehicleAttachmentPoint(entity);
        //?} else
        //return new Vec3(0,-getMyRidingOffset(),0);
    }

    @Override
    public Vec3 smoothMount$getPassengerRidingPosition(Entity passenger) {
        //? if >=1.21.1 {
        return getPassengerRidingPosition(passenger);
        //?} else
        //return this.position().add(smoothMount$getPassengerAttachmentPoint(passenger, 1.0F));
    }

    @Override
    public float smoothmount$getPreciseBodyRotation(float a) {
        //? if >=1.21.1 {
        return getPreciseBodyRotation(a);
         //?} else
        //return getViewYRot(a);
    }

    /*@Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;canAddPassenger(Lnet/minecraft/world/entity/Entity;)Z"))
    public void startRideTest(Entity entity, boolean bl, boolean bl2, CallbackInfoReturnable<Boolean> cir){
        //if (!(entity instanceof Player player))return;
        System.out.println("test anim: "+entity);

    }*/

    @Unique
    private static Vec3 findPosition(Entity entity, LivingEntity self) {
        if (self.isRemoved()) return self.position();
        if (entity.isRemoved() || self.level().getBlockState(entity.blockPosition()).is(BlockTags.PORTALS)) {
            double d = Math.max(self.getY(), entity.getY());
            Vec3 vec32 = new Vec3(self.getX(), d, self.getZ());
            if (self.getBbWidth() <= 4.0f && self.getBbHeight() <= 4.0f) {
                double e = (double) self.getBbHeight() / 2.0;
                Vec3 vec322 = vec32.add(0.0, e, 0.0);
                VoxelShape voxelShape = Shapes.create(AABB.ofSize(vec322, self.getBbWidth(), self.getBbHeight(), self.getBbWidth()));
                vec32 = self.level().findFreePosition(self, voxelShape, vec322, self.getBbWidth(), self.getBbHeight(), self.getBbWidth()).map(vec3 -> vec3.add(0.0, -e, 0.0)).orElse(vec32);
            }
            return vec32;
        }
        return entity.getDismountLocationForPassenger(self);
    }

    @Override
    public int tickCount() {
        return tickCount;
    }

    @Override
    public Vec3 getPos() {
        return position;
    }

    @Override
    public float yBodyRot() {
        return yRot();
    }

    @Override
    public float yRot() {
        return yRot;
    }

    @Override
    public float xRot() {
        return xRot;
    }

    //? if <=1.21.1 {
    /*@Override
    public int smoothMount$lastMountTick() {
        return lastMountTime;
    }

    @Override
    public void smoothMount$lastMountTick(int tick) {
        lastMountTime=tick;
    }
    *///?}
}
