package org.stratum;

import org.joml.Vector2f;
import org.joml.Vector4f;

public class MenuButton {
    private final String text;
    // Removed 'final' so these can be updated
    private Vector2f position;
    private Vector2f size;
    private boolean hovered;

    public MenuButton(String text, float x, float y, float width, float height) {
        this.text = text;
        this.position = new Vector2f(x, y);
        this.size = new Vector2f(width, height);
        this.hovered = false;
    }

    // --- Added these Setters to fix the error in Window.java ---
    public void setPosition(float x, float y) {
        this.position.set(x, y);
    }

    public void setSize(float width, float height) {
        this.size.set(width, height);
    }
    // -----------------------------------------------------------

    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= position.x && mouseX <= position.x + size.x &&
                mouseY >= position.y && mouseY <= position.y + size.y;
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    public boolean isHovered() {
        return hovered;
    }

    public String getText() {
        return text;
    }

    public Vector2f getPosition() {
        return position;
    }

    public Vector2f getSize() {
        return size;
    }

    public Vector4f getColor() {
        return hovered ? new Vector4f(0.8f, 0.8f, 0.8f, 0.9f) : new Vector4f(0.3f, 0.3f, 0.3f, 0.8f);
    }

    public Vector4f getTextColor() {
        return hovered ? new Vector4f(1, 1, 0, 1) : new Vector4f(1, 1, 1, 1);
    }
}