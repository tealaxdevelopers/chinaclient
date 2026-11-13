 
















package net.minecraft.client.gui.screens.inventory;

import a.V3;
import a._P;
import a.km;
import a.po;
import a.uh;
import a.zL;
import b.b;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.ItemSlotMouseAction;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public abstract class AbstractContainerScreen<T extends AbstractContainerMenu>
extends Screen
implements MenuAccess<T> {
    public static final Identifier INVENTORY_LOCATION = Identifier.withDefaultNamespace((String)"textures/gui/container/inventory.png");
    private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace((String)"container/slot_highlight_back");
    private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace((String)"container/slot_highlight_front");
    protected static final int BACKGROUND_TEXTURE_WIDTH = 256;
    protected static final int BACKGROUND_TEXTURE_HEIGHT = 256;
    protected static final int DEFAULT_IMAGE_WIDTH = 176;
    protected static final int DEFAULT_IMAGE_HEIGHT = 166;
    protected final int imageWidth;
    protected final int imageHeight;
    protected int titleLabelX;
    protected int titleLabelY;
    protected int inventoryLabelX;
    protected int inventoryLabelY;
    private final List<ItemSlotMouseAction> itemSlotMouseActions;
    protected final T menu;
    protected final Component playerInventoryTitle;
    public Slot hoveredSlot;
    private Slot lastClickSlot;
    public int leftPos;
    public int topPos;
    protected final Set<Slot> quickCraftSlots = Sets.newHashSet();
    public boolean isQuickCrafting;
    private int quickCraftingType;
    public int quickCraftingButton;
    public boolean skipNextRelease;
    private int quickCraftingRemainder;
    private boolean doubleclick;
    private ItemStack lastQuickMoved = ItemStack.EMPTY;

    public AbstractContainerScreen(T t, Inventory inventory, Component component) {
        this(t, inventory, component, 176, 166);
    }

    public AbstractContainerScreen(T t, Inventory inventory, Component component, int n, int n2) {
        super(component);
        this.menu = t;
        this.playerInventoryTitle = inventory.getDisplayName();
        this.imageWidth = n;
        this.imageHeight = n2;
        this.skipNextRelease = true;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = n2 - 94;
        this.itemSlotMouseActions = new ArrayList<ItemSlotMouseAction>();
    }

    protected void init() {
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.itemSlotMouseActions.clear();
        this.addItemSlotMouseAction((ItemSlotMouseAction)new BundleMouseActions(this.minecraft));
    }

    public void removed() {
        if (this.minecraft.player == null) {
            return;
        }
        this.menu.removed((Player)this.minecraft.player);
    }

    public void onClose() {
        this.minecraft.player.closeContainer();
        if (this.hoveredSlot != null) {
            this.onStopHovering(this.hoveredSlot);
        }
        super.onClose();
    }

    
    public void handler$bco000$fabric-screen-api-v1$extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, CallbackInfo callbackInfo) {
        ((ScreenEvents.AfterForeground)ScreenEvents.afterForeground((Screen)this).invoker()).afterForeground((Screen)this, guiGraphicsExtractor, n, n2, f);
    }

    
    private void handler$bco000$fabric-screen-api-v1$callSuperMouseReleased(MouseButtonEvent mouseButtonEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (super.mouseReleased(mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue((Object)true);
        }
    }

    
    private void handler$bco000$fabric-screen-api-v1$callSuperMouseReleased(MouseButtonEvent mouseButtonEvent, double d, double d2, CallbackInfoReturnable callbackInfoReturnable) {
        if (super.mouseDragged(mouseButtonEvent, d, d2)) {
            callbackInfoReturnable.setReturnValue((Object)true);
        }
    }

    protected List<Component> getTooltipFromContainerItem(ItemStack itemStack) {
        return AbstractContainerScreen.getTooltipFromItem((Minecraft)this.minecraft, (ItemStack)itemStack);
    }

    private void recalculateQuickCraftRemaining() {
        ItemStack itemStack = this.menu.getCarried();
        if (itemStack.isEmpty() || !this.isQuickCrafting) {
            return;
        }
        if (this.quickCraftingType == 2) {
            this.quickCraftingRemainder = itemStack.getMaxStackSize();
            return;
        }
        this.quickCraftingRemainder = itemStack.getCount();
        for (Slot slot : this.quickCraftSlots) {
            ItemStack itemStack2 = slot.getItem();
            int n = itemStack2.isEmpty() ? 0 : itemStack2.getCount();
            int n2 = Math.min(itemStack.getMaxStackSize(), slot.getMaxStackSize(itemStack));
            int n3 = Math.min(AbstractContainerMenu.getQuickCraftPlaceCount((int)this.quickCraftSlots.size(), (int)this.quickCraftingType, (ItemStack)itemStack) + n, n2);
            this.quickCraftingRemainder -= n3 - n;
        }
    }

    private void checkHotbarMouseClicked(MouseButtonEvent mouseButtonEvent) {
        if (this.hoveredSlot != null && this.menu.getCarried().isEmpty()) {
            if (this.minecraft.options.keySwapOffhand.matchesMouse(mouseButtonEvent)) {
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 40, ContainerInput.SWAP);
                return;
            }
            for (int i = 0; i < 9; ++i) {
                if (!this.minecraft.options.keyHotbarSlots[i].matchesMouse(mouseButtonEvent)) continue;
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, i, ContainerInput.SWAP);
            }
        }
    }

    protected void extractLabels(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        guiGraphicsExtractor.text(this.font, this.title, this.titleLabelX, this.titleLabelY, -12566464, false);
        guiGraphicsExtractor.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
    }

    private void extractFloatingItem(GuiGraphicsExtractor guiGraphicsExtractor, ItemStack itemStack, int n, int n2, String string) {
        guiGraphicsExtractor.item(itemStack, n, n2);
        guiGraphicsExtractor.itemDecorations(this.font, itemStack, n, n2, string);
    }

    protected void addItemSlotMouseAction(ItemSlotMouseAction itemSlotMouseAction) {
        this.itemSlotMouseActions.add(itemSlotMouseAction);
    }

    protected boolean checkHotbarKeyPressed(KeyEvent keyEvent) {
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null) {
            if (this.minecraft.options.keySwapOffhand.matches(keyEvent)) {
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 40, ContainerInput.SWAP);
                return true;
            }
            for (int i = 0; i < 9; ++i) {
                if (!this.minecraft.options.keyHotbarSlots[i].matches(keyEvent)) continue;
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, i, ContainerInput.SWAP);
                return true;
            }
        }
        return false;
    }

    protected void containerTick() {
    }

    public final Slot getHoveredSlot(double d, double d2) {
        for (Slot slot : ((AbstractContainerMenu)this.menu).slots) {
            if (!slot.isActive() || !this.isHovering(slot, d, d2)) continue;
            return slot;
        }
        return null;
    }

    protected boolean hasClickedOutside(double d, double d2, int n, int n2) {
        return d < (double)n || d2 < (double)n2 || d >= (double)(n + this.imageWidth) || d2 >= (double)(n2 + this.imageHeight);
    }

    protected void extractTooltip(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        if (this.hoveredSlot == null || !this.hoveredSlot.hasItem()) {
            return;
        }
        ItemStack itemStack = this.hoveredSlot.getItem();
        if (this.menu.getCarried().isEmpty() || this.showTooltipWithItemInHand(itemStack)) {
            guiGraphicsExtractor.setTooltipForNextFrame(this.font, this.getTooltipFromContainerItem(itemStack), itemStack.getTooltipImage(), n, n2, (Identifier)itemStack.get(DataComponents.TOOLTIP_STYLE));
        }
    }

    protected void handleSlotStateChanged(int n, int n2, boolean bl) {
        this.minecraft.gameMode.handleSlotStateChanged(n, n2, bl);
    }

    private boolean showTooltipWithItemInHand(ItemStack itemStack) {
        return itemStack.getTooltipImage().map(ClientTooltipComponent::create).map(ClientTooltipComponent::showTooltipWithItemInHand).orElse(false);
    }

    private void quickCraftToSlots() {
        this.slotClicked(null, -999, AbstractContainerMenu.getQuickcraftMask((int)0, (int)this.quickCraftingType), ContainerInput.QUICK_CRAFT);
        for (Slot slot : this.quickCraftSlots) {
            this.slotClicked(slot, slot.index, AbstractContainerMenu.getQuickcraftMask((int)1, (int)this.quickCraftingType), ContainerInput.QUICK_CRAFT);
        }
        this.slotClicked(null, -999, AbstractContainerMenu.getQuickcraftMask((int)2, (int)this.quickCraftingType), ContainerInput.QUICK_CRAFT);
    }

    protected void onMouseClickAction(Slot slot, ContainerInput containerInput) {
        if (slot != null && slot.hasItem()) {
            for (ItemSlotMouseAction itemSlotMouseAction : this.itemSlotMouseActions) {
                if (!itemSlotMouseAction.matches(slot)) continue;
                itemSlotMouseAction.onSlotClicked(slot, containerInput);
            }
        }
    }

    protected void extractSlots(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        for (Slot slot : ((AbstractContainerMenu)this.menu).slots) {
            if (!slot.isActive()) continue;
            this.extractSlot(guiGraphicsExtractor, slot, n, n2);
        }
    }

    private void extractSlotHighlightFront(GuiGraphicsExtractor guiGraphicsExtractor) {
        if (this.hoveredSlot != null && this.hoveredSlot.isHighlightable()) {
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, this.hoveredSlot.x - 4, this.hoveredSlot.y - 4, 24, 24);
        }
    }

    private boolean shouldAddSlotToQuickCraft(Slot slot, ItemStack itemStack) {
        return this.isQuickCrafting && !itemStack.isEmpty() && (itemStack.getCount() > this.quickCraftSlots.size() || this.quickCraftingType == 2) && AbstractContainerMenu.canItemQuickReplace((Slot)slot, (ItemStack)itemStack, (boolean)true) && slot.mayPlace(itemStack) && this.menu.canDragTo(slot);
    }

    public void extractCarriedItem(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        ItemStack itemStack = this.menu.getCarried();
        if (!itemStack.isEmpty()) {
            int n3 = 8;
            int n4 = 8;
            String string = null;
            if (this.isQuickCrafting && this.quickCraftSlots.size() > 1 && (itemStack = itemStack.copyWithCount(this.quickCraftingRemainder)).isEmpty()) {
                string = String.valueOf(ChatFormatting.YELLOW) + "0";
            }
            guiGraphicsExtractor.nextStratum();
            this.extractFloatingItem(guiGraphicsExtractor, itemStack, n - 8, n2 - 8, string);
        }
    }

    private void extractSlotHighlightBack(GuiGraphicsExtractor guiGraphicsExtractor) {
        if (this.hoveredSlot != null && this.hoveredSlot.isHighlightable()) {
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, this.hoveredSlot.x - 4, this.hoveredSlot.y - 4, 24, 24);
        }
    }

    private void onStopHovering(Slot slot) {
        if (slot.hasItem()) {
            for (ItemSlotMouseAction itemSlotMouseAction : this.itemSlotMouseActions) {
                if (!itemSlotMouseAction.matches(slot)) continue;
                itemSlotMouseAction.onStopHovering(slot);
            }
        }
    }

    public final void tick() {
        super.tick();
        if (!this.minecraft.player.isAlive() || this.minecraft.player.isRemoved()) {
            this.minecraft.player.closeContainer();
        } else {
            this.containerTick();
        }
    }

    protected void slotClicked(Slot slot, int n, int n2, ContainerInput containerInput) {
        if (slot != null) {
            n = slot.index;
        }
        this.onMouseClickAction(slot, containerInput);
        this.minecraft.gameMode.handleContainerInput(((AbstractContainerMenu)this.menu).containerId, n, n2, containerInput, this.minecraft.player);
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        this.extractContents(guiGraphicsExtractor, n, n2, f);
        this.handler$bco000$fabric-screen-api-v1$extractRenderState(guiGraphicsExtractor, n, n2, f, null);
        this.extractCarriedItem(guiGraphicsExtractor, n, n2);
        this.extractTooltip(guiGraphicsExtractor, n, n2);
    }

    public boolean isPauseScreen() {
        return false;
    }

    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        po po2;
        b b2 = new b(true);
        AbstractContainerScreen abstractContainerScreen = this;
        uh uh2 = (uh)_P.H(uh.class);
        if (uh2 != null && uh2.L()) {
            uh2.D((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
        }
        if ((po2 = _P.U()) != null && V3.p.options.keyPickItem.matchesMouse(mouseButtonEvent) && po2.g().x((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y())) {
            b2.d((Object)true);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (super.mouseClicked(mouseButtonEvent, bl)) {
            return true;
        }
        boolean bl2 = this.minecraft.options.keyPickItem.matchesMouse(mouseButtonEvent) && this.minecraft.player.hasInfiniteMaterials();
        Slot slot = this.getHoveredSlot(mouseButtonEvent.x(), mouseButtonEvent.y());
        this.doubleclick = this.lastClickSlot == slot && bl;
        this.skipNextRelease = false;
        if (mouseButtonEvent.button() == 0 || mouseButtonEvent.button() == 1 || bl2) {
            int n = this.leftPos;
            int n2 = this.topPos;
            boolean bl3 = this.hasClickedOutside(mouseButtonEvent.x(), mouseButtonEvent.y(), n, n2);
            int n3 = -1;
            if (slot != null) {
                n3 = slot.index;
            }
            if (bl3) {
                n3 = -999;
            }
            if (n3 != -1 && !this.isQuickCrafting) {
                if (this.menu.getCarried().isEmpty()) {
                    if (bl2) {
                        this.slotClicked(slot, n3, mouseButtonEvent.button(), ContainerInput.CLONE);
                    } else {
                        boolean bl4 = n3 != -999 && mouseButtonEvent.hasShiftDown();
                        ContainerInput containerInput = ContainerInput.PICKUP;
                        if (bl4) {
                            this.lastQuickMoved = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                            containerInput = ContainerInput.QUICK_MOVE;
                        } else if (n3 == -999) {
                            containerInput = ContainerInput.THROW;
                        }
                        this.slotClicked(slot, n3, mouseButtonEvent.button(), containerInput);
                    }
                    this.skipNextRelease = true;
                } else {
                    this.isQuickCrafting = true;
                    this.quickCraftingButton = mouseButtonEvent.button();
                    this.quickCraftSlots.clear();
                    if (mouseButtonEvent.button() == 0) {
                        this.quickCraftingType = 0;
                    } else if (mouseButtonEvent.button() == 1) {
                        this.quickCraftingType = 1;
                    } else if (bl2) {
                        this.quickCraftingType = 2;
                    }
                }
            }
        } else {
            this.checkHotbarMouseClicked(mouseButtonEvent);
        }
        this.lastClickSlot = slot;
        return true;
    }

    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        b b2 = new b(false);
        uh uh2 = (uh)_P.H(uh.class);
        if (uh2 != null && uh2.L()) {
            AbstractContainerScreen abstractContainerScreen = this;
            uh2.l((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("mouseReleased", true);
        this.handler$bco000$fabric-screen-api-v1$callSuperMouseReleased(mouseButtonEvent, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        Slot slot = this.getHoveredSlot(mouseButtonEvent.x(), mouseButtonEvent.y());
        int n = this.leftPos;
        int n2 = this.topPos;
        boolean bl = this.hasClickedOutside(mouseButtonEvent.x(), mouseButtonEvent.y(), n, n2);
        int n3 = -1;
        if (slot != null) {
            n3 = slot.index;
        }
        if (bl) {
            n3 = -999;
        }
        if (this.doubleclick && slot != null && mouseButtonEvent.button() == 0 && this.menu.canTakeItemForPickAll(ItemStack.EMPTY, slot)) {
            if (mouseButtonEvent.hasShiftDown()) {
                if (!this.lastQuickMoved.isEmpty()) {
                    for (Slot slot2 : ((AbstractContainerMenu)this.menu).slots) {
                        if (slot2 == null || !slot2.mayPickup((Player)this.minecraft.player) || !slot2.hasItem() || slot2.container != slot.container || !AbstractContainerMenu.canItemQuickReplace((Slot)slot2, (ItemStack)this.lastQuickMoved, (boolean)true)) continue;
                        this.slotClicked(slot2, slot2.index, mouseButtonEvent.button(), ContainerInput.QUICK_MOVE);
                    }
                }
            } else {
                this.slotClicked(slot, n3, mouseButtonEvent.button(), ContainerInput.PICKUP_ALL);
            }
            this.doubleclick = false;
        } else {
            if (this.isQuickCrafting && this.quickCraftingButton != mouseButtonEvent.button()) {
                this.isQuickCrafting = false;
                this.quickCraftSlots.clear();
                this.skipNextRelease = true;
                return true;
            }
            if (this.skipNextRelease) {
                this.skipNextRelease = false;
                return true;
            }
            if (this.isQuickCrafting && !this.quickCraftSlots.isEmpty()) {
                this.quickCraftToSlots();
            } else if (!this.menu.getCarried().isEmpty()) {
                if (this.minecraft.options.keyPickItem.matchesMouse(mouseButtonEvent)) {
                    this.slotClicked(slot, n3, mouseButtonEvent.button(), ContainerInput.CLONE);
                } else {
                    boolean bl2;
                    boolean bl3 = bl2 = n3 != -999 && mouseButtonEvent.hasShiftDown();
                    if (bl2) {
                        this.lastQuickMoved = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                    }
                    this.slotClicked(slot, n3, mouseButtonEvent.button(), bl2 ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
                }
            }
        }
        this.isQuickCrafting = false;
        return super.mouseReleased(mouseButtonEvent);
    }

    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        b b2 = new b(false);
        uh uh2 = (uh)_P.H(uh.class);
        if (uh2 != null && uh2.L()) {
            AbstractContainerScreen abstractContainerScreen = this;
            uh2.I((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("mouseDragged", true);
        this.handler$bco000$fabric-screen-api-v1$callSuperMouseReleased(mouseButtonEvent, d, d2, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        Slot slot = this.getHoveredSlot(mouseButtonEvent.x(), mouseButtonEvent.y());
        ItemStack itemStack = this.menu.getCarried();
        if (slot != null && this.shouldAddSlotToQuickCraft(slot, itemStack) && this.quickCraftSlots.add(slot)) {
            this.recalculateQuickCraftRemaining();
            return true;
        }
        if (slot == null && this.menu.getCarried().isEmpty()) {
            return super.mouseDragged(mouseButtonEvent, d, d2);
        }
        return true;
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        b b2 = new b(true);
        uh uh2 = (uh)_P.H(uh.class);
        AbstractContainerScreen abstractContainerScreen = this;
        if (uh2 != null && uh2.L() && uh2.p((km)new zL(abstractContainerScreen), d, d2, d4)) {
            b2.d((Object)true);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            for (ItemSlotMouseAction itemSlotMouseAction : this.itemSlotMouseActions) {
                if (!itemSlotMouseAction.matches(this.hoveredSlot) || !itemSlotMouseAction.onMouseScrolled(d3, d4, this.hoveredSlot.index, this.hoveredSlot.getItem())) continue;
                return true;
            }
        }
        return false;
    }

    public boolean isInGameUi() {
        return true;
    }

    public boolean keyPressed(KeyEvent keyEvent) {
        if (super.keyPressed(keyEvent)) {
            return true;
        }
        if (this.minecraft.options.keyInventory.matches(keyEvent)) {
            this.onClose();
            return true;
        }
        this.checkHotbarKeyPressed(keyEvent);
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            if (this.minecraft.options.keyPickItem.matches(keyEvent)) {
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 0, ContainerInput.CLONE);
            } else if (this.minecraft.options.keyDrop.matches(keyEvent)) {
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, keyEvent.hasControlDown() ? 1 : 0, ContainerInput.THROW);
            }
        }
        return false;
    }

    public T getMenu() {
        return this.menu;
    }

    public void extractContents(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        int n3 = this.leftPos;
        int n4 = this.topPos;
        super.extractRenderState(guiGraphicsExtractor, n, n2, f);
        guiGraphicsExtractor.pose().pushMatrix();
        guiGraphicsExtractor.pose().translate((float)n3, (float)n4);
        this.extractLabels(guiGraphicsExtractor, n, n2);
        Slot slot = this.hoveredSlot;
        this.hoveredSlot = this.getHoveredSlot(n, n2);
        this.extractSlotHighlightBack(guiGraphicsExtractor);
        this.extractSlots(guiGraphicsExtractor, n, n2);
        this.extractSlotHighlightFront(guiGraphicsExtractor);
        if (slot != null && slot != this.hoveredSlot) {
            this.onStopHovering(slot);
        }
        guiGraphicsExtractor.pose().popMatrix();
    }

    protected void extractSlot(GuiGraphicsExtractor guiGraphicsExtractor, Slot slot, int n, int n2) {
        Identifier identifier;
        int n3;
        int n4 = slot.x;
        int n5 = slot.y;
        ItemStack itemStack = slot.getItem();
        boolean bl = false;
        boolean bl2 = false;
        ItemStack itemStack2 = this.menu.getCarried();
        String string = null;
        if (this.isQuickCrafting && this.quickCraftSlots.contains(slot) && !itemStack2.isEmpty()) {
            if (this.quickCraftSlots.size() == 1) {
                return;
            }
            if (AbstractContainerMenu.canItemQuickReplace((Slot)slot, (ItemStack)itemStack2, (boolean)true) && this.menu.canDragTo(slot)) {
                bl = true;
                n3 = Math.min(itemStack2.getMaxStackSize(), slot.getMaxStackSize(itemStack2));
                int n6 = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount();
                int n7 = AbstractContainerMenu.getQuickCraftPlaceCount((int)this.quickCraftSlots.size(), (int)this.quickCraftingType, (ItemStack)itemStack2) + n6;
                if (n7 > n3) {
                    n7 = n3;
                    string = ChatFormatting.YELLOW.toString() + n3;
                }
                itemStack = itemStack2.copyWithCount(n7);
            } else {
                this.quickCraftSlots.remove(slot);
                this.recalculateQuickCraftRemaining();
            }
        }
        if (itemStack.isEmpty() && slot.isActive() && (identifier = slot.getNoItemIcon()) != null) {
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, n4, n5, 16, 16);
            bl2 = true;
        }
        if (!bl2) {
            if (bl) {
                guiGraphicsExtractor.fill(n4, n5, n4 + 16, n5 + 16, -2130706433);
            }
            n3 = slot.x + slot.y * this.imageWidth;
            if (slot.isFake()) {
                guiGraphicsExtractor.fakeItem(itemStack, n4, n5, n3);
            } else {
                guiGraphicsExtractor.item(itemStack, n4, n5, n3);
            }
            guiGraphicsExtractor.itemDecorations(this.font, itemStack, n4, n5, string);
        }
    }

    protected boolean isHovering(int n, int n2, int n3, int n4, double d, double d2) {
        int n5 = this.leftPos;
        int n6 = this.topPos;
        return (d -= (double)n5) >= (double)(n - 1) && d < (double)(n + n3 + 1) && (d2 -= (double)n6) >= (double)(n2 - 1) && d2 < (double)(n2 + n4 + 1);
    }

    private boolean isHovering(Slot slot, double d, double d2) {
        return this.isHovering(slot.x, slot.y, 16, 16, d, d2);
    }
}
