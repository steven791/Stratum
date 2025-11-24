package org.stratum;

import org.joml.Vector3f;

public class DroppedItem {
    public Vector3f position;
    public Vector3f velocity;
    public byte blockId;
    public float scale;
    public float age; // For bobbing animation
    public boolean onGround;
    public boolean isDead; // Marked for removal (e.g. after merging)
    public int count; // For grouping/stacking

    public DroppedItem(Vector3f position, Vector3f velocity, byte blockId) {
        this.position = position;
        this.velocity = velocity;
        this.blockId = blockId;
        this.scale = 0.25f; // Mini block size
        this.age = 0;
        this.onGround = false;
        this.isDead = false;
        this.count = 1;
    }

    public void update(float dt) {
        age += dt;
    }
}