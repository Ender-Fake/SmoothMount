package com.enderium.smoothmount.mixin.client.model;

import com.enderium.smoothmount.client.model.compat.ModelCompat;
import com.enderium.smoothmount.client.util.ModelPartUtils;
import com.enderium.smoothmount.client.util.ModelUtils;
import com.enderium.smoothmount.compat.OtherRenderPart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <=1.21.1 {
/*import net.minecraft.client.model.ElytraModel;
*///?} else {
import net.minecraft.client.model.object.equipment.ElytraModel;
//?}


@Mixin(ElytraModel.class)
public abstract class ElytraModelMixin implements ModelCompat {

    @Unique
    private boolean isFresh;

    @Inject(method = "<init>", at = @At("RETURN"))
    public void afterInit(ModelPart modelPart, CallbackInfo ci){
        isFresh=ModelUtils.getPart(modelPart, "right_wing.EMF_right_wing.EMF_Created_by_FreshLX_for_Fresh_Animations").isPresent();


/*        if (isFresh) {
            ModelUtils.getPart(modelPart, "right_wing.EMF_right_wing.EMF_wings").ifPresent(part -> {
                wingParts=new WingParts(part.getChild("EMF_left_wing2"),part.getChild("EMF_right_wing2"));
            });
        }*/

    }


    @Override
    public void smoothMount$offset(PoseStack stack) {
        if (!isFresh)return;
        //? if <=1.21.1 {
        /*stack.mulPose(Axis.ZN.rotationDegrees(14f));
        stack.translate(0.3f,0,0);
        *///?} else {
        stack.rotate(Axis.ZN.rotationDegrees(14f));
        stack.translate(0.3f,0,0);
        //?}


    }


}
