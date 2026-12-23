package com.enderium.smoothmount.client.model.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;

public interface ModelCompat {



    void smoothMount$offset(PoseStack stack);



    static void offset(Model model, PoseStack stack){
        if (model instanceof ModelCompat compat)compat.smoothMount$offset(stack);
    }

}
