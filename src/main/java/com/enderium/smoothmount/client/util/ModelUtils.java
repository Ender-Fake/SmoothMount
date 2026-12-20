package com.enderium.smoothmount.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.text.CompactNumberFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Optional;

public class ModelUtils {

    public static final NumberFormat format = new DecimalFormat("0.00");

    public static Optional<ModelPart> getPart(ModelPart root, String path) {
        String[] parts = path.split("\\.");
        if (parts.length == 0) return root.hasChild(path) ? Optional.of(root.getChild(path)) : Optional.empty();
        return getPart(root, parts);
    }

    public static Optional<ModelPart> getPart(ModelPart root, String... parts) {
        ModelPart currentPart = root;
        for (String part : parts) {
            if (!currentPart.hasChild(part)) return Optional.empty();
            currentPart = currentPart.getChild(part);
        }
        return Optional.of(currentPart);
    }


    public static String toString(ModelPart part) {
        return format.format(part.x) + " " + format.format(part.y) + " " + format.format(part.z);
    }


    public static void offsetPart(PoseStack poseStack, ModelPart part){

        part.translateAndRotate(poseStack);

    }


}
