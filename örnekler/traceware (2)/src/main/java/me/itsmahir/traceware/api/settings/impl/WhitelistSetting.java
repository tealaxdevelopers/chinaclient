package me.itsmahir.traceware.api.settings.impl;

import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.api.settings.Setting;
import me.itsmahir.traceware.api.utils.annotations.AllowedTypes;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class WhitelistSetting extends Setting {

    private final Type type;
    private final Set<Object> whitelist = new HashSet<>();

    public WhitelistSetting(String name, String description, Type type) {
        super(name, name, description, new Setting.Visibility());
        this.type = type;
    }

    public WhitelistSetting(String name, String tag, String description, Type type) {
        super(name, tag, description, new Setting.Visibility());
        this.type = type;
    }

    public WhitelistSetting(String name, String description, Setting.Visibility visibility, Type type) {
        super(name, name, description, visibility);
        this.type = type;
    }

    public WhitelistSetting(String name, String tag, String description, Setting.Visibility visibility, Type type) {
        super(name, tag, description, visibility);
        this.type = type;
    }

    @AllowedTypes({Item.class, Block.class, ParticleType.class, SoundEvent.class})
    public void add(Object object) {
        if (type == Type.SOUNDS) {
            whitelist.add(object.toString());
        } else {
            whitelist.add(object);
        }
    }

    @AllowedTypes({Item.class, Block.class, ParticleType.class, SoundEvent.class})
    public void remove(Object id) {
        if (type == Type.SOUNDS) {
            whitelist.remove(id.toString());
        } else {
            whitelist.remove(id);
        }
    }

    @AllowedTypes({Item.class, Block.class, ParticleType.class, SoundEvent.class})
    public boolean isWhitelistContains(Object object) {
        if (type == Type.SOUNDS) {
            return whitelist.contains(object.toString());
        }
        return whitelist.contains(object);
    }

    public List<String> getWhitelistIds() {
        return whitelist.stream().map(object -> {
            if (type == Type.SOUNDS || object instanceof String) {
                return object.toString();
            }
            if (object instanceof Item item) {
                return Registries.ITEM.getId(item).toString();
            }
            if (object instanceof Block block) {
                return Registries.BLOCK.getId(block).toString();
            }
            if (object instanceof ParticleType particleType) {
                return Registries.PARTICLE_TYPE.getId(particleType).toString();
            }
            return null;
        }).toList();
    }

    public void clear() {
        whitelist.clear();
    }

    public enum Type {
        ITEMS, BLOCKS, PARTICLES, SOUNDS
    }
}