package dev.rime.mc;

/** Camera angles used while Freelook is active. Read by CameraMixin, written by EntityMixin and the module. */
public final class FreelookState {
    private static volatile boolean active;
    private static float yaw, pitch;

    private FreelookState() {}

    public static boolean active() { return active; }
    public static float yaw() { return yaw; }
    public static float pitch() { return pitch; }

    public static void enable(float startYaw, float startPitch) {
        yaw = startYaw;
        pitch = startPitch;
        active = true;
    }

    public static void disable() { active = false; }

    /** Same scale as vanilla mouse look (0.15 degrees per unit); pitch clamped to +-90. */
    public static void mouse(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90.0f, Math.min(90.0f, pitch + (float) dy * 0.15f));
    }
}
