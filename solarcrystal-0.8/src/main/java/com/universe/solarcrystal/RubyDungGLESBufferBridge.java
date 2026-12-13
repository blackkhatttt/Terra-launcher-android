package com.universe.solarcrystal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/**
 * Converts captured legacy GL mesh arrays into direct native-order buffers
 * suitable for GLES buffer upload. This class does not call GLES or require a GL context.
 */
public final class RubyDungGLESBufferBridge {
    private RubyDungGLESBufferBridge() { }

    public static UploadData fromMesh(RubyDungGLCompat.MeshData mesh) {
        if (mesh == null) throw new IllegalArgumentException("Mesh must not be null.");
        return fromArrays(mesh.getPositions(), null, mesh.getColors(),
                mesh.getTexCoords(), mesh.getIndices());
    }

    public static UploadData fromVoxelMesh(RubyDungVoxelMeshData mesh) {
        if (mesh == null) throw new IllegalArgumentException("Voxel mesh must not be null.");
        short[] source = mesh.indices();
        int[] indices = new int[source.length];
        for (int i = 0; i < source.length; i++) indices[i] = source[i] & 0xffff;
        return fromArrays(mesh.positions(), mesh.normals(), mesh.colors(),
                new float[mesh.vertexCount() * 2], indices);
    }

    public static UploadData fromArrays(float[] positions, float[] colors,
            float[] texCoords, int[] indices) {
        return fromArrays(positions, null, colors, texCoords, indices);
    }

    private static UploadData fromArrays(float[] positions, float[] normals,
            float[] colors, float[] texCoords, int[] indices) {
        if (positions == null || colors == null || texCoords == null || indices == null)
            throw new IllegalArgumentException("Mesh arrays must not be null.");
        if (positions.length == 0 || positions.length % 3 != 0)
            throw new IllegalArgumentException("Positions must contain complete XYZ vertices.");
        int vertexCount = positions.length / 3;
        if (normals != null && normals.length != vertexCount * 3)
            throw new IllegalArgumentException("Normal array must contain XYZ for every vertex.");
        if (colors.length != vertexCount * 4)
            throw new IllegalArgumentException("Color array must contain RGBA for every vertex.");
        if (texCoords.length != vertexCount * 2)
            throw new IllegalArgumentException("UV array must contain two values per vertex.");
        if (indices.length == 0 || indices.length % 3 != 0)
            throw new IllegalArgumentException("Indices must contain complete triangles.");
        if (vertexCount > 65536)
            throw new IllegalArgumentException("Mesh exceeds 16-bit GLES index capacity.");

        for (float value : positions) requireFinite(value, "position");
        if (normals != null)
            for (float value : normals) requireFinite(value, "normal");
        for (float value : colors) requireFinite(value, "color");
        for (float value : texCoords) requireFinite(value, "texture coordinate");
        for (int index : indices) {
            if (index < 0 || index >= vertexCount || index > 65535)
                throw new IllegalArgumentException("Mesh index is outside the vertex range.");
        }

        FloatBuffer positionBuffer = directFloats(positions);
        FloatBuffer normalBuffer = normals == null ? null : directFloats(normals);
        FloatBuffer colorBuffer = directFloats(colors);
        FloatBuffer uvBuffer = directFloats(texCoords);
        ShortBuffer indexBuffer = directShorts(indices);
        return new UploadData(vertexCount, indices.length, positionBuffer,
                normalBuffer, colorBuffer, uvBuffer, indexBuffer);
    }

    private static FloatBuffer directFloats(float[] values) {
        ByteBuffer bytes = ByteBuffer.allocateDirect(values.length * 4)
                .order(ByteOrder.nativeOrder());
        FloatBuffer buffer = bytes.asFloatBuffer();
        buffer.put(values);
        buffer.position(0);
        return buffer;
    }

    private static ShortBuffer directShorts(int[] values) {
        ByteBuffer bytes = ByteBuffer.allocateDirect(values.length * 2)
                .order(ByteOrder.nativeOrder());
        ShortBuffer buffer = bytes.asShortBuffer();
        for (int value : values) buffer.put((short) value);
        buffer.position(0);
        return buffer;
    }

    private static void requireFinite(float value, String label) {
        if (Float.isNaN(value) || Float.isInfinite(value))
            throw new IllegalArgumentException(label + " must be finite.");
    }

    public static final class UploadData {
        private final int vertexCount;
        private final int indexCount;
        private final FloatBuffer positions;
        private final FloatBuffer normals;
        private final FloatBuffer colors;
        private final FloatBuffer texCoords;
        private final ShortBuffer indices;

        private UploadData(int vertexCount, int indexCount, FloatBuffer positions,
                FloatBuffer normals, FloatBuffer colors, FloatBuffer texCoords, ShortBuffer indices) {
            this.vertexCount = vertexCount;
            this.indexCount = indexCount;
            this.positions = positions;
            this.normals = normals;
            this.colors = colors;
            this.texCoords = texCoords;
            this.indices = indices;
        }

        public int getVertexCount() { return vertexCount; }
        public int getIndexCount() { return indexCount; }
        public int getTriangleCount() { return indexCount / 3; }
        public FloatBuffer getPositions() { return positions.asReadOnlyBuffer(); }
        public boolean hasNormals() { return normals != null; }
        public FloatBuffer getNormals() { return normals == null ? null : normals.asReadOnlyBuffer(); }
        public FloatBuffer getColors() { return colors.asReadOnlyBuffer(); }
        public FloatBuffer getTexCoords() { return texCoords.asReadOnlyBuffer(); }
        public ShortBuffer getIndices() { return indices.asReadOnlyBuffer(); }
        public int getPositionBytes() { return positions.capacity() * 4; }
        public int getNormalBytes() { return normals == null ? 0 : normals.capacity() * 4; }
        public int getColorBytes() { return colors.capacity() * 4; }
        public int getTexCoordBytes() { return texCoords.capacity() * 4; }
        public int getIndexBytes() { return indices.capacity() * 2; }
    }
}
