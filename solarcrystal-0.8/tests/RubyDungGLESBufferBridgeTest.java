import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import com.universe.solarcrystal.RubyDungGLCompat;
import com.universe.solarcrystal.RubyDungGLESBufferBridge;
import com.universe.solarcrystal.RubyDungGLESBufferBridge.UploadData;

public final class RubyDungGLESBufferBridgeTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectInvalid(Runnable action, String message) {
        boolean rejected = false;
        try { action.run(); } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, message);
    }

    public static void main(String[] args) {
        RubyDungGLCompat compat = new RubyDungGLCompat();
        compat.begin(RubyDungGLCompat.GL_QUADS);
        compat.color4f(0.2f, 0.4f, 0.6f, 1.0f);
        compat.texCoord2f(0.25f, 0.75f);
        compat.vertex3f(-1, -1, 0);
        compat.vertex3f(1, -1, 0);
        compat.vertex3f(1, 1, 0);
        compat.vertex3f(-1, 1, 0);

        UploadData data = RubyDungGLESBufferBridge.fromMesh(compat.end());
        check(data.getVertexCount() == 4, "vertex count");
        check(data.getIndexCount() == 6 && data.getTriangleCount() == 2, "index count");
        check(data.getPositionBytes() == 48, "position byte size");
        check(data.getColorBytes() == 64, "color byte size");
        check(data.getTexCoordBytes() == 32, "UV byte size");
        check(data.getIndexBytes() == 12, "index byte size");

        FloatBuffer positions = data.getPositions();
        FloatBuffer colors = data.getColors();
        FloatBuffer uv = data.getTexCoords();
        ShortBuffer indices = data.getIndices();
        check(positions.isDirect() && colors.isDirect() && uv.isDirect()
                && indices.isDirect(), "all upload buffers must be direct");
        check(positions.order().equals(ByteOrder.nativeOrder()), "position native byte order");
        check(positions.remaining() == 12 && colors.remaining() == 16
                && uv.remaining() == 8 && indices.remaining() == 6, "buffer remaining sizes");
        check(positions.get(0) == -1.0f && positions.get(3) == 1.0f, "position contents");
        check(Math.abs(colors.get(0) - 0.2f) < 0.00001f, "color contents");
        check(uv.get(0) == 0.25f && uv.get(1) == 0.75f, "UV contents");
        int[] expected = {0, 1, 2, 0, 2, 3};
        for (int i = 0; i < expected.length; i++)
            check((indices.get(i) & 0xffff) == expected[i], "unsigned short index values");
        check(data.getPositions().position() == 0, "each getter returns fresh position");

        expectInvalid(() -> RubyDungGLESBufferBridge.fromArrays(
                new float[] {0, 1}, new float[] {1, 1, 1, 1},
                new float[] {0, 0}, new int[] {0, 0, 0}), "incomplete XYZ rejected");
        expectInvalid(() -> RubyDungGLESBufferBridge.fromArrays(
                new float[] {0, 0, 0}, new float[] {1, 1, 1},
                new float[] {0, 0}, new int[] {0, 0, 0}), "incorrect color count rejected");
        expectInvalid(() -> RubyDungGLESBufferBridge.fromArrays(
                new float[] {0, 0, 0}, new float[] {1, 1, 1, 1},
                new float[] {0, 0}, new int[] {0, 1, 0}), "out of range index rejected");
        expectInvalid(() -> RubyDungGLESBufferBridge.fromArrays(
                new float[] {Float.NaN, 0, 0}, new float[] {1, 1, 1, 1},
                new float[] {0, 0}, new int[] {0, 0, 0}), "non-finite vertex rejected");
        expectInvalid(() -> RubyDungGLESBufferBridge.fromArrays(
                new float[] {0, 0, 0}, new float[] {1, 1, 1, 1},
                new float[] {0, 0}, new int[] {0, 0}), "incomplete triangle indices rejected");

        System.out.println("RubyDung GLES buffer bridge tests passed.");
    }
}
