import com.universe.solarcrystal.RubyDungGLCompat;
import com.universe.solarcrystal.RubyDungGLCompat.MeshData;

public final class RubyDungGLCompatTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectIllegalState(Runnable action, String message) {
        boolean rejected = false;
        try { action.run(); } catch (IllegalStateException expected) { rejected = true; }
        check(rejected, message);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        boolean rejected = false;
        try { action.run(); } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, message);
    }

    public static void main(String[] args) {
        check(RubyDungGLCompat.selfTest().startsWith("PASS:"), "self test");

        RubyDungGLCompat compat = new RubyDungGLCompat();
        compat.begin(RubyDungGLCompat.GL_QUADS);
        compat.color4f(2.0f, 0.5f, -1.0f, 1.0f);
        compat.texCoord2f(0.25f, 0.75f);
        compat.vertex3f(0, 0, 0);
        compat.vertex3f(1, 0, 0);
        compat.vertex3f(1, 1, 0);
        compat.vertex3f(0, 1, 0);
        MeshData quad = compat.end();
        check(quad.getVertexCount() == 4 && quad.getTriangleCount() == 2, "quad counts");
        int[] quadIndices = quad.getIndices();
        int[] expectedQuad = {0, 1, 2, 0, 2, 3};
        for (int i = 0; i < expectedQuad.length; i++)
            check(quadIndices[i] == expectedQuad[i], "quad index order");
        float[] colors = quad.getColors();
        check(colors[0] == 1.0f && colors[1] == 0.5f && colors[2] == 0.0f,
                "color clamping and per-vertex capture");
        check(quad.getTexCoords()[0] == 0.25f && quad.getTexCoords()[1] == 0.75f,
                "texture coordinates captured");
        float[] mutable = quad.getPositions();
        mutable[0] = 99.0f;
        check(quad.getPositions()[0] == 0.0f, "mesh getters return defensive copies");

        RubyDungGLCompat triangles = new RubyDungGLCompat();
        triangles.begin(RubyDungGLCompat.GL_TRIANGLES);
        triangles.vertex3f(0, 0, 0);
        triangles.vertex3f(1, 0, 0);
        triangles.vertex3f(0, 1, 0);
        check(triangles.end().getTriangleCount() == 1, "triangle list");

        RubyDungGLCompat strip = new RubyDungGLCompat();
        strip.begin(RubyDungGLCompat.GL_TRIANGLE_STRIP);
        for (int i = 0; i < 4; i++) strip.vertex3f(i, 0, 0);
        int[] stripIndices = strip.end().getIndices();
        int[] expectedStrip = {0, 1, 2, 2, 1, 3};
        for (int i = 0; i < expectedStrip.length; i++)
            check(stripIndices[i] == expectedStrip[i], "strip winding order");

        RubyDungGLCompat fan = new RubyDungGLCompat();
        fan.begin(RubyDungGLCompat.GL_TRIANGLE_FAN);
        for (int i = 0; i < 4; i++) fan.vertex3f(i, 0, 0);
        int[] fanIndices = fan.end().getIndices();
        int[] expectedFan = {0, 1, 2, 0, 2, 3};
        for (int i = 0; i < expectedFan.length; i++)
            check(fanIndices[i] == expectedFan[i], "fan indices");

        expectIllegalState(() -> compat.vertex3f(0, 0, 0), "vertex outside begin rejected");
        expectIllegalState(() -> compat.end(), "end outside begin rejected");
        expectIllegalArgument(() -> compat.begin(0x0001), "unsupported primitive rejected");
        compat.begin(RubyDungGLCompat.GL_TRIANGLES);
        expectIllegalState(() -> compat.begin(RubyDungGLCompat.GL_TRIANGLES), "nested begin rejected");
        compat.vertex3f(0, 0, 0);
        compat.vertex3f(1, 0, 0);
        expectIllegalState(() -> compat.end(), "incomplete triangle rejected");
        expectIllegalArgument(() -> compat.color4f(Float.NaN, 0, 0, 1), "NaN color rejected");
        expectIllegalArgument(() -> compat.texCoord2f(Float.POSITIVE_INFINITY, 0),
                "infinite texture coordinate rejected");

        System.out.println("RubyDung GL compatibility tests passed.");
    }
}
