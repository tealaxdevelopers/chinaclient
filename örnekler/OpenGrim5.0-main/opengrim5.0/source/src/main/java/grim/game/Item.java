package grim.game;

public final class Item {
    private final Identifier id;

    public Item(String id) {
        this.id = Identifier.of(id);
    }

    public Identifier getId() {
        return id;
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
