package io.github.flemmli97.tenshilib.client.model.baked;

public record Vertex(float x, float y, float z, float u, float v) {

    public Vertex(float x, float y, float z) {
        this(x, y, z, 0, 0);
    }

    public Vertex withUv(float u, float v) {
        return new Vertex(this.x, this.y, this.z, u, v);
    }
}
