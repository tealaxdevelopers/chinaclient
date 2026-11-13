package grim.game;

public final class Block {
    private final Identifier id;

    public Block(String id) {
        this.id = Identifier.of(id);
    }

    public Identifier getId() {
        return id;
    }

    public String getPath() {
        return id.path();
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
