package grim.game;

 
public final class TargetManager {
    private static Entity current;

    private TargetManager() {
    }

    public static Entity current() {
        return current;
    }

    public static void setCurrent(Entity entity) {
        current = entity;
    }
}
