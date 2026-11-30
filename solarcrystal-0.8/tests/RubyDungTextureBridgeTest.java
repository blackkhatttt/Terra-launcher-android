import com.universe.solarcrystal.RubyDungTextureBridge;
import java.nio.ByteBuffer;

public final class RubyDungTextureBridgeTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        check(RubyDungTextureBridge.selfTest().startsWith("PASS:"), "self test");
        ByteBuffer pixels = RubyDungTextureBridge.argbToRgba(
            new int[] { 0x11223344, 0xaabbccdd }, 2, 1);
        check(pixels.isDirect(), "must use direct memory");
        check(pixels.position() == 0 && pixels.remaining() == 8, "buffer bounds");
        int[] expected = {0x22,0x33,0x44,0x11,0xbb,0xcc,0xdd,0xaa};
        for (int value : expected) check((pixels.get() & 255) == value, "RGBA channel sequence");
        boolean rejected = false;
        try { RubyDungTextureBridge.argbToRgba(new int[0], 1, 1); }
        catch (IllegalArgumentException expectedException) { rejected = true; }
        check(rejected, "invalid pixel count must be rejected");
        System.out.println("RubyDung texture bridge tests passed.");
    }
}
