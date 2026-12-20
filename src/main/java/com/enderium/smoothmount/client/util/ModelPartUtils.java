package com.enderium.smoothmount.client.util;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Vector3f;

public class ModelPartUtils {


    public static Vector3f setPos(Vector3f dest, PartPose pose){
        //? if <=1.21.1 {
        /*dest.set(pose.x,pose.y,pose.z);
        *///?} else {
        dest.set(pose.x(),pose.y(),pose.z());
        //?}
        return dest;
    }

    public static Vector3f setRot(Vector3f dest, PartPose pose){
        //? if <=1.21.1 {
        /*dest.set(pose.xRot,pose.yRot,pose.zRot);
        *///?} else {
        dest.set(pose.xRot(),pose.yRot(),pose.zRot());
        //?}
        return dest;
    }

    public static Vector3f setPos(Vector3f dest, ModelPart pose){
        return dest.set(pose.x,pose.y,pose.z);
    }

    public static Vector3f setRot(Vector3f dest, ModelPart pose){
        return dest.set(pose.xRot,pose.yRot,pose.zRot);
    }

    public static Vector3f setScale(Vector3f dest, ModelPart pose){
        return dest.set(pose.xScale,pose.yScale,pose.zScale);
    }

}
