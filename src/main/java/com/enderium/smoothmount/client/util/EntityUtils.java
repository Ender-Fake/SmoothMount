package com.enderium.smoothmount.client.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class EntityUtils {


    public static Vec3 oldPosition(Entity entity){
        //? if >=1.21.11 {
        return entity.oldPosition();
         //?} else
        //return new Vec3(entity.xOld,entity.yOld,entity.zOld);
    }

}
