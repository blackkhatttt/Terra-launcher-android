package com.universe.solarcrystal;

import java.nio.ByteBuffer;

/**
 * Converts Android/Java ARGB pixels into the tightly packed RGBA byte layout
 * expected by glTexImage2D(GL_RGBA, GL_UNSIGNED_BYTE).
 *
 * Bitmap decoding remains the caller's responsibility. This class is pure Java
 * so its byte layout can be tested on the host JVM before Android integration.
 */
public final class RubyDungTextureBridge {
    private RubyDungTextureBridge() {}

    public static ByteBuffer argbToRgba(int[] argb, int width, int height) {
        if (argb == null) throw new IllegalArgumentException("Pixel array is null.");
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Texture dimensions must be positive.");
        long expected = (long) width * (long) height;
        if (expected > Integer.MAX_VALUE || argb.length != (int) expected) {
            throw new IllegalArgumentException("Pixel count does not match texture dimensions.");
        }

        ByteBuffer rgba = ByteBuffer.allocateDirect((int) expected * 4);
        for (int pixel : argb) {
            rgba.put((byte) ((pixel >>> 16) & 0xff));
            rgba.put((byte) ((pixel >>> 8) & 0xff));
            rgba.put((byte) (pixel & 0xff));
            rgba.put((byte) ((pixel >>> 24) & 0xff));
        }
        rgba.flip();
        return rgba;
    }

    public static String selfTest() {
        ByteBuffer one = argbToRgba(new int[] { 0x80402010 }, 1, 1);
        if (!one.isDirect() || one.remaining() != 4) return "FAIL: direct RGBA buffer layout";
        if ((one.get() & 255) != 0x40 || (one.get() & 255) != 0x20
                || (one.get() & 255) != 0x10 || (one.get() & 255) != 0x80)
            return "FAIL: ARGB to RGBA channel order";
        ByteBuffer two = argbToRgba(new int[] { 0xffff0000, 0xff00ff00 }, 2, 1);
        if (two.remaining() != 8 || (two.get(0) & 255) != 255
                || (two.get(1) & 255) != 0 || (two.get(4) & 255) != 0
                || (two.get(5) & 255) != 255)
            return "FAIL: multi-pixel ordering";
        try {
            argbToRgba(new int[] { 0 }, 2, 1);
            return "FAIL: dimension mismatch accepted";
        } catch (IllegalArgumentException expected) {
            // Expected validation path.
        }
        return "PASS: direct RGBA buffer, channel order, alpha, pixel order and dimensions.";
    }
}
