 

















package grim.mixins;

import a.C0B;
import a.G6;
import a.J9;
import a.JK;
import a.JR;
import a.Jz;
import a.aW;
import a.fS;
import grim.mixin.Mixin;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.StringUtils;

@Mixin(target = "net.minecraft.client.gui.screens.ChatScreen")
public abstract class ChatScreenMixin {
    
    
    public void removed() {
        CancellableEvent event = new CancellableEvent(false);
        J9 j9 = new J9();
        j9.R();
        this.minecraft.gui.hud.getChat().resetChatScroll();
        this.initial = this.input.getValue();
        if (this.shouldDiscardDraft() || StringUtils.isBlank((CharSequence)this.initial)) {
            this.minecraft.gui.hud.getChat().discardDraft();
        } else if (!this.isDraft) {
            this.minecraft.gui.hud.getChat().saveAsDraft(this.initial);
        }
    }

    
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        CancellableEvent event = new CancellableEvent(true);
        C0B c0B = G6.f((double)1.0);
        JR jR = new JR((double)c0B.nk(), (double)c0B.nL(), aW.s((int)mouseButtonEvent.button()));
        jR.R();
        if (jR.w()) {
            event.setReturnValue((Object)true);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (this.commandSuggestions.mouseClicked(mouseButtonEvent)) {
            return true;
        }
        if (mouseButtonEvent.button() == 0) {
            int n = this.minecraft.getWindow().getGuiScaledHeight();
            ActiveTextCollector.ClickableStyleFinder clickableStyleFinder = new ActiveTextCollector.ClickableStyleFinder(this.getFont(), (int)mouseButtonEvent.x(), (int)mouseButtonEvent.y()).includeInsertions(this.insertionClickMode());
            this.minecraft.gui.hud.getChat().captureClickableText((ActiveTextCollector)clickableStyleFinder, n, this.minecraft.gui.hud.getGuiTicks(), this.displayMode);
            Style style = clickableStyleFinder.result();
            if (style != null && this.handleComponentClicked(style, this.insertionClickMode())) {
                this.initial = this.input.getValue();
                return true;
            }
        }
        return super.mouseClicked(mouseButtonEvent, bl);
    }

    
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        CancellableEvent event = new CancellableEvent(true);
        C0B c0B = G6.f((double)1.0);
        Jz jz = new Jz((double)c0B.nk(), (double)c0B.nL(), d4);
        jz.R();
        if (jz.w()) {
            event.setReturnValue((Object)true);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (this.commandSuggestions.mouseScrolled(d4 = Mth.clamp((double)d4, (double)-1.0, (double)1.0))) {
            return true;
        }
        if (!this.minecraft.hasShiftDown()) {
            d4 *= 7.0;
        }
        this.minecraft.gui.hud.getChat().scrollChat((int)d4);
        return true;
    }

    
    public boolean keyPressed(KeyEvent keyEvent) {
        CancellableEvent event = new CancellableEvent(true);
        JK jK = new JK(fS.O((int)keyEvent.key()), keyEvent.scancode(), keyEvent.modifiers());
        jK.R();
        if (jK.w()) {
            event.setReturnValue((Object)true);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (this.commandSuggestions.keyPressed(keyEvent)) {
            return true;
        }
        if (this.isDraft && keyEvent.key() == 259) {
            this.input.setValue("");
            this.isDraft = false;
            return true;
        }
        if (super.keyPressed(keyEvent)) {
            return true;
        }
        if (keyEvent.isConfirmation()) {
            if (!this.commandSuggestions.hasAllowedInput()) {
                return true;
            }
            this.handleChatInput(this.input.getValue(), true);
            if (this.closeOnSubmit) {
                this.exitReason = ExitReason.DONE;
                Screen screen = null;
                Gui gui = this.minecraft.gui;
                HookBridge.f(gui, screen, this);
            } else {
                this.input.setValue("");
                this.minecraft.gui.hud.getChat().resetChatScroll();
            }
            return true;
        }
        switch (keyEvent.key()) {
            case 265: {
                this.moveInHistory(-1);
                break;
            }
            case 264: {
                this.moveInHistory(1);
                break;
            }
            case 266: {
                this.minecraft.gui.hud.getChat().scrollChat(this.minecraft.gui.hud.getChat().getLinesPerPage() - 1);
                break;
            }
            case 267: {
                this.minecraft.gui.hud.getChat().scrollChat(-this.minecraft.gui.hud.getChat().getLinesPerPage() + 1);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

}
