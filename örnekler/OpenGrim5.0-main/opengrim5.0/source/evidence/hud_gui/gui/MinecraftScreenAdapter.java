 














package grim.gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class MinecraftScreenAdapter
extends Screen {

     
    private final InternalClientGUIScreen v;

     
    private final CI q = new CI();

     
    private @Nullable Screen G;

    MinecraftScreenAdapter(InternalClientGUIScreen yN2) {
        super(Component.empty());
        this.v = yN2;
    }

     
    public InternalClientGUIScreen B() {
        return this.v;
    }

     



    void F(@Nullable Screen previous) {
        this.G = previous instanceof MinecraftScreenAdapter q8 ? q8.G : previous;
        this.v.T();
    }

     
    @Nullable Screen Q() {
        return V3.p.level == null ? this.G : null;
    }

    @Override
    protected void init() {
        this.v.R();
    }

    @Override
    public void tick() {
        this.v.U();
    }

    @Override
    public void removed() {
        this.v.Q();
    }

    @Override
    public void onClose() {
        this.v.A1();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor extractor, int width, int height, float partialTick) {
        Screen previous = this.Q();

        if (previous != null) {
            previous.extractBackground(extractor, width, height, partialTick);
            extractor.nextStratum();
            previous.extractRenderState(extractor, -1, -1, partialTick);
        } else if (this.minecraft.level == null) {
            this.extractPanorama(extractor, partialTick);
        }
    }

    @Override
    public void added() {
        super.added();

        Screen previous = this.Q();
        if (previous != null) {
            previous.clearFocus();
        }
    }

    @Override
    protected void repositionElements() {
        Screen previous = this.Q();
        if (previous != null) {
            previous.resize(this.width, this.height);
        }
        super.repositionElements();
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        CF.L(this.v.L());

        C0B scale = G6.f();
        _F context = GUIDrawContextFactory.W(extractor, scale.nk(), scale.nL(), partialTick);

        try {
            jX.x(this.q, () -> {
                try {
                    this.v.k(context);
                } finally {
                    context.y();
                }
            });
        } finally {
            CF.n();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        C0B scale = G6.f(this.v.L());
        QM click = QM.w(scale.nk(), scale.nL(), aW.s(event.button()));

        if (this.v.v(click)) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        C0B scale = G6.f(this.v.L());
        QM release = QM.I(scale.nk(), scale.nL(), aW.s(event.button()));

        if (this.v.A(release)) {
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        TT key = new TT(fS.O(event.key()), event.scancode(), event.modifiers());

        if (this.v.c(key)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        TT key = new TT(fS.O(event.key()), event.scancode(), event.modifiers());

        if (this.v.m(key)) {
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (this.v.o(event.codepoint())) {
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean preeditUpdated(@Nullable PreeditEvent event) {
        Wj preedit = event == null
                ? null
                : new Wj(event.fullText(), event.caretPosition(), event.blocks(), event.focusedBlock());

        if (this.v.G(preedit)) {
            return true;
        }
        return super.preeditUpdated(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        C0B scale = G6.f(this.v.L());
        QM drag = QM.i(scale.nk(), scale.nL(), aW.s(event.button()), dragX, dragY);

        if (this.v.Q(drag)) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        C0B scale = G6.f(this.v.L());
        QM move = QM.H(scale.nk(), scale.nL());

        if (!this.v.X(move)) {
            super.mouseMoved(mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        C0B scale = G6.f(this.v.L());
        QM scroll = QM.J(scale.nk(), scale.nL(), scrollY);

        if (this.v.J(scroll)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}

 




