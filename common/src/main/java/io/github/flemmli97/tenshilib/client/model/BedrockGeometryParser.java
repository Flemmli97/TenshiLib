package io.github.flemmli97.tenshilib.client.model;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import io.github.flemmli97.tenshilib.client.model.baked.Bone;
import io.github.flemmli97.tenshilib.client.model.baked.Mesh;
import io.github.flemmli97.tenshilib.client.model.baked.Quad;
import io.github.flemmli97.tenshilib.client.model.baked.Vertex;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BedrockGeometryParser {

    public static final Gson GSON = new GsonBuilder().setLenient()
            .registerTypeAdapter(BedrockGeometry.class, BedrockGeometry.deserializer())
            .registerTypeAdapter(UnbakedBone.class, UnbakedBone.deserializer())
            .registerTypeAdapter(UnbakedCube.class, UnbakedCube.deserializer()).create();


    private static float flipY(float y) {
        return -y + 24;
    }

    private static Vector3f parseVec(JsonElement element) {
        return parseVec(element, false);
    }

    /**
     * Vanilla models are normally flipped.
     * The LivingEntityRender unflips them again but this will break our models if we dont also flip them first.
     * Technically vanilla applies a scaling of -x -y but geo models already have a -x modifier so only y needs to be adjusted.
     * Same with rotation: Geo models already have rotation adjusted
     */
    private static Vector3f parseVec(JsonElement element, boolean flip) {
        if (element == null || element.isJsonNull())
            return new Vector3f();
        if (element.isJsonPrimitive()) {
            return new Vector3f(element.getAsFloat());
        } else if (element instanceof JsonArray arr) {
            Vector3f vec = new Vector3f(arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat());
            if (flip) {
                vec.set(vec.x(), flipY(vec.y()), vec.z());
            }
            return vec;
        }
        return new Vector3f();
    }

    private static Vector3f processRotation(Vector3f rotation) {
        return rotation.mul(Mth.DEG_TO_RAD);
    }

    public record BedrockGeometry(int textureWidth, int textureHeight, List<UnbakedBone> unbakedBones) {

        private static JsonDeserializer<BedrockGeometry> deserializer() {
            return (json, type, ctx) -> {
                JsonArray geom = GsonHelper.getAsJsonArray(json.getAsJsonObject(), "minecraft:geometry");
                JsonObject obj = geom.get(0).getAsJsonObject();
                JsonObject description = GsonHelper.getAsJsonObject(obj, "description");
                int textureWidth = GsonHelper.getAsInt(description, "texture_width");
                int textureHeight = GsonHelper.getAsInt(description, "texture_height");
                return new BedrockGeometry(textureWidth, textureHeight,
                        Arrays.stream(ctx.<UnbakedBone[]>deserialize(GsonHelper.getAsJsonArray(obj, "bones", new JsonArray()), UnbakedBone[].class)).toList());
            };
        }

        public ModelPartsContainer bake(DeformationChange deformation) {
            List<BoneBuilder> rootBones = new ArrayList<>();
            Map<String, BoneBuilder> boneMap = new HashMap<>();
            this.unbakedBones().forEach(bone -> bone.collect(rootBones, boneMap));
            return new ModelPartsContainer(new ModelPartsContainer.ModelPartExtended(rootBones.stream()
                    .map(b -> b.build(deformation, this.textureWidth, this.textureHeight)).toList()));
        }
    }

    public record UnbakedBone(String name, String parent, boolean mirror, float inflate,
                              Vector3f pivot, Vector3f rotation,
                              List<UnbakedCube> unbakedCubes) {

        private static JsonDeserializer<UnbakedBone> deserializer() {
            return (json, type, ctx) -> {
                JsonObject obj = json.getAsJsonObject();
                return new UnbakedBone(
                        GsonHelper.getAsString(obj, "name"),
                        GsonHelper.getAsString(obj, "parent", ""),
                        GsonHelper.getAsBoolean(obj, "mirror", false),
                        GsonHelper.getAsFloat(obj, "inflate", 0),
                        parseVec(obj.get("pivot"), true),
                        processRotation(parseVec(obj.get("rotation"))),
                        Arrays.stream(ctx.<UnbakedCube[]>deserialize(GsonHelper.getAsJsonArray(obj, "cubes", new JsonArray()), UnbakedCube[].class)).toList()
                );
            };
        }

        void collect(List<BoneBuilder> rootBones, Map<String, BoneBuilder> lookup) {
            BoneBuilder builder = lookup.compute(this.name(), (k, o) -> o == null ? new BoneBuilder(this) : new BoneBuilder(this, o));
            if (this.parent() == null || this.parent().isEmpty()) {
                rootBones.add(builder);
            } else {
                BoneBuilder parent = lookup.computeIfAbsent(this.parent(), k -> new BoneBuilder(null));
                parent.addChild(this.name(), builder);
            }
        }
    }

    public record UnbakedCube(Vector3f origin, Vector3f size, Vector3f pivot, Vector3f rotation, boolean mirror,
                              float inflate,
                              Either<BoxUv, Map<Direction, FaceUv>> uv) {

        private static JsonDeserializer<UnbakedCube> deserializer() {
            return (json, type, ctx) -> {
                JsonObject obj = json.getAsJsonObject();
                return new UnbakedCube(
                        parseVec(obj.get("origin")),
                        parseVec(obj.get("size")),
                        parseVec(obj.get("pivot"), true),
                        processRotation(parseVec(obj.get("rotation"))),
                        GsonHelper.getAsBoolean(obj, "mirror", false),
                        GsonHelper.getAsFloat(obj, "inflate", 0),
                        parseUV(obj.get("uv"))
                );
            };
        }

        public Mesh bake(DeformationChange deformation, float textureX, float textureY, boolean boneMirror) {
            // Exports have the x axis flipped
            float x2 = (this.origin().x() - this.inflate() - deformation.growX());
            float x = (this.origin().x() + this.size().x() + this.inflate() + deformation.growX());
            float y = flipY(this.origin().y() - this.inflate() - deformation.growY());
            float y2 = flipY(this.origin().y() + this.size().y() + this.inflate() + deformation.growY());
            float z = this.origin().z() - this.inflate() - deformation.growZ();
            float z2 = this.origin().z() + this.size().z() + this.inflate() + deformation.growZ();
            if (this.mirror()) {
                float x2o = x2;
                x2 = x;
                x = x2o;
            }
            if (boneMirror) {
                x *= -1;
                x2 *= -1;
            }

            List<Quad> quads = new ArrayList<>();
            Vertex xyz = new Vertex(x, y, z);
            Vertex Xyz = new Vertex(x2, y, z);
            Vertex XYz = new Vertex(x2, y2, z);
            Vertex xYz = new Vertex(x, y2, z);
            Vertex xyZ = new Vertex(x, y, z2);
            Vertex XyZ = new Vertex(x2, y, z2);
            Vertex XYZ = new Vertex(x2, y2, z2);
            Vertex xYZ = new Vertex(x, y2, z2);

            for (Direction direction : Direction.values()) {
                float[] uvs = this.uv().map(box -> box.getUV(direction, this.size(), textureX, textureY),
                        face -> {
                            FaceUv faceUv = face.get(direction);
                            return faceUv != null ? faceUv.getUV(textureX, textureY) : null;
                        });
                if (uvs == null)
                    continue;
                Vertex[] vertices = switch (direction) {
                    case UP -> new Vertex[]{
                            XYZ.withUv(uvs[0], uvs[1]),
                            xYZ.withUv(uvs[2], uvs[3]),
                            xYz.withUv(uvs[4], uvs[5]),
                            XYz.withUv(uvs[6], uvs[7]),
                    };
                    case DOWN -> new Vertex[]{
                            XyZ.withUv(uvs[0], uvs[1]),
                            xyZ.withUv(uvs[2], uvs[3]),
                            xyz.withUv(uvs[4], uvs[5]),
                            Xyz.withUv(uvs[6], uvs[7]),
                    };
                    case EAST -> new Vertex[]{
                            XYZ.withUv(uvs[0], uvs[1]),
                            XYz.withUv(uvs[2], uvs[3]),
                            Xyz.withUv(uvs[4], uvs[5]),
                            XyZ.withUv(uvs[6], uvs[7]),
                    };
                    case NORTH -> new Vertex[]{
                            XYz.withUv(uvs[0], uvs[1]),
                            xYz.withUv(uvs[2], uvs[3]),
                            xyz.withUv(uvs[4], uvs[5]),
                            Xyz.withUv(uvs[6], uvs[7]),
                    };
                    case WEST -> new Vertex[]{
                            xYz.withUv(uvs[0], uvs[1]),
                            xYZ.withUv(uvs[2], uvs[3]),
                            xyZ.withUv(uvs[4], uvs[5]),
                            xyz.withUv(uvs[6], uvs[7]),
                    };
                    case SOUTH -> new Vertex[]{
                            xYZ.withUv(uvs[0], uvs[1]),
                            XYZ.withUv(uvs[2], uvs[3]),
                            XyZ.withUv(uvs[4], uvs[5]),
                            xyZ.withUv(uvs[6], uvs[7]),
                    };
                };
                Vec3i normal = direction.getNormal();
                if (normal.getX() != 0 && this.mirror() != boneMirror)
                    normal = new Vec3i(-normal.getX(), normal.getY(), normal.getZ());
                quads.add(new Quad(vertices, normal));
            }
            return new Mesh(quads.toArray(Quad[]::new), this.pivot(), this.rotation());
        }

        private static Either<BoxUv, Map<Direction, FaceUv>> parseUV(JsonElement element) {
            if (element == null || element.isJsonNull())
                return null;
            if (element instanceof JsonArray arr) {
                return Either.left(new BoxUv(arr.get(0).getAsInt(), arr.get(1).getAsInt()));
            }
            try {
                if (element instanceof JsonObject obj) {
                    Map<Direction, FaceUv> uvs = new HashMap<>();
                    for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                        Direction direction = Direction.byName(entry.getKey());
                        if (direction == null)
                            throw new JsonParseException("Unkown direction value: " + entry.getKey());
                        JsonObject faceObj = entry.getValue().getAsJsonObject();
                        JsonArray uvArr = faceObj.get("uv").getAsJsonArray();
                        JsonArray uvSizeArr = faceObj.get("uv_size").getAsJsonArray();
                        int rotation = GsonHelper.getAsInt(faceObj, "uv_rotation", 0);
                        int u = uvArr.get(0).getAsInt();
                        int uSize = uvSizeArr.get(0).getAsInt();
                        int v = uvArr.get(1).getAsInt();
                        int vSize = uvSizeArr.get(1).getAsInt();
                        if (uSize == 0 || vSize == 0)
                            continue;
                        if (uSize < 0) {
                            u += uSize;
                            uSize *= -1;
                        }
                        if (vSize < 0) {
                            v += vSize;
                            vSize *= -1;
                        }
                        uvs.put(direction, new FaceUv(
                                new int[]{u, v},
                                new int[]{uSize, vSize},
                                rotation
                        ));
                    }
                    return Either.right(uvs);
                }
                throw new JsonParseException("Unable to parse uv data");
            } catch (Exception e) {
                throw new JsonParseException("Error parsing uv data", e);
            }
        }
    }

    public record BoxUv(int u, int v) {

        public float[] getUV(Direction direction, Vector3f boxSize, float textureX, float textureY) {
            int x = Mth.floor(boxSize.x());
            int y = Mth.floor(boxSize.y());
            int z = Mth.floor(boxSize.z());
            int[] uvRaw = switch (direction) {
                case UP -> new int[]{this.u + z, this.v, this.u + z + x, this.v + z};
                case DOWN -> new int[]{this.u + z + x, this.v, this.u + z + x + x, this.v + z};
                case EAST -> new int[]{this.u, this.v + z, this.u + z, this.v + z + y};
                case NORTH -> new int[]{this.u + z, this.v + z, this.u + z + x, this.v + z + y};
                case WEST -> new int[]{this.u + z + x, this.v + z, this.u + z + x + z, this.v + z + y};
                case SOUTH -> new int[]{this.u + z + x + z, this.v + z, this.u + z + x + z + x, this.v + z + y};
            };
            float[] uv = new float[]{
                    uvRaw[0] / textureX, uvRaw[1] / textureY, uvRaw[2] / textureX, uvRaw[3] / textureY
            };
            return new float[]{uv[0], uv[1], uv[2], uv[1], uv[2], uv[3], uv[0], uv[3]};
        }
    }

    public record FaceUv(int[] uv, int[] uvSize, int rotation) {

        public float[] getUV(float textureX, float textureY) {
            float u = this.uv[0] / textureX;
            float v = this.uv[1] / textureY;
            float u2 = (this.uv[0] + this.uvSize[0]) / textureX;
            float v2 = (this.uv[1] + this.uvSize[1]) / textureY;
            return switch (this.rotation()) {
                case 90 -> new float[]{u, v2, u, v, u2, v, u2, v2};
                case 180 -> new float[]{u2, v2, u, v2, u, v, u2, v};
                case 270 -> new float[]{u2, v, u2, v2, u, v2, u, v};
                default -> new float[]{u, v, u2, v, u2, v2, u, v2};
            };
        }
    }

    private static class BoneBuilder {

        private final UnbakedBone bone;
        private final Map<String, BoneBuilder> children = Maps.newHashMap();

        private BoneBuilder(UnbakedBone bone) {
            this.bone = bone;
        }

        private BoneBuilder(UnbakedBone bone, BoneBuilder other) {
            this.bone = bone;
            this.children.putAll(other.children);
        }

        public void addChild(String name, BoneBuilder child) {
            this.children.put(name, child);
        }

        public Bone build(DeformationChange deformation, int textureX, int textureY) {
            return this.build(deformation, null, textureX, textureY);
        }

        private Bone build(DeformationChange deformation, Bone parent, int textureX, int textureY) {
            List<Bone> children = new ArrayList<>();
            Bone bone = new Bone(this.bone.name(), parent,
                    this.bone.pivot(), this.bone.rotation(),
                    children,
                    this.bone.unbakedCubes.stream().map(c -> c.bake(deformation, textureX, textureY, this.bone.mirror())).collect(Collectors.toList()));
            this.children.forEach((name, builder) -> children.add(builder.build(deformation, bone, textureX, textureY)));
            return bone;
        }
    }
}
