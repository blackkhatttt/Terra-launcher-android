package com.universe.solarcrystal;

/**
 * CPU-side lifecycle state for an Android GLES surface.
 * Tracks EGL context generations and valid viewport dimensions without issuing GL calls.
 */
public final class RubyDungSurfaceLifecycle {
    private long contextGeneration;
    private int width;
    private int height;
    private boolean contextAvailable;
    private boolean hostResumed;

    public void onHostResume() { hostResumed = true; }
    public void onHostPause() { hostResumed = false; }

    /** Called whenever GLSurfaceView reports a newly-created EGL context. */
    public void onSurfaceCreated() {
        contextGeneration++;
        contextAvailable = true;
        width = 0;
        height = 0;
    }

    /** A zero-sized viewport is retained as unavailable rather than treated as drawable. */
    public void onSurfaceChanged(int surfaceWidth, int surfaceHeight) {
        width = Math.max(0, surfaceWidth);
        height = Math.max(0, surfaceHeight);
    }

    public boolean isReadyForRendering() {
        return hostResumed && contextAvailable && width > 0 && height > 0;
    }

    public long getContextGeneration() { return contextGeneration; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean hasContext() { return contextAvailable; }
    public boolean isHostResumed() { return hostResumed; }
}
