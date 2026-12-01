package dev.tealaxdev.china.client.utils;

import net.minecraft.client.KeyMapping;

public class SoftwareKeyMapping extends KeyMapping {
    private boolean down;

    public SoftwareKeyMapping() {
        super("cnclient-wrapper-keybind", 0,
           //#if MC_1_21_8
           CATEGORY_MISC
           //#else
           Category.MISC
           //#endif
        );

        ALL.remove("cnclient-wrapper-keybind");
    }

    @Override
    public boolean isDown() {
        return down;
    }

    @Override
    public void setDown(boolean down) {
        this.down = down;
    }

}
