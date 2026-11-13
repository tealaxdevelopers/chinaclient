package grim.game;

public record Identifier(String namespace, String path) {
    public static Identifier of(String value) {
        int colon = value.indexOf(':');
        return colon < 0 ? new Identifier("minecraft", value) : new Identifier(value.substring(0, colon), value.substring(colon + 1));
    }

    @Override
    public String toString() {
        return namespace + ":" + path;
    }
}
