package grim.game;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class FriendManager {
    private static final Set<UUID> FRIENDS = new HashSet<>();

    private FriendManager() {
    }

    public static boolean isFriend(PlayerEntity player) {
        return player.isFriend() || FRIENDS.contains(player.getUuid());
    }

    public static void add(PlayerEntity player) {
        FRIENDS.add(player.getUuid());
    }

    public static void remove(PlayerEntity player) {
        FRIENDS.remove(player.getUuid());
    }
}
