import com.universe.solarcrystal.RubyDungInputState;

public final class RubyDungInputStateTest {
    public static void main(String[] args) {
        String result = RubyDungInputState.selfTest();
        if (!result.startsWith("PASS:")) throw new AssertionError(result);
        System.out.println(result);
    }
}