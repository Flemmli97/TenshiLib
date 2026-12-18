package io.github.flemmli97.tenshilib.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.flemmli97.tenshilib.client.model.baked.Bone;
import io.github.flemmli97.tenshilib.client.model.baked.Mesh;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public class ModelPartsContainer {

    private final ModelPartExtended root;
    private final Map<String, ModelPartExtended> childrenToName = new HashMap<>();

    public ModelPartsContainer(ModelPartExtended root) {
        this.root = root;
        this.childrenToName.put(root.name, this.root);
        this.root.getMappedParts(this.childrenToName);
    }

    public ModelPartExtended getPart(String name) {
        ModelPartExtended modelPart = this.childrenToName.get(name);
        if (modelPart == null) {
            throw new NoSuchElementException("Can't find part " + name);
        } else {
            return modelPart;
        }
    }

    public Optional<ModelPartExtended> getOptionalPart(String name) {
        return Optional.ofNullable(this.childrenToName.get(name));
    }

    /**
     * Used only in animation
     */
    protected ModelPartExtended getPartNullable(String name) {
        return this.childrenToName.get(name);
    }

    public void resetPoses() {
        this.root.resetAll();
    }

    /**
     * @return The root part containing all other parts. This part usually does not have any transformations applied!
     */
    public ModelPartExtended getRoot() {
        return this.root;
    }

    public static class ModelPartExtended {

        private final String name;
        private final ModelPartExtended parent;
        @Nullable
        private final Bone bone;

        public float x, y, z;
        public float xRot, yRot, zRot;
        public float xScale = 1, yScale = 1, zScale = 1;
        public boolean visible = true;
        private final Map<String, ModelPartExtended> children;

        private PoseExtended defaultPose = PoseExtended.DEFAULT;

        public ModelPartExtended(Collection<Bone> bones) {
            this.name = "model_root";
            this.parent = null;
            this.bone = null;
            this.children = bones.stream().collect(Collectors.toMap(Bone::name, b -> new ModelPartExtended(b, this)));
        }

        public ModelPartExtended(Bone bone) {
            this(bone, null);
        }

        private ModelPartExtended(Bone bone, ModelPartExtended parent) {
            this.name = bone.name();
            this.parent = parent;
            this.bone = bone;
            this.children = bone.children().stream().collect(Collectors.toMap(Bone::name, b -> new ModelPartExtended(b, this)));
        }

        /**
         * Obtain the pose for this part
         *
         * @param absolute If true returns the real pose of the bone. Otherwise only returns the changes (e.g. induced by animations)
         */
        public PartPose storePose(boolean absolute) {
            if (absolute && this.bone != null) {
                return PartPose.offsetAndRotation(this.x + this.bone.pivotX(), this.y + this.bone.pivotY(), this.z + this.bone.pivotZ(),
                        this.xRot + this.bone.rotationX(), this.yRot + this.bone.rotationY(), this.zRot + this.bone.rotationZ());
            }
            return PartPose.offsetAndRotation(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot);
        }

        /**
         * Obtain the pose for this part
         *
         * @param absolute If true returns the real pose of the bone. Otherwise only returns the changes (e.g. induced by animations)
         */
        public PoseExtended extendedPose(boolean absolute) {
            if (absolute && this.bone != null) {
                return new PoseExtended(this.x + this.bone.pivotX(), this.y + this.bone.pivotY(), this.z + this.bone.pivotZ(),
                        this.xRot + this.bone.rotationX(), this.yRot + this.bone.rotationY(), this.zRot + this.bone.rotationZ(),
                        this.xScale, this.yScale, this.zScale);
            }
            return new PoseExtended(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot, this.xScale, this.yScale, this.zScale);
        }

        public void loadPose(PartPose pose, boolean absolute) {
            this.setPos(pose.x, pose.y, pose.z, absolute);
            this.setRotation(pose.xRot, pose.yRot, pose.zRot, absolute);
        }

        public void loadPose(PoseExtended pose, boolean absolute) {
            this.setPos(pose.x, pose.y, pose.z, absolute);
            this.setRotation(pose.xRot, pose.yRot, pose.zRot, absolute);
            this.setScale(pose.xScale, pose.yScale, pose.zScale);
        }

        public void loadPoseRecursive(PoseExtended pose, boolean absolute) {
            this.loadPose(pose, absolute);
            this.children.values().forEach(m -> m.loadPoseRecursive(pose, absolute));
        }

        public ModelPartExtended getChild(String string) {
            ModelPartExtended modelPart = this.children.get(string);
            if (modelPart == null) {
                throw new NoSuchElementException("Can't find part " + string);
            } else {
                return modelPart;
            }
        }

        public void setPos(float x, float y, float z) {
            this.setPos(x, y, z, false);
        }

        public void setPos(float x, float y, float z, boolean absolute) {
            if (absolute && this.bone != null) {
                x -= this.bone.pivotX();
                y -= this.bone.pivotY();
                z -= this.bone.pivotZ();
            }
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public void setRotation(float xRot, float yRot, float zRot) {
            this.setRotation(xRot, yRot, zRot, false);
        }

        public void setRotation(float xRot, float yRot, float zRot, boolean absolute) {
            if (absolute && this.bone != null) {
                xRot -= this.bone.rotationX();
                yRot -= this.bone.rotationY();
                zRot -= this.bone.rotationZ();
            }
            this.xRot = xRot;
            this.yRot = yRot;
            this.zRot = zRot;
        }

        public void setScale(float x, float y, float z) {
            this.xScale = x;
            this.yScale = y;
            this.zScale = z;
        }

        public void reset() {
            this.loadPose(this.getDefaultPose(), false);
        }

        public void resetAll() {
            this.reset();
            this.children.values().forEach(ModelPartExtended::resetAll);
        }

        public void setAllVisible(boolean visible) {
            this.visible = visible;
            this.children.values().forEach(m -> m.setAllVisible(visible));
        }

        public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j) {
            this.render(poseStack, vertexConsumer, i, j, 0xFFFFFFFF);
        }

        public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int color) {
            if (this.visible) {
                if (!this.isEmpty() || !this.children.isEmpty()) {
                    poseStack.pushPose();
                    this.setupPoseStack(poseStack);
                    this.renderBone(poseStack, vertexConsumer, i, j, color);
                    for (ModelPartExtended modelPart : this.children.values()) {
                        modelPart.render(poseStack, vertexConsumer, i, j, color);
                    }
                    poseStack.popPose();
                }
            }
        }

        /**
         * Renders child parts even if current part is invisible
         */
        public void renderForced(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int color) {
            if (!this.isEmpty() || !this.children.isEmpty()) {
                poseStack.pushPose();
                this.setupPoseStack(poseStack);
                if (this.visible) {
                    this.renderBone(poseStack, vertexConsumer, i, j, color);
                }
                for (ModelPartExtended modelPart : this.children.values()) {
                    modelPart.renderForced(poseStack, vertexConsumer, i, j, color);
                }
                poseStack.popPose();
            }
        }

        public void visit(PoseStack poseStack, Visitor visitor) {
            this.visit(poseStack, visitor, "");
        }

        private void visit(PoseStack poseStack, Visitor visitor, String string) {
            if (!this.isEmpty() || !this.children.isEmpty()) {
                poseStack.pushPose();
                this.translateAndRotate(poseStack);
                if (this.bone != null) {
                    PoseStack.Pose pose = poseStack.last();
                    for (int i = 0; i < this.bone.meshes().size(); ++i) {
                        visitor.visit(pose, string, i, this.bone.meshes().get(i));
                    }
                }
                String string2 = string + "/";
                this.children.forEach((string2x, modelPart) -> modelPart.visit(poseStack, visitor, string2 + string2x));
                poseStack.popPose();
            }
        }

        public void translateAndRotateWithParents(PoseStack poseStack) {
            this.translateAndRotateWithParents(poseStack, false);
        }

        public void translateAndRotateWithParents(PoseStack poseStack, boolean excludeSelf) {
            ModelPartExtended part = excludeSelf ? this.parent : this;
            if (part == null)
                return;
            List<ModelPartExtended> parts = new ArrayList<>();
            parts.add(part);
            while (part.parent != null) {
                part = part.parent;
                parts.add(part);
            }
            for (int i = parts.size() - 1; i >= 0; i--) {
                ModelPartExtended modelPart = parts.get(i);
                if (i == 0)
                    modelPart.translateAndRotate(poseStack);
                else
                    modelPart.setupPoseStack(poseStack);
            }
        }

        public void setupPoseStackParents(PoseStack poseStack) {
            ModelPartExtended part = this.parent;
            if (part == null)
                return;
            List<ModelPartExtended> parts = new ArrayList<>();
            parts.add(part);
            while (part.parent != null) {
                part = part.parent;
                parts.add(part);
            }
            for (int i = parts.size() - 1; i >= 0; i--) {
                parts.get(i).setupPoseStack(poseStack);
            }
        }

        /**
         * Translates to this bones location
         */
        public void translateAndRotate(PoseStack poseStack) {
            this.setupPoseStack(poseStack);
            if (this.bone != null)
                this.bone.translateTo(poseStack);
        }

        /**
         * Sets up the PoseStack. For rendering since meshes are not relative to their bone the PoseStack will not actually be at the bones pivot.
         * To have a PoseStack at the bones pivot see {@link #translateAndRotate(PoseStack)}
         */
        public void setupPoseStack(PoseStack poseStack) {
            if (this.bone == null)
                return;
            poseStack.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
            this.bone.translateTo(poseStack);
            float xRot = this.xRot;
            float yRot = this.yRot;
            float zRot = this.zRot;
            xRot += this.bone.rotationX();
            yRot += this.bone.rotationY();
            zRot += this.bone.rotationZ();
            if (zRot != 0.0F)
                poseStack.mulPose(Axis.ZP.rotation(zRot));
            if (yRot != 0.0F)
                poseStack.mulPose(Axis.YP.rotation(yRot));
            if (xRot != 0.0F)
                poseStack.mulPose(Axis.XP.rotation(xRot));
            if (this.xScale != 1 || this.yScale != 1 || this.zScale != 1)
                poseStack.scale(this.xScale, this.yScale, this.zScale);
            this.bone.translateAway(poseStack);
        }

        private void renderBone(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
            if (FastColor.ARGB32.alpha(color) == 0 || this.bone == null)
                return;
            for (Mesh mesh : this.bone.meshes()) {
                mesh.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
            }
        }

        public boolean isEmpty() {
            return this.bone == null || this.bone.meshes().isEmpty();
        }

        public void getMappedParts(Map<String, ModelPartExtended> map) {
            this.children.forEach((key, value) -> {
                if (map.containsKey(key))
                    throw new IllegalStateException("Part with name " + key + " already exists!");
                map.put(key, value);
                value.getMappedParts(map);
            });
        }

        public void forEach(BiConsumer<String, ModelPartExtended> consumer) {
            this.children.forEach((name, part) -> {
                consumer.accept(name, part);
                part.forEach(consumer);
            });
        }

        public PoseExtended getDefaultPose() {
            return this.defaultPose;
        }

        public void updateDefaultPose(PoseExtended defaultPose) {
            this.defaultPose = defaultPose;
        }

        @Override
        public String toString() {
            return String.format("Part: %s, Pos:[%s,%s,%s] - Rot:[%s,%s,%s] - Scale[%s,%s,%s]", this.name,
                    this.x, this.y, this.z, this.xRot, this.yRot, this.zRot, this.xScale, this.yScale, this.zScale);
        }
    }

    public interface Visitor {
        void visit(PoseStack.Pose pose, String name, int idx, Mesh mesh);
    }
}
