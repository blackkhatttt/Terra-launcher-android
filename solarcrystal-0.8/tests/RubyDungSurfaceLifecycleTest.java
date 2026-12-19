import com.universe.solarcrystal.RubyDungSurfaceLifecycle;

public final class RubyDungSurfaceLifecycleTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        RubyDungSurfaceLifecycle state = new RubyDungSurfaceLifecycle();
        check(!state.isReadyForRendering(), "initial state must not render");
        state.onHostResume();
        check(!state.isReadyForRendering(), "resume without EGL context must not render");
        state.onSurfaceCreated();
        check(state.getContextGeneration() == 1L, "first context generation");
        check(!state.isReadyForRendering(), "context without viewport must not render");
        state.onSurfaceChanged(1080, 1920);
        check(state.isReadyForRendering(), "resumed context with viewport is ready");
        check(state.getWidth() == 1080 && state.getHeight() == 1920, "viewport dimensions");
        state.onHostPause();
        check(!state.isReadyForRendering(), "paused host must stop rendering");
        state.onHostResume();
        check(state.isReadyForRendering(), "resume restores rendering when context remains valid");
        state.onSurfaceChanged(0, 0);
        check(!state.isReadyForRendering(), "zero viewport must not render");
        state.onSurfaceCreated();
        check(state.getContextGeneration() == 2L, "recreated context increments generation");
        check(state.getWidth() == 0 && state.getHeight() == 0, "new context requires new viewport");
        state.onSurfaceChanged(720, 1280);
        check(state.isReadyForRendering(), "new context and viewport become ready");
        System.out.println("RubyDung surface lifecycle tests passed.");
    }
}
