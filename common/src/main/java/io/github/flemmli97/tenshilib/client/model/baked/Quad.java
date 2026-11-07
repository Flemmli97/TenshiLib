package io.github.flemmli97.tenshilib.client.model.baked;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Arrays;

public record Quad(Vertex[] vertices, Vec3i normal) {

    public void render(PoseStack.Pose pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        Vector3f normal = new Vector3f(this.normal().getX(), this.normal().getY(), this.normal().getZ());
        Vector3f pos = new Vector3f();
        Matrix4f matrix4f = pose.pose();
        for (Vertex vertex : this.vertices()) {
            matrix4f.transformPosition(vertex.x() / 16, vertex.y() / 16, vertex.z() / 16, pos);
            buffer.addVertex(pos.x(), pos.y(), pos.z(), color,
                    vertex.u(), vertex.v(), packedOverlay, packedLight, normal.x(), normal.y(), normal.z());
        }
    }

    @Override
    public @NotNull String toString() {
        return String.format("Quad(%s, %s)", Arrays.toString(this.vertices()), this.normal());
    }
}
