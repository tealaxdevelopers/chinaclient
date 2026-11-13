package grim.settings;

 
public abstract class Setting {
    public final Setting parent;
    public final String label;

    protected Setting(String label) {
        this(null, label);
    }

    protected Setting(Setting parent, String label) {
        this.parent = parent;
        this.label = label;
    }

    public boolean isVisible() {
        return parent == null || !(parent instanceof GroupSetting group) || group.isExpanded();
    }
}
