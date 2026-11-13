 










package grim.modules.client;

import grim.event.PacketEvent;
import grim.modules.Category;
import grim.modules.Module;

import java.util.ArrayList;
import java.util.List;

public final class Transactions extends Module {
    private final List<Transaction> transactions = new ArrayList<>();

    public Transactions() {
        super("Transactions", "Displays transactions sent by the server", Category.CLIENT);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        transactions.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        transactions.clear();
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.getDirection() != PacketEvent.Direction.INCOMING) {
            return;
        }
        String packetName = event.getPacket().getClass().getSimpleName().toLowerCase();
        if (!packetName.contains("transaction") && !packetName.contains("confirm")) {
            return;
        }
        transactions.add(new Transaction(System.currentTimeMillis(), event.getPacket().toString()));
        if (transactions.size() > 64) {
            transactions.remove(0);
        }
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public record Transaction(long time, String description) {
    }
}
