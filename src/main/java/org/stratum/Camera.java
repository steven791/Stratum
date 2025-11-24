package org.stratum;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Camera {
    private final Vector3f position;
    private final Vector3f rotation;
    private final Matrix4f viewMatrix;

    public Camera() {
        this(new Vector3f(0, 5, 0));
    }

    // --- Added this Constructor to fix the error in Window.java ---
    public Camera(Vector3f position) {
        this.position = position;
        this.rotation = new Vector3f(0, 0, 0);
        this.viewMatrix = new Matrix4f();
    }
    // -------------------------------------------------------------

    public void movePosition(float offsetX, float offsetY, float offsetZ) {
        position.x += offsetX;
        position.y += offsetY;
        position.z += offsetZ;
    }

    public void setPosition(float x, float y, float z) {
        position.x = x;
        position.y = y;
        position.z = z;
    }

    public void setRotation(float x, float y, float z) {
        rotation.x = x;
        rotation.y = y;
        rotation.z = z;
    }

    public void moveRotation(float offsetX, float offsetY, float offsetZ) {
        rotation.x += offsetX;
        rotation.y += offsetY;
        rotation.z += offsetZ;

        if (rotation.x > 89.0f)
            rotation.x = 89.0f;
        if (rotation.x < -89.0f)
            rotation.x = -89.0f;
    }

    public Matrix4f getViewMatrix() {
        viewMatrix.identity();
        viewMatrix.rotate((float) Math.toRadians(rotation.x), new Vector3f(1, 0, 0))
                .rotate((float) Math.toRadians(rotation.y), new Vector3f(0, 1, 0));
        viewMatrix.translate(-position.x, -position.y, -position.z);
        return viewMatrix;
    }

    public Vector3f getPosition() {
        return position;
    }

    public Vector3f getRotation() {
        return rotation;
    }

    public Vector3f getViewDirection() {
        Matrix4f view = getViewMatrix();
        Matrix4f invView = new Matrix4f(view).invert();
        Vector3f forward = new Vector3f(0, 0, -1);
        invView.transformDirection(forward);
        return forward.normalize();
    }
}