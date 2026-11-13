 

















package grim.mixins;

import a.Dr;
import grim.mixin.Mixin;
import grim.modules.client.Transactions;
import net.minecraft.Optionull;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;

@Mixin(target = "net.minecraft.client.gui.components.ChatComponent")
public abstract class ChatComponentMixin {
    
    
    private void logChatMessage(GuiMessage guiMessage) {
        CancellableEvent event = new CancellableEvent(true);
        Transactions xi2 = (Transactions)GrimBridge.H(Transactions.class);
        if (xi2 != null && xi2.L()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        String string = guiMessage.content().getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n");
        String string2 = (String)Optionull.map((Object)guiMessage.tag(), GuiMessageTag::logTag);
        if (string2 != null) {
            LOGGER.info("[{}] [CHAT] {}", (Object)string2, (Object)string);
        } else {
            LOGGER.info("[CHAT] {}", (Object)string);
        }
    }

    
    public void addPlayerMessage(Component component, MessageSignature messageSignature, GuiMessageTag guiMessageTag) {
        CancellableEvent event = new CancellableEvent(true);
        Dr.J((Component)component);
        if (event.isCancelled()) {
            return;
        }
        this.addMessage(component, messageSignature, GuiMessageSource.PLAYER, guiMessageTag);
    }

}
