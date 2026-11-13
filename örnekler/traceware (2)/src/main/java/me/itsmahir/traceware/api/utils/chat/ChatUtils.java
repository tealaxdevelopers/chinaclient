package me.itsmahir.traceware.api.utils.chat;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;
import me.itsmahir.traceware.api.utils.text.FormattingUtils;
import net.minecraft.util.StringIdentifiable;

public class ChatUtils {

    public static StringIdentifiable getPrimary() {
        return FormattingUtils.getFormatting(TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getCommandsComponent().primaryMessageColor.getValue());
    }

    public static StringIdentifiable getSecondary() {
        return FormattingUtils.getFormatting(TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getCommandsComponent().secondaryMessageColor.getValue());
    }
}