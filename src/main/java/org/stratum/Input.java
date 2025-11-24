package org.stratum;

import static org.lwjgl.glfw.GLFW.*;

public class Input {
    private static boolean[] keys = new boolean[GLFW_KEY_LAST];
    private static boolean[] keysPressed = new boolean[GLFW_KEY_LAST];
    private static double lastMouseX, lastMouseY;
    private static double mouseDeltaX, mouseDeltaY;
    private static double scrollY;
    private static boolean firstMouse = true;
    private static boolean[] mouseButtons = new boolean[GLFW_MOUSE_BUTTON_LAST];
    private static boolean[] mouseButtonsPressed = new boolean[GLFW_MOUSE_BUTTON_LAST];

    // --- Added this method to fix the error in Window.java ---
    public static void init(long window) {
        glfwSetKeyCallback(window, Input::keyCallback);
        glfwSetMouseButtonCallback(window, Input::mouseButtonCallback);
        glfwSetCursorPosCallback(window, Input::cursorPosCallback);
        glfwSetScrollCallback(window, Input::scrollCallback);
    }
    // --------------------------------------------------------

    public static void update() {
        mouseDeltaX = 0;
        mouseDeltaY = 0;
        scrollY = 0;

        for (int i = 0; i < mouseButtonsPressed.length; i++)
            mouseButtonsPressed[i] = false;
        for (int i = 0; i < keysPressed.length; i++)
            keysPressed[i] = false;
    }

    public static void keyCallback(long window, int key, int scancode, int action, int mods) {
        if (key >= 0 && key < keys.length) {
            boolean wasDown = keys[key];
            keys[key] = action != GLFW_RELEASE;
            if (action == GLFW_PRESS && !wasDown) {
                keysPressed[key] = true;
            }
        }
    }

    public static void mouseButtonCallback(long window, int button, int action, int mods) {
        if (button >= 0 && button < mouseButtons.length) {
            boolean wasPressed = mouseButtons[button];
            mouseButtons[button] = action != GLFW_RELEASE;
            if (mouseButtons[button] && !wasPressed) {
                mouseButtonsPressed[button] = true;
            }
        }
    }

    public static void cursorPosCallback(long window, double xpos, double ypos) {
        if (firstMouse) {
            lastMouseX = xpos;
            lastMouseY = ypos;
            firstMouse = false;
        }
        mouseDeltaX = xpos - lastMouseX;
        mouseDeltaY = lastMouseY - ypos;
        lastMouseX = xpos;
        lastMouseY = ypos;
    }

    public static void scrollCallback(long window, double xoffset, double yoffset) {
        scrollY = yoffset;
    }

    public static boolean isKeyDown(int key) {
        return key >= 0 && key < keys.length && keys[key];
    }

    public static boolean isKeyPressed(int key) {
        return key >= 0 && key < keys.length && keysPressed[key];
    }

    public static boolean isMouseButtonPressed(int button) {
        return button >= 0 && button < mouseButtonsPressed.length && mouseButtonsPressed[button];
    }

    public static double getMouseDeltaX() {
        return mouseDeltaX;
    }

    public static double getMouseDeltaY() {
        return mouseDeltaY;
    }

    public static double getScrollY() {
        return scrollY;
    }
}