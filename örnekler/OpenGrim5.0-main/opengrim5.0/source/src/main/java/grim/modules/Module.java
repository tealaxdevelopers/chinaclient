package grim.modules;

import grim.event.BlockUpdateEvent;
import grim.event.ChatEvent;
import grim.event.PacketEvent;
import grim.event.SoundEvent;
import grim.game.Entity;
import grim.game.ItemStack;
import grim.game.PlayerEntity;
import grim.render.RenderContext;
import grim.settings.Setting;

import java.util.ArrayList;
import java.util.List;

 
public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    protected boolean enabled;
    private final List<Setting> settings = new ArrayList<>();

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected final void registerSettings(Setting... settings) {
        for (Setting setting : settings) {
            this.settings.add(setting);
        }
    }

    public final List<Setting> getSettings() {
        return settings;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onWorldLeave() {
    }

    public void onTick() {
    }

     
    public void onRender(RenderContext context, float tickDelta) {
    }

     
    public void onSound(SoundEvent event) {
    }

     
    public void onBlockUpdate(BlockUpdateEvent event) {
    }

     
    public void onEntitySpawn(Entity entity) {
    }

     
    public void onEntityRemove(Entity entity) {
    }

     
    public void onEntityDeath(grim.game.LivingEntity entity) {
    }

     
    public void onPlayerJoin(PlayerEntity player) {
    }

     
    public void onPlayerLeave(PlayerEntity player) {
    }

     
    public void onPacket(PacketEvent event) {
    }

     
    public void onChat(ChatEvent event) {
    }

     
    public void onAttack(Entity entity) {
    }

     
    public void onUseItem(ItemStack stack) {
    }

     
    public void onBlockBreak(grim.game.BlockPos pos) {
    }

     
    public void onBlockPlace(grim.game.BlockPos pos) {
    }

     
    public void onKey(int key, boolean pressed) {
    }

     
    public void onMouse(int button, boolean pressed) {
    }

     
    public void onRender2D(RenderContext context) {
    }

     
    public void onHudRender(RenderContext context) {
    }
}
