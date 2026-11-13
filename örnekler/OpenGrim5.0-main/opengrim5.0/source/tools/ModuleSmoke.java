import grim.event.BlockUpdateEvent;
import grim.event.ChatEvent;
import grim.event.PacketEvent;
import grim.event.SoundEvent;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.ClientPlayerEntity;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Module;
import grim.render.Vec3d;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

 
public final class ModuleSmoke {
    public static void main(String[] args) throws Exception {
        File root = new File(args.length > 0 ? args[0] : "all_modules/build/classes/grim/modules");
        List<String> names = new ArrayList<>();
        System.out.println("smoke root=" + root.getAbsolutePath() + " exists=" + root.isDirectory());
        collect(root, root, names);
        System.out.println("smoke classes=" + names.size() + " first=" + (names.isEmpty() ? "none" : names.get(0)));
        for (String name : names) {
            if (name.contains("AntiPacketKick") || name.contains("Category") || name.contains("KillAura")) {
                System.out.println("smoke name=" + name);
            }
        }
        MinecraftClient client = MinecraftClient.getInstance();
        World world = new World();
        ClientPlayerEntity self = new ClientPlayerEntity(1, "Smoke");
        self.setOnGround(true);
        world.getPlayers().add(self);
        client.setWorld(world);
        client.setPlayer(self);

        int loaded = 0;
        int failures = 0;
        for (String name : names) {
            Class<?> type = Class.forName(name);
            if (!Module.class.isAssignableFrom(type) || Modifier.isAbstract(type.getModifiers())) {
                continue;
            }
            try {
                Module module = (Module) type.getDeclaredConstructor().newInstance();
                module.setEnabled(true);
                module.onTick();
                module.onWorldLeave();
                module.onPacket(new PacketEvent(PacketEvent.Direction.INCOMING, new Object()));
                module.onChat(new ChatEvent("smoke test"));
                module.onSound(new SoundEvent(new Vec3d(0, 0, 0), "minecraft:smoke", 1, 1));
                module.onBlockUpdate(new BlockUpdateEvent(new BlockPos(0, 0, 0), new BlockState(Blocks.STONE)));
                module.onEntitySpawn(new Entity(2, "smoke"));
                module.onEntityRemove(new Entity(3, "smoke"));
                module.setEnabled(false);
                loaded++;
            } catch (Throwable failure) {
                failures++;
                System.out.println("FAIL " + name + " -> " + failure);
                failure.printStackTrace(System.out);
            }
        }
        System.out.println("SMOKE modules=" + loaded + " failures=" + failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static void collect(File base, File dir, List<String> names) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                collect(base, file, names);
            } else if (file.getName().endsWith(".class") && !file.getName().contains("$")) {
                String path = file.getAbsolutePath().substring(base.getAbsolutePath().length() + 1);
                path = path.substring(0, path.length() - 6).replace(File.separatorChar, '.');
                names.add("grim.modules." + path);
            }
        }
    }
}
