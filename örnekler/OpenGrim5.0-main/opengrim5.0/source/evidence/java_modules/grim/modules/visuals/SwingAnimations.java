 











package grim.modules.visuals;

import grim.event.*;
import grim.game.*;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.*;
import grim.settings.*;
import grim.util.*;

import java.awt.Color;
import java.util.*;

public final class SwingAnimations extends Module {
    
    private final ActionSetting editAnimation = new ActionSetting("Edit Animation"); 

    public SwingAnimations() {
        super("Swing Animations", "Changes the appearance of swing animations", Category.VISUALS);
        registerSettings(editAnimation);
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
    }

    @Override
    public void onTick() {
        super.onTick();
    }
}
