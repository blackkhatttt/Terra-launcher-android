package com.universe.solarcrystal;

/**
 * Thread-safe keyboard and mouse state using LWJGL 2 key/button identifiers.
 * This is an input compatibility foundation; it does not emulate LWJGL classes.
 */
public final class RubyDungInputState {
    public static final int KEY_ESCAPE = 1;
    public static final int KEY_W = 17;
    public static final int KEY_A = 30;
    public static final int KEY_S = 31;
    public static final int KEY_D = 32;
    public static final int KEY_SPACE = 57;
    public static final int KEY_LSHIFT = 42;
    public static final int KEY_RSHIFT = 54;

    private static final int KEY_COUNT = 256;
    private static final int MOUSE_BUTTON_COUNT = 8;
    private final boolean[] keys = new boolean[KEY_COUNT];
    private final boolean[] mouseButtons = new boolean[MOUSE_BUTTON_COUNT];
    private int mouseX, mouseY, mouseDeltaX, mouseDeltaY;
    private boolean mousePositionKnown;

    public synchronized void setKeyDown(int key, boolean down) {
        if (key >= 0 && key < keys.length) keys[key] = down;
    }

    public synchronized boolean isKeyDown(int key) {
        return key >= 0 && key < keys.length && keys[key];
    }

    public synchronized void setMouseButtonDown(int button, boolean down) {
        if (button >= 0 && button < mouseButtons.length) mouseButtons[button] = down;
    }

    public synchronized boolean isMouseButtonDown(int button) {
        return button >= 0 && button < mouseButtons.length && mouseButtons[button];
    }

    public synchronized void moveMouse(int x, int y) {
        if (mousePositionKnown) {
            mouseDeltaX += x - mouseX;
            mouseDeltaY += y - mouseY;
        } else {
            mousePositionKnown = true;
        }
        mouseX = x;
        mouseY = y;
    }

    public synchronized int mouseX() { return mouseX; }
    public synchronized int mouseY() { return mouseY; }

    public synchronized MouseDelta consumeMouseDelta() {
        MouseDelta result = new MouseDelta(mouseDeltaX, mouseDeltaY);
        mouseDeltaX = 0;
        mouseDeltaY = 0;
        return result;
    }

    public synchronized void reset() {
        for (int i = 0; i < keys.length; i++) keys[i] = false;
        for (int i = 0; i < mouseButtons.length; i++) mouseButtons[i] = false;
        mouseDeltaX = 0;
        mouseDeltaY = 0;
        mousePositionKnown = false;
    }

    public static final class MouseDelta {
        public final int x;
        public final int y;
        private MouseDelta(int x, int y) { this.x = x; this.y = y; }
    }

    public static String selfTest() {
        RubyDungInputState state = new RubyDungInputState();
        state.setKeyDown(KEY_W, true);
        state.setKeyDown(KEY_A, true);
        if (!state.isKeyDown(KEY_W) || !state.isKeyDown(KEY_A))
            return "FAIL: independent keyboard state";
        state.setKeyDown(KEY_W, false);
        if (state.isKeyDown(KEY_W) || !state.isKeyDown(KEY_A))
            return "FAIL: independent key release";
        state.setMouseButtonDown(0, true);
        state.setMouseButtonDown(1, true);
        state.setMouseButtonDown(0, false);
        if (state.isMouseButtonDown(0) || !state.isMouseButtonDown(1))
            return "FAIL: independent mouse buttons";
        state.moveMouse(100, 100);
        state.moveMouse(108, 93);
        MouseDelta delta = state.consumeMouseDelta();
        if (delta.x != 8 || delta.y != -7)
            return "FAIL: accumulated mouse movement";
        MouseDelta consumed = state.consumeMouseDelta();
        if (consumed.x != 0 || consumed.y != 0)
            return "FAIL: mouse delta consumption";
        state.setKeyDown(KEY_SPACE, true);
        state.setMouseButtonDown(2, true);
        state.reset();
        if (state.isKeyDown(KEY_SPACE) || state.isMouseButtonDown(2))
            return "FAIL: input reset";
        if (state.isKeyDown(-1) || state.isKeyDown(KEY_COUNT))
            return "FAIL: invalid key bounds";
        if (state.isMouseButtonDown(-1) || state.isMouseButtonDown(MOUSE_BUTTON_COUNT))
            return "FAIL: invalid mouse button bounds";
        return "PASS: keyboard state, independent buttons, mouse deltas, reset and bounds.";
    }
}