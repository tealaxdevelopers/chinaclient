 










package grim.modules.client;

import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;

public final class Protect extends Module {
    
    private final GroupSetting textProtection = new GroupSetting("Text Protection");
    private final MultiKeybindSetting protect = new MultiKeybindSetting(this.textProtection, "Protect", "Name");
    private final TextSetting name = new TextSetting(this.textProtection, "Name", "Protected");
    private final TextSetting friendsName = new TextSetting(this.textProtection, "Friends Name", "Protected Friend");
    private final TextSetting serverName = new TextSetting(this.textProtection, "Server Name", "protected.gg");
    private final GroupSetting skinProtection = new GroupSetting("Skin Protection");
    private final MultiKeybindSetting skinProtectionProtect = new MultiKeybindSetting(this.skinProtection, "Protect", "Own Skin", "Other Players");
    private final ModeSetting ownSkinSource = new ModeSetting(this.skinProtection, "Own Skin Source", "Defaults", "Defaults", "Custom");
    private final ModeSetting ownDefaultSkin = new ModeSetting(this.skinProtection, "Own Default Skin", "Steve", "Steve", "Alex");
    private final TextSetting textureURL = new TextSetting(this.skinProtection, "Texture URL", "");
    private final ModeSetting otherSkinSource = new ModeSetting(this.skinProtection, "Other Skin Source", "Defaults", "Defaults", "Custom");
    private final ModeSetting otherPlayersSkin = new ModeSetting(this.skinProtection, "Other Players Skin", "Steve", "Steve", "Alex");
    private final TextSetting otherTextureURL = new TextSetting(this.skinProtection, "Other Texture URL", "");

    public Protect() {
        super("Protect", "Protects your name and skin in screenshots", Category.CLIENT);
        registerSettings(textProtection, protect, name, friendsName, serverName, skinProtection,
                skinProtectionProtect, ownSkinSource, ownDefaultSkin, textureURL, otherSkinSource,
                otherPlayersSkin, otherTextureURL);
    }

    public String getProtectedName(boolean friend) {
        if (!isEnabled() || !protect.isEnabled("Name")) {
            return null;
        }
        return friend ? friendsName.get() : name.get();
    }

    public String getProtectedServerName() {
        return isEnabled() && protect.isEnabled("Server") ? serverName.get() : null;
    }

    public boolean protectsOwnSkin() {
        return isEnabled() && skinProtectionProtect.isEnabled("Own Skin");
    }

    public boolean protectsOtherSkins() {
        return isEnabled() && skinProtectionProtect.isEnabled("Other Players");
    }

    public String getOwnSkinModel() {
        return ownSkinSource.is("Custom") ? textureURL.get() : ownDefaultSkin.get();
    }

    public String getOtherSkinModel() {
        return otherSkinSource.is("Custom") ? otherTextureURL.get() : otherPlayersSkin.get();
    }
}
