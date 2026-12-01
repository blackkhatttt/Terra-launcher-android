package com.universe.solarcrystal;

import java.util.ArrayList;
import java.util.List;

/**
 * CPU-side capture of a small, explicit subset of legacy OpenGL immediate mode.
 *
 * This class does not issue OpenGL calls. It converts glBegin/glColor/glTexCoord/
 * glVertex/glEnd-style state into triangle-list arrays that a later GLES renderer
 * can upload. It is deliberately independent of Android and OpenGL for testing.
 */
public final class RubyDungGLCompat {
    public static final int GL_TRIANGLES = 0x0004;
    public static final int GL_TRIANGLE_STRIP = 0x0005;
    public static final int GL_TRIANGLE_FAN = 0x0006;
    public static final int GL_QUADS = 0x0007;

    private boolean insideBegin;
    private int primitive;
    private float red = 1.0f;
    private float green = 1.0f;
    private float blue = 1.0f;
    private float alpha = 1.0f;
    private float u;
    private float v;
    private final List<Vertex> vertices = new ArrayList<Vertex>();
    private MeshData lastMesh;

    public void begin(int mode) {
        if (insideBegin) throw new IllegalStateException("glBegin cannot be nested.");
        if (mode != GL_TRIANGLES && mode != GL_TRIANGLE_STRIP
                && mode != GL_TRIANGLE_FAN && mode != GL_QUADS) {
            throw new IllegalArgumentException("Unsupported legacy primitive mode: " + mode);
        }
        primitive = mode;
        vertices.clear();
        insideBegin = true;
    }

    public void color4f(float r, float g, float b, float a) {
        red = clamp(r);
        green = clamp(g);
        blue = clamp(b);
        alpha = clamp(a);
    }

    public void texCoord2f(float textureU, float textureV) {
        requireFinite(textureU, "texture U");
        requireFinite(textureV, "texture V");
        u = textureU;
        v = textureV;
    }

    public void vertex3f(float x, float y, float z) {
        if (!insideBegin) throw new IllegalStateException("Vertex submitted outside glBegin/glEnd.");
        requireFinite(x, "vertex X");
        requireFinite(y, "vertex Y");
        requireFinite(z, "vertex Z");
        vertices.add(new Vertex(x, y, z, red, green, blue, alpha, u, v));
    }

    public MeshData end() {
        if (!insideBegin) throw new IllegalStateException("glEnd called without glBegin.");
        insideBegin = false;
        int count = vertices.size();
        int triangleCount;
        if (primitive == GL_TRIANGLES) {
            if (count % 3 != 0) throw new IllegalStateException("GL_TRIANGLES requires groups of 3 vertices.");
            triangleCount = count / 3;
        } else if (primitive == GL_QUADS) {
            if (count % 4 != 0) throw new IllegalStateException("GL_QUADS requires groups of 4 vertices.");
            triangleCount = (count / 4) * 2;
        } else {
            if (count < 3) throw new IllegalStateException("Triangle strips and fans require at least 3 vertices.");
            triangleCount = count - 2;
        }

        float[] positions = new float[count * 3];
        float[] colors = new float[count * 4];
        float[] texCoords = new float[count * 2];
        for (int i = 0; i < count; i++) {
            Vertex vertex = vertices.get(i);
            int p = i * 3;
            positions[p] = vertex.x;
            positions[p + 1] = vertex.y;
            positions[p + 2] = vertex.z;
            int c = i * 4;
            colors[c] = vertex.r;
            colors[c + 1] = vertex.g;
            colors[c + 2] = vertex.b;
            colors[c + 3] = vertex.a;
            int t = i * 2;
            texCoords[t] = vertex.u;
            texCoords[t + 1] = vertex.v;
        }

        int[] indices = new int[triangleCount * 3];
        int out = 0;
        if (primitive == GL_TRIANGLES) {
            for (int i = 0; i < count; i++) indices[out++] = i;
        } else if (primitive == GL_QUADS) {
            for (int i = 0; i < count; i += 4) {
                indices[out++] = i;
                indices[out++] = i + 1;
                indices[out++] = i + 2;
                indices[out++] = i;
                indices[out++] = i + 2;
                indices[out++] = i + 3;
            }
        } else if (primitive == GL_TRIANGLE_STRIP) {
            for (int i = 0; i < count - 2; i++) {
                if ((i & 1) == 0) {
                    indices[out++] = i;
                    indices[out++] = i + 1;
                } else {
                    indices[out++] = i + 1;
                    indices[out++] = i;
                }
                indices[out++] = i + 2;
            }
        } else {
            for (int i = 1; i < count - 1; i++) {
                indices[out++] = 0;
                indices[out++] = i;
                indices[out++] = i + 1;
            }
        }

        lastMesh = new MeshData(primitive, positions, colors, texCoords, indices);
        return lastMesh;
    }

    public boolean isInsideBegin() {
        return insideBegin;
    }

    public MeshData getLastMesh() {
        return lastMesh;
    }

    public static String selfTest() {
        RubyDungGLCompat compat = new RubyDungGLCompat();
        compat.begin(GL_QUADS);
        compat.color4f(1.0f, 0.5f, 0.25f, 1.0f);
        compat.texCoord2f(0.25f, 0.75f);
        compat.vertex3f(0, 0, 0);
        compat.vertex3f(1, 0, 0);
        compat.vertex3f(1, 1, 0);
        compat.vertex3f(0, 1, 0);
        MeshData mesh = compat.end();
        if (mesh.getVertexCount() != 4 || mesh.getTriangleCount() != 2
                || mesh.getIndices().length != 6) return "FAIL: quad triangulation";
        if (mesh.getColors()[1] != 0.5f || mesh.getTexCoords()[0] != 0.25f)
            return "FAIL: vertex attributes";
        return "PASS: legacy immediate-mode capture and quad triangulation.";
    }

    private static float clamp(float value) {
        requireFinite(value, "color");
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    private static void requireFinite(float value, String label) {
        if (Float.isNaN(value) || Float.isInfinite(value))
            throw new IllegalArgumentException(label + " must be finite.");
    }

    private static final class Vertex {
        final float x, y, z, r, g, b, a, u, v;

        Vertex(float x, float y, float z, float r, float g, float b,
                float a, float u, float v) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
            this.u = u;
            this.v = v;
        }
    }

    public static final class MeshData {
        private final int sourcePrimitive;
        private final float[] positions;
        private final float[] colors;
        private final float[] texCoords;
        private final int[] indices;

        private MeshData(int sourcePrimitive, float[] positions, float[] colors,
                float[] texCoords, int[] indices) {
            this.sourcePrimitive = sourcePrimitive;
            this.positions = positions;
            this.colors = colors;
            this.texCoords = texCoords;
            this.indices = indices;
        }

        public int getSourcePrimitive() { return sourcePrimitive; }
        public int getVertexCount() { return positions.length / 3; }
        public int getTriangleCount() { return indices.length / 3; }
        public float[] getPositions() { return positions.clone(); }
        public float[] getColors() { return colors.clone(); }
        public float[] getTexCoords() { return texCoords.clone(); }
        public int[] getIndices() { return indices.clone(); }
    }
}
