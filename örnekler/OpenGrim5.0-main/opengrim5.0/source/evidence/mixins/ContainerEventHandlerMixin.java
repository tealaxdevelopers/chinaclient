 

















package grim.mixins;

import a.C0B;
import a.G6;
import a.J3;
import a.Ja;
import a.Je;
import a.aW;
import a.nW;
import grim.mixin.Mixin;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;

@Mixin(target = "net.minecraft.client.gui.components.events.ContainerEventHandler")
public abstract class ContainerEventHandlerMixin {
    
    
    default public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        CancellableEvent event = new CancellableEvent(true);
        if (this instanceof ChatScreen) {
            C0B c0B = G6.f((double)1.0);
            Ja ja = new Ja((double)c0B.nk(), (double)c0B.nL(), aW.s((int)mouseButtonEvent.button()));
            ja.R();
            if (ja.w()) {
                event.setReturnValue((Object)true);
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (mouseButtonEvent.button() == 0 && this.isDragging()) {
            this.setDragging(false);
            if (this.getFocused() != null) {
                return this.getFocused().mouseReleased(mouseButtonEvent);
            }
        }
        return false;
    }

    
    default public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        CancellableEvent event = new CancellableEvent(true);
        ContainerEventHandler containerEventHandler = this;
        if (containerEventHandler instanceof ChatScreen) {
            ChatScreen chatScreen = (ChatScreen)((Object)containerEventHandler);
            containerEventHandler = G6.f((double)1.0);
            nW nW2 = G6.L();
            double d3 = chatScreen.width == 0 ? 0.0 : d * (double)nW2.sY() / (double)chatScreen.width;
            double d4 = chatScreen.height == 0 ? 0.0 : d2 * (double)nW2.s8() / (double)chatScreen.height;
            J3 j3 = new J3((double)containerEventHandler.nk(), (double)containerEventHandler.nL(), aW.s((int)mouseButtonEvent.button()), d3, d4);
            j3.R();
            if (j3.w()) {
                event.setReturnValue((Object)true);
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (this.getFocused() != null && this.isDragging() && mouseButtonEvent.button() == 0) {
            return this.getFocused().mouseDragged(mouseButtonEvent, d, d2);
        }
        return false;
    }

    
    default public boolean charTyped(CharacterEvent characterEvent) {
        CancellableEvent event = new CancellableEvent(true);
        if (this instanceof ChatScreen) {
            Je je = new Je((char)characterEvent.codepoint());
            je.R();
            if (je.w()) {
                event.setReturnValue((Object)true);
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return this.getFocused() != null && this.getFocused().charTyped(characterEvent);
    }

}
