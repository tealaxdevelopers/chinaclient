 
















package net.minecraft.client.gui.components.events;

import a.C0B;
import a.G6;
import a.J3;
import a.Ja;
import a.Je;
import a.aW;
import a.nW;
import b.b;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import org.joml.Vector2i;

public interface ContainerEventHandler
extends GuiEventListener {
    public List<? extends GuiEventListener> children();

    public boolean isDragging();

    public void setFocused(GuiEventListener var1);

    default public void setFocused(boolean bl) {
        if (!bl) {
            this.setFocused(null);
        }
    }

    default public ComponentPath nextFocusPath(FocusNavigationEvent focusNavigationEvent) {
        ComponentPath componentPath;
        GuiEventListener guiEventListener = this.getFocused();
        if (guiEventListener != null && (componentPath = guiEventListener.nextFocusPath(focusNavigationEvent)) != null) {
            return ComponentPath.path((ContainerEventHandler)this, (ComponentPath)componentPath);
        }
        if (focusNavigationEvent instanceof FocusNavigationEvent.TabNavigation) {
            componentPath = (FocusNavigationEvent.TabNavigation)focusNavigationEvent;
            return this.handleTabNavigation((FocusNavigationEvent.TabNavigation)componentPath);
        }
        if (focusNavigationEvent instanceof FocusNavigationEvent.ArrowNavigation) {
            componentPath = (FocusNavigationEvent.ArrowNavigation)focusNavigationEvent;
            return this.handleArrowNavigation((FocusNavigationEvent.ArrowNavigation)componentPath);
        }
        return null;
    }

    default public ComponentPath getCurrentFocusPath() {
        GuiEventListener guiEventListener = this.getFocused();
        if (guiEventListener != null) {
            return ComponentPath.path((ContainerEventHandler)this, (ComponentPath)guiEventListener.getCurrentFocusPath());
        }
        return null;
    }

    public void setDragging(boolean var1);

    default public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        Optional<GuiEventListener> optional = this.getChildAt(mouseButtonEvent.x(), mouseButtonEvent.y());
        if (optional.isEmpty()) {
            return false;
        }
        GuiEventListener guiEventListener = optional.get();
        if (guiEventListener.mouseClicked(mouseButtonEvent, bl) && guiEventListener.shouldTakeFocusAfterInteraction()) {
            this.setFocused(guiEventListener);
            if (mouseButtonEvent.button() == 0) {
                this.setDragging(true);
            }
        }
        return true;
    }

    default public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        b b2 = new b(true);
        if (this instanceof ChatScreen) {
            C0B c0B = G6.f((double)1.0);
            Ja ja = new Ja((double)c0B.nk(), (double)c0B.nL(), aW.s((int)mouseButtonEvent.button()));
            ja.R();
            if (ja.w()) {
                b2.d((Object)true);
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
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
        b b2 = new b(true);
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
                b2.d((Object)true);
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (this.getFocused() != null && this.isDragging() && mouseButtonEvent.button() == 0) {
            return this.getFocused().mouseDragged(mouseButtonEvent, d, d2);
        }
        return false;
    }

    default public boolean keyReleased(KeyEvent keyEvent) {
        return this.getFocused() != null && this.getFocused().keyReleased(keyEvent);
    }

    default public boolean preeditUpdated(PreeditEvent preeditEvent) {
        return this.getFocused() != null && this.getFocused().preeditUpdated(preeditEvent);
    }

    private ComponentPath handleTabNavigation(FocusNavigationEvent.TabNavigation tabNavigation) {
        Supplier<GuiEventListener> supplier;
        BooleanSupplier booleanSupplier;
        boolean bl = tabNavigation.forward();
        GuiEventListener guiEventListener2 = this.getFocused();
        ArrayList<? extends GuiEventListener> arrayList = new ArrayList<GuiEventListener>(this.children());
        Collections.sort(arrayList, Comparator.comparingInt(guiEventListener -> guiEventListener.getTabOrderGroup()));
        int n = arrayList.indexOf(guiEventListener2);
        int n2 = guiEventListener2 != null && n >= 0 ? n + (bl ? 1 : 0) : (bl ? 0 : arrayList.size());
        ListIterator listIterator = arrayList.listIterator(n2);
        BooleanSupplier booleanSupplier2 = bl ? listIterator::hasNext : (booleanSupplier = listIterator::hasPrevious);
        Supplier<GuiEventListener> supplier2 = bl ? listIterator::next : (supplier = listIterator::previous);
        while (booleanSupplier.getAsBoolean()) {
            GuiEventListener guiEventListener3 = supplier.get();
            ComponentPath componentPath = guiEventListener3.nextFocusPath((FocusNavigationEvent)tabNavigation);
            if (componentPath == null) continue;
            return ComponentPath.path((ContainerEventHandler)this, (ComponentPath)componentPath);
        }
        return null;
    }

    private ComponentPath handleArrowNavigation(FocusNavigationEvent.ArrowNavigation arrowNavigation) {
        GuiEventListener guiEventListener = this.getFocused();
        ScreenDirection screenDirection = arrowNavigation.direction();
        if (guiEventListener == null) {
            if (arrowNavigation.previousFocus() != null) {
                return ComponentPath.path((ContainerEventHandler)this, (ComponentPath)this.nextFocusPathInDirection(arrowNavigation.previousFocus(), arrowNavigation.direction(), null, arrowNavigation));
            }
            ScreenRectangle screenRectangle = this.getBorderForArrowNavigation(screenDirection.getOpposite());
            return ComponentPath.path((ContainerEventHandler)this, (ComponentPath)this.nextFocusPathInDirection(screenRectangle, screenDirection, null, arrowNavigation));
        }
        ScreenRectangle screenRectangle = guiEventListener.getBorderForArrowNavigation(screenDirection);
        return ComponentPath.path((ContainerEventHandler)this, (ComponentPath)this.nextFocusPathInDirection(screenRectangle, arrowNavigation.direction(), guiEventListener, arrowNavigation.with(screenRectangle)));
    }

    private ComponentPath nextFocusPathInDirection(ScreenRectangle screenRectangle, ScreenDirection screenDirection, GuiEventListener guiEventListener2, FocusNavigationEvent.ArrowNavigation arrowNavigation) {
        ScreenAxis screenAxis = screenDirection.getAxis();
        ScreenAxis screenAxis2 = screenAxis.orthogonal();
        ScreenDirection screenDirection2 = screenAxis2.getPositive();
        int n = screenRectangle.getBoundInDirection(screenDirection.getOpposite());
        ArrayList<GuiEventListener> arrayList = new ArrayList<GuiEventListener>();
        for (GuiEventListener object2 : this.children()) {
            Object object;
            if (object2 == guiEventListener2 || !(object = object2.getRectangle()).overlapsInAxis(screenRectangle, screenAxis2)) continue;
            int guiEventListener3 = object.getBoundInDirection(screenDirection.getOpposite());
            if (screenDirection.isAfter(guiEventListener3, n)) {
                arrayList.add(object2);
                continue;
            }
            if (guiEventListener3 != n || !screenDirection.isAfter(object.getBoundInDirection(screenDirection), screenRectangle.getBoundInDirection(screenDirection))) continue;
            arrayList.add(object2);
        }
        Comparator<GuiEventListener> comparator = Comparator.comparing(guiEventListener -> guiEventListener.getRectangle().getBoundInDirection(screenDirection.getOpposite()), screenDirection.coordinateValueComparator());
        Comparator<GuiEventListener> comparator2 = Comparator.comparing(guiEventListener -> guiEventListener.getRectangle().getBoundInDirection(screenDirection2.getOpposite()), screenDirection2.coordinateValueComparator());
        arrayList.sort(comparator.thenComparing(comparator2));
        for (GuiEventListener guiEventListener3 : arrayList) {
            ComponentPath componentPath = guiEventListener3.nextFocusPath((FocusNavigationEvent)arrowNavigation);
            if (componentPath == null) continue;
            return componentPath;
        }
        return this.nextFocusPathVaguelyInDirection(screenRectangle, screenDirection, guiEventListener2, (FocusNavigationEvent)arrowNavigation);
    }

    default public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        return this.getChildAt(d, d2).filter(guiEventListener -> guiEventListener.mouseScrolled(d, d2, d3, d4)).isPresent();
    }

    default public boolean isFocused() {
        return this.getFocused() != null;
    }

    default public Optional<GuiEventListener> getChildAt(double d, double d2) {
        for (GuiEventListener guiEventListener : this.children()) {
            if (!guiEventListener.isMouseOver(d, d2)) continue;
            return Optional.of(guiEventListener);
        }
        return Optional.empty();
    }

    default public boolean charTyped(CharacterEvent characterEvent) {
        b b2 = new b(true);
        if (this instanceof ChatScreen) {
            Je je = new Je((char)characterEvent.codepoint());
            je.R();
            if (je.w()) {
                b2.d((Object)true);
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return this.getFocused() != null && this.getFocused().charTyped(characterEvent);
    }

    public GuiEventListener getFocused();

    default public boolean keyPressed(KeyEvent keyEvent) {
        return this.getFocused() != null && this.getFocused().keyPressed(keyEvent);
    }

    private ComponentPath nextFocusPathVaguelyInDirection(ScreenRectangle screenRectangle, ScreenDirection screenDirection, GuiEventListener guiEventListener, FocusNavigationEvent focusNavigationEvent) {
        ScreenRectangle screenRectangle2;
        ScreenAxis screenAxis = screenDirection.getAxis();
        ScreenAxis screenAxis2 = screenAxis.orthogonal();
        ArrayList<Pair> arrayList = new ArrayList<Pair>();
        ScreenPosition screenPosition = ScreenPosition.of((ScreenAxis)screenAxis, (int)screenRectangle.getBoundInDirection(screenDirection), (int)screenRectangle.getCenterInAxis(screenAxis2));
        for (GuiEventListener guiEventListener2 : this.children()) {
            ScreenPosition screenPosition2;
            if (guiEventListener2 == guiEventListener || !screenDirection.isAfter((screenPosition2 = ScreenPosition.of((ScreenAxis)screenAxis, (int)(screenRectangle2 = guiEventListener2.getRectangle()).getBoundInDirection(screenDirection.getOpposite()), (int)screenRectangle2.getCenterInAxis(screenAxis2))).getCoordinate(screenAxis), screenPosition.getCoordinate(screenAxis))) continue;
            long l = Vector2i.distanceSquared((int)screenPosition.x(), (int)screenPosition.y(), (int)screenPosition2.x(), (int)screenPosition2.y());
            arrayList.add(Pair.of((Object)guiEventListener2, (Object)l));
        }
        arrayList.sort(Comparator.comparingDouble(Pair::getSecond));
        for (Pair pair : arrayList) {
            screenRectangle2 = ((GuiEventListener)pair.getFirst()).nextFocusPath(focusNavigationEvent);
            if (screenRectangle2 == null) continue;
            return screenRectangle2;
        }
        return null;
    }

    default public ScreenRectangle getBorderForArrowNavigation(ScreenDirection screenDirection) {
        GuiEventListener guiEventListener = this.getFocused();
        return guiEventListener != null ? guiEventListener.getBorderForArrowNavigation(screenDirection) : super.getBorderForArrowNavigation(screenDirection);
    }
}
