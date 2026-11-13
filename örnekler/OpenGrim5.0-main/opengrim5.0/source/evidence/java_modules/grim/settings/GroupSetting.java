package grim.settings;

 
public class GroupSetting extends Setting {
    private boolean expanded = true;

    public GroupSetting(String label) {
        super(label);
    }

    public GroupSetting(Setting parent, String label) {
        super(parent, label);
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }
}
