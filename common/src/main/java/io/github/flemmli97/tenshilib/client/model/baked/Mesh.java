package io.github.flemmli97.tenshilib.client.model.baked;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.Arrays;

public record Mesh(Quad[] quads, float pivotX, float pivotY, float pivotZ,
                   float rotationX, float rotationY, float rotationZ) {

    public Mesh(Quad[] quads, Vector3f pivot, Vector3f rotation) {
        this(quads, pivot.x(), pivot.y(), pivot.z(), rotation.x(), rotation.y(), rotation.z());
    }

    public void translateTo(PoseStack poseStack) {
        poseStack.translate(this.pivotX() / 16.0F, this.pivotY() / 16.0F, this.pivotZ() / 16.0F);
    }

    public void translateAway(PoseStack poseStack) {
        poseStack.translate(-this.pivotX() / 16.0F, -this.pivotY() / 16.0F, -this.pivotZ() / 16.0F);
    }

    public void rotate(PoseStack poseStack) {
        if (this.rotationZ() != 0)
            poseStack.mulPose(Axis.ZP.rotation(this.rotationZ()));
        if (this.rotationY() != 0)
            poseStack.mulPose(Axis.YP.rotation(this.rotationY()));
        if (this.rotationX() != 0)
            poseStack.mulPose(Axis.XP.rotation(this.rotationX()));
    }

    private void setupForRender(PoseStack poseStack) {
        this.translateTo(poseStack);
        this.rotate(poseStack);
        this.translateAway(poseStack);
    }

    public void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        poseStack.pushPose();
        this.setupForRender(poseStack);
        PoseStack.Pose pose = poseStack.last();
        for (Quad quad : this.quads()) {
            quad.render(pose, buffer, packedLight, packedOverlay, color);
        }
        poseStack.popPose();
    }

    @Override
    public @NotNull String toString() {
        return String.format("Mesh[quads=%s, pivot=[%s,%s,%s], rotation=[%s,%s,%s]", Arrays.toString(this.quads()),
                this.pivotX(), this.pivotY(), this.pivotZ(),
                this.rotationX(), this.rotationY(), this.rotationZ());
    }
}
