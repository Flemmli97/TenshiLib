package io.github.flemmli97.tenshilib.client.model.baked;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.List;

public record Bone(String name, Bone parent,
                   float pivotX, float pivotY, float pivotZ,
                   float rotationX, float rotationY, float rotationZ,
                   List<Bone> children, List<Mesh> meshes) {

    public Bone(String name, Bone parent, Vector3f pivot, Vector3f rotation, List<Bone> children, List<Mesh> meshes) {
        this(name, parent, pivot.x(), pivot.y(), pivot.z(), rotation.x(), rotation.y(), rotation.z(), children, meshes);
    }

    public void translateTo(PoseStack poseStack) {
        poseStack.translate(this.pivotX() / 16.0F, this.pivotY() / 16.0F, this.pivotZ() / 16.0F);
    }

    public void translateAway(PoseStack poseStack) {
        poseStack.translate(-this.pivotX() / 16.0F, -this.pivotY() / 16.0F, -this.pivotZ() / 16.0F);
    }

    @Override
    public @NotNull String toString() {
        return String.format("Bone[name=%s, parent=%s, pivot=[%s,%s,%s], rotation=[%s,%s,%s], children=%s, meshes=%s]",
                this.name(), this.parent() != null ? this.parent().name() : "null",
                this.pivotX(), this.pivotY(), this.pivotZ(),
                this.rotationX(), this.rotationY(), this.rotationZ(),
                this.children().stream().map(Bone::name).toList(), this.meshes());
    }
}