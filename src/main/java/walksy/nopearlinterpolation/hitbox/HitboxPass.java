package walksy.nopearlinterpolation.hitbox;

public final class HitboxPass {

    private static int depth;

    private HitboxPass() {
    }

    public static boolean isActive() {
        return depth > 0;
    }

    public static void run(final Runnable action) {
        depth++;
        try {
            action.run();
        } finally {
            depth--;
        }
    }
}
