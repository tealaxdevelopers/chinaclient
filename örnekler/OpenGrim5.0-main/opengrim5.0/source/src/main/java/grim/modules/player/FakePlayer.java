 












package grim.modules.player;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.TextSetting;
import grim.util.Timer;

import java.util.List;

public final class FakePlayer extends Module {
    
    private final BoolSetting copyInventory = new BoolSetting("Copy Inventory", false);
    private final TextSetting name = new TextSetting("Name", "");

    private final Timer spawnTimer = new Timer();
    private PlayerEntity fake;
    private int fakeId = 1;

    public FakePlayer() {
        super("Fake Player", "Spawns a simulated player entity", Category.PLAYER);
        registerSettings(copyInventory, name);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        spawnTimer.reset();
        spawnFake();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        removeFake();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        removeFake();
        spawnTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            removeFake();
            return;
        }
        if (fake == null) {
            if (spawnTimer.hasElapsed(1000L)) {
                spawnFake();
            }
            return;
        }
        if (!world.getEntities().contains(fake)) {
            fake = null;
            return;
        }
        String wantedName = configuredName(player);
        if (!wantedName.equals(fake.getName())) {
            fake.setName(wantedName);
        }
        Vec3d offset = player.getPos().add(1.5, 0.0, 0.0);
        if (fake.getPos().squaredDistanceTo(player.getPos()) > 48.0 * 48.0) {
            fake.setPos(offset);
            updateBox(fake);
        }
        fake.setYaw(player.getYaw() + 180.0f);
        fake.setPitch(0.0f);
        fake.setOnGround(true);
    }

    private void spawnFake() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        removeFake();
        fakeId = nextEntityId(world);
        fake = new PlayerEntity(fakeId, configuredName(player));
        fake.setAlive(true);
        fake.setHealth(20.0f);
        fake.setMaxHealth(20.0f);
        fake.setPos(player.getPos().add(1.5, 0.0, 0.0));
        fake.setYaw(player.getYaw() + 180.0f);
        fake.setPitch(0.0f);
        fake.setOnGround(true);
        updateBox(fake);
        if (copyInventory.get()) {
            copyInventory(player, fake);
        }
        world.getEntities().add(fake);
        world.getPlayers().add(fake);
        spawnTimer.reset();
    }

    private void copyInventory(PlayerEntity from, PlayerEntity to) {
        PlayerInventory source = from.getInventory();
        PlayerInventory destination = to.getInventory();
        List<ItemStack> slots = source.getMain();
        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i);
            if (stack != null && !stack.isEmpty()) {
                destination.setStack(i, stack);
            }
        }
        destination.setSelectedSlot(source.getSelectedSlot());
        ItemStack[] armor = from.getArmorItems();
        ItemStack[] fakeArmor = to.getArmorItems();
        if (armor != null && fakeArmor != null) {
            for (int i = 0; i < Math.min(armor.length, fakeArmor.length); i++) {
                fakeArmor[i] = armor[i] == null ? ItemStack.EMPTY : armor[i];
            }
        }
        to.setMainHandStack(from.getMainHandStack());
        to.setOffHandStack(from.getOffHandStack());
    }

    private void removeFake() {
        if (fake == null) {
            return;
        }
        World world = MinecraftClient.getInstance().getWorld();
        if (world != null) {
            world.getEntities().remove(fake);
            world.getPlayers().remove(fake);
        }
        fake.setAlive(false);
        fake = null;
    }

    private void updateBox(PlayerEntity entity) {
        Vec3d pos = entity.getPos();
        entity.setBox(new Box(pos.x - 0.3, pos.y, pos.z - 0.3,
                pos.x + 0.3, pos.y + 1.8, pos.z + 0.3));
    }

    private String configuredName(PlayerEntity player) {
        String value = name.get() == null ? "" : name.get().trim();
        return value.isEmpty() ? player.getName() + "_fake" : value;
    }

    private int nextEntityId(World world) {
        int max = 0;
        for (grim.game.Entity entity : world.getEntities()) {
            if (entity != null) {
                max = Math.max(max, entity.getId());
            }
        }
        return max + 1;
    }
}
