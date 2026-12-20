package com.enderium.smoothmount.client.model;

import com.enderium.smoothmount.mixin.client.accesor.ModelPartAccessor;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static com.enderium.smoothmount.client.util.ModelPartUtils.setPos;
import static com.enderium.smoothmount.client.util.ModelPartUtils.setRot;

public class ModelPivot {
    private static final Vector3f ZERO=new Vector3f();

    private final Vector3f position=new Vector3f();
    private final Vector3f rotation=new Vector3f();
    private final ModelPart part;
    private final List<ModelPivot> children=new ArrayList<>();
    private final Vector3f offsetPivot=new Vector3f();
    private final Vector3f initParent=new Vector3f();
    private final Quaternionf quatRotation = new Quaternionf();

    public ModelPivot(ModelPart part) {
        this.part = part;
    }


    public void apply(){
        apply(ZERO,ZERO,ZERO);
    }

    public void apply(Vector3f initParent, Vector3f globalPosition, Vector3f globalRotation) {
        calculate(initParent, globalPosition, globalRotation);
        setPos(this.initParent,part.getInitialPose());
        for (ModelPivot child : children) {
            child.apply(this.initParent,position,rotation);
        }
    }



    protected void calculate(Vector3f initParent, Vector3f globalPosition, Vector3f globalRotation) {
        setPos(position,part);
        setRot(rotation,part);
        position.sub(initParent);

        if (globalRotation.x != 0.0F || globalRotation.y != 0.0F || globalRotation.z != 0.0F) {
            position.rotate(quatRotation.rotationZYX(globalRotation.z,globalRotation.y,globalRotation.x));
        }

        position.add(globalPosition);
        rotation.add(globalRotation);

        if (offsetPivot.x != 0.0F || offsetPivot.y != 0.0F || offsetPivot.z != 0.0F) {
            position.add(offsetPivot.rotate(quatRotation.rotationZYX(rotation.z,rotation.y,rotation.x),new Vector3f()));
            position.sub(offsetPivot);
        }

        part.x=position.x;
        part.y=position.y;
        part.z=position.z;

        part.xRot=rotation.x;
        part.yRot=rotation.y;
        part.zRot=rotation.z;


    }

    public ModelPart part() {
        return part;
    }

    public List<ModelPivot> children() {
        return children;
    }

    public Vector3f offsetPivot() {
        return offsetPivot;
    }

    public static ModelPivot of(ModelPart part){
        return new ModelPivot(part);
    }
    public static ModelPivot of(ModelPart part, List<ModelPivot> children){
        ModelPivot pivot = new ModelPivot(part);
        pivot.children().addAll(children);
        return pivot;
    }

    public static ModelPivot of(ModelPart part, ModelPivot... children){
        return of(part, List.of(children));
    }

    public static ModelPivot of(ModelPart part, ModelPart... children){
        return of(part, from(children));
    }

    public static ModelPivot all(ModelPart part){
        return of(part,  ((ModelPartAccessor)(Object)part).children().values().stream().map(ModelPivot::of).toList());
    }

    public static List<ModelPivot> from(ModelPart... parts){
        return Arrays.stream(parts).map(ModelPivot::of).toList();
    }

    public static void addAllNoExists(ModelPivot pivot){
        HashSet<ModelPart> parts=new HashSet<>();
        addParts(pivot,parts);

        pivot.children().addAll(((ModelPartAccessor)(Object)pivot.part).children().values().stream().filter(part1 -> !parts.contains(part1)).map(ModelPivot::of).toList());

    }

    private static void addParts(ModelPivot pivot, HashSet<ModelPart> parts){
        for (ModelPivot piv : pivot.children()) parts.add(piv.part());
        for (ModelPivot piv : pivot.children()) addParts(piv, parts);
    }

}
