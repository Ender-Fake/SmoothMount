package com.enderium.smoothmount.client.entity;

import com.enderium.smoothmount.client.model.animation.entity.AnimationType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.equine.AbstractHorse;
//?} else
//import net.minecraft.world.entity.animal.horse.AbstractHorse;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.pig.Pig;
//?} else
//import net.minecraft.world.entity.animal.Pig;

public class VehicleTypes {

    //private static List<EntityType>


    public static AnimationType getType(Entity entity) {
        if (entity instanceof Pig) return AnimationType.DefaultAnimation;
        if (entity instanceof Camel) return null;
        //if (entity instanceof VehicleEntity) return AnimationType.MinecartAnimation;
        if (entity instanceof AbstractHorse) return AnimationType.DefaultAnimation;
        return null;
    }


}
