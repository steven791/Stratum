package org.stratum;

import org.joml.Vector3f;

public class AABB {
    public final Vector3f min;
    public final Vector3f max;

    public AABB(Vector3f min, Vector3f max) {
        this.min = min;
        this.max = max;
    }

    public boolean intersects(AABB other) {
        return (this.min.x < other.max.x && this.max.x > other.min.x) &&
                (this.min.y < other.max.y && this.max.y > other.min.y) &&
                (this.min.z < other.max.z && this.max.z > other.min.z);
    }

    public AABB offset(float x, float y, float z) {
        return new AABB(
                new Vector3f(min.x + x, min.y + y, min.z + z),
                new Vector3f(max.x + x, max.y + y, max.z + z));
    }
}
