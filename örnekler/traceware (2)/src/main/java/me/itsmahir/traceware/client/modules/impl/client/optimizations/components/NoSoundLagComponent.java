package me.itsmahir.traceware.client.modules.impl.client.optimizations.components;

import com.google.common.collect.Sets;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.OptimizationsModule;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.Set;

public class NoSoundLagComponent extends OptimizationsComponent {

    public BooleanSetting armor;
    public BooleanSetting withers;
    public BooleanSetting ghasts;

    public static final Set<RegistryEntry<SoundEvent>> ARMOR_SOUNDS = Sets.newHashSet(SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, SoundEvents.ITEM_ARMOR_EQUIP_IRON, SoundEvents.ITEM_ARMOR_EQUIP_GOLD, SoundEvents.ITEM_ARMOR_EQUIP_CHAIN, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER);
    public static final Set<SoundEvent> WITHER_SOUNDS = Sets.newHashSet(SoundEvents.ENTITY_WITHER_AMBIENT, SoundEvents.ENTITY_WITHER_DEATH, SoundEvents.ENTITY_WITHER_BREAK_BLOCK, SoundEvents.ENTITY_WITHER_HURT, SoundEvents.ENTITY_WITHER_SPAWN, SoundEvents.ENTITY_WITHER_SHOOT);
    public Set<SoundEvent> GHAST_SOUNDS = Sets.newHashSet(SoundEvents.ENTITY_GHAST_AMBIENT, SoundEvents.ENTITY_GHAST_DEATH, SoundEvents.ENTITY_GHAST_HURT, SoundEvents.ENTITY_GHAST_SCREAM, SoundEvents.ENTITY_GHAST_SHOOT, SoundEvents.ENTITY_GHAST_WARN);

    public NoSoundLagComponent(OptimizationsModule module) {
        super(module, "NoSoundLag", "The category containing all settings related to NoSoundLag.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        armor = new BooleanSetting("NoSoundLag Armor", "Armor", "Prevents lagging caused by armor sounds.", vis, true);
        withers = new BooleanSetting("NoSoundLag Withers", "Withers", "Prevents lagging caused by wither sounds.", vis, true);
        ghasts = new BooleanSetting("NoSoundLag Ghasts", "Ghasts", "Prevents lagging caused by ghast sounds.", vis, true);

        module.addSetting(armor);
        module.addSetting(withers);
        module.addSetting(ghasts);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof PlaySoundS2CPacket packet) {
            if ((armor.getValue() && ARMOR_SOUNDS.contains(packet.getSound())) || (withers.getValue() && WITHER_SOUNDS.contains(packet.getSound().value())) || (ghasts.getValue() && GHAST_SOUNDS.contains(packet.getSound().value()))) {
                event.setCancelled(true);
            }
        }
    }
}