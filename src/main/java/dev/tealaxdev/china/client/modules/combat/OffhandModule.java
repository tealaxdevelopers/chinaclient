package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.inventory.EquipmentUtils;
import dev.tealaxdev.china.client.utils.world.BlockStateUtils;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.modules.movement.NoFallModule;
import dev.tealaxdev.china.client.modules.player.NoInteractModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.NoSlowStrictInventoryChoice;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
public class OffhandModule extends Module implements LethalDamageTracker.LethalCheckPolicy {
   private static AutoCrystalModule autoCrystalModule;
   private static OffhandModule offhandModule;
   private static NoInteractModule noInteractModule;
   private static AntiCheatModule antiCheatModule;
   private static NoSlowModule noSlowModule;
   private static MainhandModule mainhandModule;
   private static NoFallModule noFallModule;

   private static AutoCrystalModule getAutoCrystal() {
      if (autoCrystalModule == null) {
         autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
      }
      return autoCrystalModule;
   }

   private static OffhandModule getOffhandModule() {
      if (offhandModule == null) {
         offhandModule = ClientContext.getModule(OffhandModule.class);
      }
      return offhandModule;
   }

   private static NoInteractModule getNoInteract() {
      if (noInteractModule == null) {
         noInteractModule = ClientContext.getModule(NoInteractModule.class);
      }
      return noInteractModule;
   }

   private static AntiCheatModule getAntiCheat() {
      if (antiCheatModule == null) {
         antiCheatModule = ClientContext.getModule(AntiCheatModule.class);
      }
      return antiCheatModule;
   }

   private static NoSlowModule getNoSlow() {
      if (noSlowModule == null) {
         noSlowModule = ClientContext.getModule(NoSlowModule.class);
      }
      return noSlowModule;
   }

   private static MainhandModule getMainhand() {
      if (mainhandModule == null) {
         mainhandModule = ClientContext.getModule(MainhandModule.class);
      }
      return mainhandModule;
   }

   private static NoFallModule getNoFall() {
      if (noFallModule == null) {
         noFallModule = ClientContext.getModule(NoFallModule.class);
      }
      return noFallModule;
   }
   public final Setting<OffhandItemChoice> itemSetting;
   final Setting<Set<Item>> customSetting;
   private final Setting<Integer> delaySetting;
   final Setting<Float> healthSetting;
   final Setting<Boolean> lethalSetting;
   final Setting<Boolean> nonFullArmorSetting;
   final Setting<Boolean> elytraSetting;
   private final Setting<Boolean> directSwapSetting;
   private final Setting<Boolean> containersSetting;
   final Setting<Boolean> gappleBindSetting;
   private final Setting<Float> safeSetting;
   private final Setting<Float> safeInBlocksSetting;
   private final Setting<Boolean> axeSetting;
   private final Setting<Boolean> pickaxeSetting;
   private final Setting<Boolean> crystalsSetting;
   private final Setting<Boolean> totemsSetting;
   private final Setting<Boolean> crappleSetting;
   private static final ElapsedTimer RECENT_SWAP_TIMER = new ElapsedTimer();
   private final ElapsedTimer swapDelayTimer;
   private final ElapsedTimer totemPopTimer;
   private int previousSwapSlot;
   private Class previousMenuClass;
   private boolean tickAllowsSwap;
   private boolean deathReportSent;
   private boolean hasInventoryTotem;
   private final LethalDamageTracker lethalDamageTracker;

   /** Whether this module is currently insisting on a totem in the offhand. */
   public boolean isHoldingTotemForLethal() {
      return this.isToggled() && this.lethalDamageTracker.shouldHoldTotem();
   }

   public boolean isGappleBindSafeInBlocks() {
      return isGappleBindSafeInBlocks(this);
   }

   private static boolean isGappleBindSafeInBlocks(OffhandModule owner) {
      if (!owner.gappleBindSetting.getValue()) return false;

      float threshold = owner.safeInBlocksSetting.getValue();
      if (threshold >= EntityUtils.getPlayerHealthWithAbsorption()) return false;

      Set surroundingBlockPositions = PlayerStateUtils.getOccupiedBlockPositions((net.minecraft.world.entity.LivingEntity)ClientAccess.mc().player);
      int qualifyingBlockCount = 0;
      Iterator blockIterator = surroundingBlockPositions.iterator();
      while (blockIterator.hasNext()) {
         BlockPos blockPos = (BlockPos)blockIterator.next();

         BlockState blockState = ClientAccess.mc().level.getBlockState(blockPos);
         if (BlockStateUtils.isBlastResistantBreakable(blockState)) qualifyingBlockCount++;
         Block bedrock = Blocks.BEDROCK;
         if (blockState.is(bedrock)) return true;
      }
      return qualifyingBlockCount > 2;
   }
   @Override
   public String getInfo() {
      return (this.itemSetting.getValue()).toString();
   }
   @Override
   public void onToggle() {
      this.previousSwapSlot = -1;
   }
   public boolean canUseGappleBind(Item item) {
      return canUseGappleBind(this, item);
   }
   private static boolean canUseGappleBind(OffhandModule owner, Item item) {
      OffhandItemChoice gappleChoice = OffhandItemChoice.Gapple;

      boolean useCrapple = owner.crappleSetting.getValue();
      Item gappleItem = gappleChoice.getItem(useCrapple);

      if (ClientAccess.mc().player.isUsingItem()) {
         if (ClientAccess.mc().player.getUsedItemHand() == InteractionHand.OFF_HAND) {
            if (ClientAccess.mc().player.getUseItem().is(gappleItem)) {
               if (owner.itemSetting.getValue() != OffhandItemChoice.Crystal) {
                  if (!owner.isMainhandManagingTotemOrFood()) return true;
               }
            }
         }
      }
      ItemStack defaultItemStack = item.getDefaultInstance();
      if (ItemUtils.isSword(defaultItemStack) && !(item instanceof AxeItem)) return true;
      if (item instanceof AxeItem) {
         if (owner.axeSetting.getValue()) return true;
      }
      ItemStack defaultToolStack = item.getDefaultInstance();
      if (defaultToolStack.is(ItemTags.PICKAXES)) {
         if (owner.pickaxeSetting.getValue()) return true;
      }
      if (item == Items.TOTEM_OF_UNDYING) {
         if (owner.totemsSetting.getValue()) return true;
      }
      if (item == Items.END_CRYSTAL) {
         if (owner.crystalsSetting.getValue()) return true;
      }
      return false;
   }
   public static boolean isRecentSwapWindowActive() {
      if (RECENT_SWAP_TIMER.hasElapsed(50L)) return false;

//#if MC_1_21_11
      return offhandModule != null && offhandModule.isToggled();
//#else
      OffhandModule off = getOffhandModule();
      return off != null && off.isToggled();
//#endif
   }
   public OffhandItemChoice applyGappleBind(OffhandItemChoice incomingChoice) {
      return applyGappleBind(this, incomingChoice);
   }
   private static OffhandItemChoice applyGappleBind(OffhandModule owner, OffhandItemChoice incomingChoice) {
      if (incomingChoice != null) {
         boolean useCrapple = owner.crappleSetting.getValue();
         if (incomingChoice.getItem(useCrapple) instanceof ShieldItem) return incomingChoice;
      }
      HitResult hitResult = ClientAccess.mc().hitResult;
      if (WorldUtils.isInteractive(hitResult)) {
         if (ClientAccess.mc().player != null && !ClientAccess.mc().player.isShiftKeyDown()) {
            NoInteractModule ni = getNoInteract();
            if (ni == null || !ni.isToggled()) return incomingChoice;
         }
      }
      float currentHealthWithAbsorption = EntityUtils.getPlayerHealthWithAbsorption();

      Item mainhandItem = ClientAccess.mc().player.getMainHandItem().getItem();

      boolean gappleHealthGate = owner.safeSetting.getValue() < currentHealthWithAbsorption;
      Float blockHealthThreshold = owner.safeInBlocksSetting.getValue();
      boolean blockSafetyApplied = false;
      if (blockHealthThreshold < currentHealthWithAbsorption) {
         if (!owner.safeInBlocksSetting.isAtMinimum()) {
            boolean blockSafe = owner.isGappleBindSafeInBlocks();
            if (!blockSafe) {
               if (ClientAccess.mc().player.isUsingItem()) {
                  blockSafe = ClientAccess.mc().player.getUsedItemHand() == InteractionHand.OFF_HAND;
               }
            }
            gappleHealthGate = blockSafe;
            blockSafetyApplied = true;
         }
      }
      if (!blockSafetyApplied && mainhandItem == Items.TOTEM_OF_UNDYING) gappleHealthGate = true;
      if (!owner.hasInventoryTotem) gappleHealthGate = true;

      if (owner.gappleBindSetting.getValue()) {
         KeyMapping useKey = ClientAccess.mc().options.keyUse;
         if (useKey.isDown() && gappleHealthGate) {
            if (owner.canUseGappleBind(mainhandItem) && ClientAccess.mc().screen == null) {
               Item gappleItem = OffhandItemChoice.Gapple.getItem(owner.crappleSetting.getValue());
               if (owner.itemSetting.getValue() != OffhandItemChoice.Gapple
                  || ClientAccess.mc().player.getOffhandItem().is(gappleItem)) {
                  return OffhandItemChoice.Gapple;
               }
            }
         }
      }
      return incomingChoice;
   }
   @EventHandler
   private void onPlayerTickStart(LocalPlayerPreTickEvent event) {
      updateTotemAvailability(this);
      if (!shouldUseStrictTick()) return;
      this.tickAllowsSwap = true;
      this.updateOffhand();
   }
   void swapToChosenItem() {
      if (this.isWorldUnavailable()) return;
      LocalPlayer localPlayer = ClientAccess.mc().player;
      if (!localPlayer.isAlive()) return;
      if (localPlayer.isUsingItem()
         && localPlayer.getUsedItemHand() == InteractionHand.OFF_HAND
         && localPlayer.getUseItem().has(DataComponents.FOOD)
         && !this.lethalDamageTracker.shouldHoldTotem()) {
         this.swapDelayTimer.reset();
         return;
      }
      Class menuClass = ClientAccess.mc().player.containerMenu.getClass();
      OffhandItemChoice chosenItemChoice = this.selectOffhandChoice();
      int containerId = ClientAccess.mc().player.containerMenu.containerId;

      boolean allowCrapple = this.crappleSetting.getValue();
      int chosenContainerSlot = chosenItemChoice.findContainerSlot(allowCrapple);
      if (chosenContainerSlot == -1) {
         this.swapDelayTimer.reset();
         return;
      }
      if (chosenContainerSlot >= ClientAccess.mc().player.containerMenu.slots.size()) {
         this.swapDelayTimer.reset();
         return;
      }

      boolean canReusePreviousSlot = !(ClientAccess.mc().screen instanceof AbstractContainerScreen)
         || ClientAccess.mc().screen instanceof InventoryScreen;
      if (this.previousSwapSlot != -1 && canReusePreviousSlot
         && menuClass == this.previousMenuClass) {
         int previousSlot = this.previousSwapSlot;
         AbstractContainerMenu previousMenu = ClientAccess.mc().player.containerMenu;
         if (previousSlot >= 0 && previousSlot < previousMenu.slots.size()) {
            Slot previousMenuSlot = previousMenu.getSlot(previousSlot);
            ItemStack previousSlotStack = previousMenuSlot.getItem();
            AbstractContainerMenu chosenMenu = ClientAccess.mc().player.containerMenu;
            Slot chosenMenuSlot = chosenMenu.getSlot(chosenContainerSlot);
            ItemStack chosenSlotStack = chosenMenuSlot.getItem();
            Item previousItem = previousSlotStack.getItem();
            if (chosenSlotStack.is(previousItem)) chosenContainerSlot = this.previousSwapSlot;
         }
      }
      if (chosenContainerSlot == -1) return;

      if (!this.containersSetting.getValue()
         && ClientAccess.mc().screen instanceof AbstractContainerScreen
         && !(ClientAccess.mc().screen instanceof InventoryScreen)) {
         this.swapDelayTimer.reset();
         return;
      }
      NonNullList menuSlots = ClientAccess.mc().player.containerMenu.slots;
      if (chosenContainerSlot >= menuSlots.size()) {
         this.swapDelayTimer.reset();
         return;
      }

      ItemStack carriedStackBeforeSwap = InventoryUtils.getCarriedStack();
      AbstractContainerMenu targetMenu = ClientAccess.mc().player.containerMenu;
      Slot targetSlot = targetMenu.getSlot(chosenContainerSlot);
      ItemStack targetSlotStack = targetSlot.getItem();
      DataComponentType targetFoodComponent = DataComponents.FOOD;
      if (targetSlotStack.has(targetFoodComponent) && !this.tickAllowsSwap) return;

      this.beginInventorySwap();
      boolean swapApplied;
      // A throw between begin/end used to leave click batching enabled forever.
      try {
//#if MC_1_21_11
      if (!carriedStackBeforeSwap.isEmpty()
         && localPlayer.containerMenu == localPlayer.inventoryMenu
         && !InventoryUtils.isInventoryFull()) {
         int emptyContainerSlot = InventoryUtils.findMenuSlot(Items.AIR);
         if (emptyContainerSlot != -1) {
            InventoryUtils.clickSlot(emptyContainerSlot, 0, ClickType.PICKUP);
         }
      }
//#else
      if (!carriedStackBeforeSwap.isEmpty()
         && !InventoryUtils.isInventoryFull()
         && localPlayer.containerMenu == localPlayer.inventoryMenu) {
         int emptyContainerSlot = this.findEmptyInventoryMenuSlot(localPlayer);
         if (emptyContainerSlot != -1) {
            InventoryUtils.clickSlot(emptyContainerSlot, 0, ContainerInput.PICKUP);
         }
      }
//#endif

      Boolean directSwapEnabled = this.directSwapSetting.getValue();
      boolean useDirectSwap = false;
      if (directSwapEnabled) {
         ItemStack carriedStackForDirectSwap = InventoryUtils.getCarriedStack();
         useDirectSwap = carriedStackForDirectSwap.isEmpty();
      }
      if (useDirectSwap) {
         this.previousSwapSlot = chosenContainerSlot;
         MultiPlayerGameMode swapGameMode = ClientAccess.mc().gameMode;
//#if MC_1_21_11
         ClickType swapClick = ClickType.SWAP;
//#else
         ContainerInput swapClick = ContainerInput.SWAP;
//#endif
         LocalPlayer swapPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
         swapGameMode.handleInventoryMouseClick(containerId, chosenContainerSlot, 40, swapClick, swapPlayer);
//#else
         swapGameMode.handleContainerInput(containerId, chosenContainerSlot, 40, swapClick, swapPlayer);
//#endif

         this.swapDelayTimer.reset();
         swapApplied = true;
      } else {
         swapApplied = this.swapSlotToOffhand(chosenContainerSlot);
         if (swapApplied) {
            this.previousSwapSlot = chosenContainerSlot;
         }
      }
      } finally {
         this.endInventorySwap();
      }
      this.previousMenuClass = menuClass;

      if (swapApplied) {
         RECENT_SWAP_TIMER.reset();
      }
      KeyMapping useKey = ClientAccess.mc().options.keyUse;
      if (swapApplied && KeyUtils.isPhysicallyDown(useKey)) {
         DataComponentType swapFoodComponent = DataComponents.FOOD;
         if (targetSlotStack.has(swapFoodComponent)) {
            if (ClientAccess.mc().player.isUsingItem()) {
               if (ClientAccess.mc().player.getUsedItemHand() == InteractionHand.OFF_HAND) {
                  ClientAccess.mc().gameMode.releaseUsingItem(ClientAccess.mc().player);
               }
            }
            MultiPlayerGameMode gameModeForUse = ClientAccess.mc().gameMode;
            LocalPlayer playerForUse = ClientAccess.mc().player;
            InteractionHand offhand = InteractionHand.OFF_HAND;
            gameModeForUse.useItem(playerForUse, offhand);
         }
      }
   }

   private boolean canUseCurrentMenu() {
      if (ClientAccess.mc().screen instanceof CreativeModeInventoryScreen) return false;
      if (this.directSwapSetting.getValue()) return true;
      return ClientAccess.mc().player.inventoryMenu == ClientAccess.mc().player.containerMenu
         && !(ClientAccess.mc().screen instanceof ContainerScreen);
   }
//#if MC_1_21_11
//#else

   private int findEmptyInventoryMenuSlot(LocalPlayer player) {
      AbstractContainerMenu menu = player.inventoryMenu;
      for (int slot = 9; slot <= 44 && slot < menu.slots.size(); slot++) {
         if (menu.getSlot(slot).getItem().isEmpty()) {
            return slot;
         }
      }
      return -1;
   }
//#endif
   private boolean swapSlotToOffhand(int containerSlot) {
      if (ClientAccess.mc().player.containerMenu != ClientAccess.mc().player.inventoryMenu) return false;
      ElapsedTimer delayTimer = this.swapDelayTimer;

      long delayMillis = (this.delaySetting.getValue()).intValue();
      if (!delayTimer.hasElapsed(delayMillis)) return false;
      NonNullList menuSlots = ClientAccess.mc().player.containerMenu.slots;
      int menuSlotCount = menuSlots.size();
      if (menuSlotCount <= 45) return false;
      InventoryUtils.swapSlotsWithPickup(containerSlot, 45);

      this.swapDelayTimer.reset();
      return true;
   }
   private static boolean shouldUseStrictTick() {
      if (RotationManager.isSilentRotationMode()) return false;

      NoSlowModule ns = getNoSlow();
      return ns != null && ns.getStrictInventoryMode() == NoSlowStrictInventoryChoice.GRIM_STRICT;
   }
   private MutableComponent withGameLogTooltip(MutableComponent component) {
      return component.withStyle(style -> style.withHoverEvent(new ShowText(Component.literal("More info in the game log."))));
   }
   @EventHandler(priority = 100)
   private void onClientTick(MinecraftRunTickEvent event) {
      if (shouldUseStrictTick()) return;
      this.tickAllowsSwap = event.hasPendingTicks();
      this.updateOffhand();
   }

   @EventHandler
   private void onUseItemOn(MultiPlayerGameModeUseItemOnEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().gameMode == null) return;
      if (event.getHand() != InteractionHand.MAIN_HAND) return;
      OffhandItemChoice bindChoice = this.applyGappleBind(null);
      if (bindChoice == null) return;

      Item gappleItem = OffhandItemChoice.Gapple.getItem(this.crappleSetting.getValue());
      if (!ClientAccess.mc().player.getOffhandItem().is(gappleItem)) return;

      AntiCheatModule ac = getAntiCheat();
      if (ac != null && ac.is2b2tEnabled()) return;
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      LocalPlayer player = ClientAccess.mc().player;
      InteractionHand offhand = InteractionHand.OFF_HAND;
      gameMode.useItem(player, offhand);
      event.cancel();
   }
   @EventHandler
   private void onPacketReceive(PacketEvent.Receive event) {
      if (this.isWorldUnavailable()) return;
      // PacketEvent.Receive is dispatched from the Netty channel thread. This
      // handler shrinks live inventory stacks and swaps container slots, so it
      // has to run on the client thread like the tick-driven offhand logic.
      if (!ClientAccess.mc().isSameThread()) {
         ClientAccess.mc().execute((Runnable)() -> this.onPacketReceive(event));
         return;
      }
      if (event.getPacket() instanceof ClientboundEntityEventPacket entityEventPacket) {
         if (!this.shouldDiscardTotem()) {
            if (this.canUseCurrentMenu()) {
               if (entityEventPacket.getEntity(ClientAccess.mc().level) == ClientAccess.mc().player) {
                  byte entityEventId = entityEventPacket.getEventId();
                  if (entityEventId == 35) {
                     ItemStack mainhandStack = ClientAccess.mc().player.getMainHandItem();
                     Item mainhandTotemItem = Items.TOTEM_OF_UNDYING;
                     if (mainhandStack.is(mainhandTotemItem)) {
                        LocalPlayer shrinkingPlayer = ClientAccess.mc().player;

                        shrinkingPlayer.getMainHandItem().shrink(1);
                     } else {
                        ItemStack offhandStack = ClientAccess.mc().player.getOffhandItem();
                        Item offhandTotemItem = Items.TOTEM_OF_UNDYING;
                        if (offhandStack.is(offhandTotemItem)) {
                           LocalPlayer shrinkingPlayer = ClientAccess.mc().player;

                           shrinkingPlayer.getOffhandItem().shrink(1);
                        }
                     }

                     this.totemPopTimer.reset();
                     if (!shouldUseStrictTick()) {
                        this.swapToChosenItem();
                     }
                  }
               }
            }
         }
      }
      if (event.getPacket() instanceof ClientboundAddEntityPacket addEntityPacket) {
         if (this.lethalDamageTracker.isLethalCheckEnabled()) {
            if (addEntityPacket.getType() == EntityType.END_CRYSTAL) {
               Vec3 crystalPosition = new Vec3(addEntityPacket.getX(), addEntityPacket.getY(), addEntityPacket.getZ());

               if (this.lethalDamageTracker.isCrystalLethal(crystalPosition)) {
                  if (!shouldUseStrictTick()) {
                     this.swapToChosenItem();
                  }
               }
            }
         }
      }
//#if MC_1_21_11
      if (event.getPacket() instanceof ClientboundPlayerCombatKillPacket killPacket) {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || killPacket.playerId() != player.getId()) {
            return;
         }
         ItemStack offhandStackAtDeath = player.getOffhandItem();
//#else
      if (event.getPacket() instanceof ClientboundPlayerCombatKillPacket killPacket) {
         // The kill packet is broadcast for every player death. Only the local
         // player's death is relevant to totem diagnostics; another player dying
         // while we hold a totem would otherwise produce a false death report.
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || killPacket.playerId() != player.getId()) {
            return;
         }
         ItemStack offhandStackAtDeath = player.getOffhandItem();
//#endif
         Item totemItem = Items.TOTEM_OF_UNDYING;
         if (!offhandStackAtDeath.is(totemItem)) return;
         this.reportDeathDiagnostics();
      }
   }
   private boolean shouldDiscardTotem() {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null || !ac.isToggled()) return false;

      if (ac.forceSuicideSetting == null || !ac.forceSuicideSetting.getValue()) return false;

      return this.itemSetting.getValue() == OffhandItemChoice.Totem;
   }
   private void reportDeathDiagnostics() {
      String moduleName = this.getName();
      int moduleNameHash = moduleName.hashCode();
      int messageId = Math.abs(moduleNameHash) * -1 - 1;
      MessageSignature messageSignature = ChatUtils.createSignature(messageId);

      long millisSinceTotemPop = this.totemPopTimer.elapsedMillis();

      int latencyMillis = ClientContext.serverStateManager.getLatencyMillis();
      if (this.deathReportSent) return;
      String diagnosticText = "Since last pop: %dms. Latency: %dms.".formatted(millisSinceTotemPop, latencyMillis);
      MutableComponent diagnosticComponent = Component.literal(diagnosticText);
      if (latencyMillis <= millisSinceTotemPop) {
         if (millisSinceTotemPop >= 25L) {
            if (this.isServerLagging()) {
               if (millisSinceTotemPop < 200L) {
                  MutableComponent serverLagComponent = Component.literal(" Possible death reasons: Server lag*");
                  Component serverLagReason = this.withGameLogTooltip(serverLagComponent);
                  diagnosticComponent.append(serverLagReason);
                  ChatUtils.MessagePriority serverLagPriority = ChatUtils.MessagePriority.HIGH;
                  ChatUtils.printChat(diagnosticComponent, messageSignature, serverLagPriority);
                  Logger serverLagLogger = ClientAccess.logger;
                  serverLagLogger.warn("*Death was most likely caused by server lagging for too long.");
                  this.deathReportSent = true;
                  return;
               }
            }
            return;
         }
      }

      MutableComponent damageOverrideComponent = Component.literal(" Possible death reasons: Damage override/Lag spike.*");
      Component damageOverrideReason = this.withGameLogTooltip(damageOverrideComponent);
      diagnosticComponent.append(damageOverrideReason);
      ChatUtils.MessagePriority damageOverridePriority = ChatUtils.MessagePriority.HIGH;
      ChatUtils.printChat(diagnosticComponent, messageSignature, damageOverridePriority);
      Logger damageOverrideLogger = ClientAccess.logger;
      damageOverrideLogger.warn("*Death was most likely caused by you taking damage before the server receives the update slot packet, making you die holding a totem client-side.");
      this.deathReportSent = true;
   }
   void endInventorySwap() {
      ClientContext.inventoryStateManager.setClickBatching(false);
      if (!(ClientAccess.mc().screen instanceof AbstractContainerScreen)) {
         ClientContext.inventoryStateManager.close();
      }
   }
   void beginInventorySwap() {
      ClientContext.inventoryStateManager.setClickBatching(true);

      NoSlowModule ns = getNoSlow();
      if (ns != null) {
         ns.prepareForInventoryAction();
      }
   }
   private boolean isServerLagging() {
      int latencyMillis = ClientContext.serverStateManager.getLatencyMillis();
      ServerStateManager packetTimestampTracker = ClientContext.serverStateManager;
      ServerStateManager.PacketActivity anyPacketType = ServerStateManager.PacketActivity.ANY;
      long lastPacketTimestamp = packetTimestampTracker.getLastPacketTime(anyPacketType);
      long timeSinceAnyPacket = System.currentTimeMillis() - lastPacketTimestamp;
      long latencyForComparison = latencyMillis;
      if (timeSinceAnyPacket > latencyForComparison * 2L) return true;

      return !ClientContext.serverStateManager.hasStablePacketFlowFor(500L);
   }
   boolean isFallDistanceSafe() {
      if (!this.lethalSetting.getValue()) return true;

      if (ClientAccess.mc().player.getAbilities().invulnerable) return true;

      if (ClientAccess.mc().player.hasEffect(MobEffects.SLOW_FALLING)) return true;

      NoFallModule nf = getNoFall();
      if (nf != null && nf.isToggled()) return true;
      float trackedDownwardDistance = PlayerStateUtils.getTrackedFallDistance();
      return trackedDownwardDistance < 16.0F;
   }

   @Override
   public boolean isLethalCheckEnabled() {
      ItemStack mainhandStack = ClientAccess.mc().player.getMainHandItem();
      Item totemItem = Items.TOTEM_OF_UNDYING;
      if (mainhandStack.is(totemItem)) return false;

      return this.lethalSetting.getValue();
   }
   private void updateOffhand() {
      if (this.isWorldUnavailable()) return;
      LocalPlayer player = ClientAccess.mc().player;
      if (!player.isAlive()) return;
      if (player.tickCount <= 1) return;

      this.deathReportSent = false;

      this.lethalDamageTracker.update();
      if (this.shouldDiscardTotem()) {
         ItemStack offhandStack = player.getOffhandItem();
         Item totemItem = Items.TOTEM_OF_UNDYING;
         if (offhandStack.is(totemItem) && this.tickAllowsSwap && player.containerMenu == player.inventoryMenu) {
            int discardContainerId = player.containerMenu.containerId;
            MultiPlayerGameMode discardGameMode = ClientAccess.mc().gameMode;
//#if MC_1_21_11
            ClickType discardClickType = ClickType.THROW;
//#else
            ContainerInput discardContainerInput = ContainerInput.THROW;
//#endif
            LocalPlayer playerForDiscard = player;
//#if MC_1_21_11
            discardGameMode.handleInventoryMouseClick(discardContainerId, 45, 1, discardClickType, playerForDiscard);
//#else
            discardGameMode.handleContainerInput(discardContainerId, 45, 1, discardContainerInput, playerForDiscard);
//#endif
         }
         return;
      }
      if (!this.canUseCurrentMenu()) return;
      ElapsedTimer delayTimerForCheck = this.swapDelayTimer;

      long delayMillis = (this.delaySetting.getValue()).intValue();
      if (!delayTimerForCheck.hasElapsed(delayMillis)) return;
      this.swapToChosenItem();
   }
   private static boolean hasMissingArmorPiece(LocalPlayer player) {
      for (ItemStack armorStack : EquipmentUtils.getArmorStacks(player)) {
         if (armorStack.isEmpty()) {
            return true;
         }
      }
      return false;
   }

   private OffhandItemChoice selectOffhandChoice() {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac != null && ac.isToggled()) {
         if (ac.forceSuicideSetting != null && ac.forceSuicideSetting.getValue()) {
            if (this.itemSetting.getValue() != OffhandItemChoice.Totem) return OffhandItemChoice.Crystal;
         }
      }

      boolean useCrapple = this.crappleSetting.getValue();
      OffhandItemChoice selectedChoice = OffhandItemChoice.Totem;

      if (this.lethalDamageTracker.shouldHoldTotem() && this.hasInventoryTotem) return OffhandItemChoice.Totem;
      // ORH AutoTotem "NonFullArmor": a missing armor piece means any hit
      // lands at full force, so keep a totem ready even above the health
      // threshold.
      if (this.nonFullArmorSetting.getValue() && this.hasInventoryTotem
         && hasMissingArmorPiece(ClientAccess.mc().player)) {
         return OffhandItemChoice.Totem;
      }
      float currentHealthWithAbsorption = EntityUtils.getPlayerHealthWithAbsorption();
      Float healthThreshold = this.healthSetting.getValue();
      if (currentHealthWithAbsorption > healthThreshold) {
         if (this.isFallDistanceSafe()) {
            Item configuredItem = this.itemSetting.getValue().getItem(useCrapple);
            Predicate<ItemStack> configuredItemPredicate = stack -> configuredItem != null && stack.is(configuredItem);
            if (InventoryUtils.countItems(configuredItemPredicate) > 0) {
               selectedChoice = this.itemSetting.getValue();
            }
         }
      }

      if (this.elytraSetting.getValue()) {
         if (PlayerStateUtils.isLocalWearingElytra()) selectedChoice = OffhandItemChoice.Totem;
      }
      if (!this.hasInventoryTotem) {
         selectedChoice = this.itemSetting.getValue();
      }
      OffhandItemChoice choiceBeforeGappleBind = selectedChoice;
      return this.applyGappleBind(choiceBeforeGappleBind);
   }
   boolean isMainhandManagingTotemOrFood() {
      MainhandModule mh = getMainhand();
      if (mh == null || !mh.isToggled()) return false;

      if (ClientAccess.mc().player == null) return false;
      int selectedHotbarSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
      if (selectedHotbarSlot != mh.getConfiguredHotbarSlot()) return false;

      ItemStack mainhandStack = ClientAccess.mc().player.getMainHandItem();
      Item totemItem = Items.TOTEM_OF_UNDYING;
      if (mainhandStack.is(totemItem)) return true;
      DataComponentType mainhandFoodComponent = DataComponents.FOOD;
      return mainhandStack.has(mainhandFoodComponent);
   }
   private static void updateTotemAvailability(OffhandModule owner) {
      if (owner.isWorldUnavailable()) return;
      boolean totemFound = false;
      NonNullList inventorySlots = ClientAccess.mc().player.inventoryMenu.slots;
      Iterator slotIterator = inventorySlots.iterator();
      while (slotIterator.hasNext()) {
         ItemStack slotStack = ((Slot)slotIterator.next()).getItem();
         Item totemItem = Items.TOTEM_OF_UNDYING;
         if (slotStack.is(totemItem)) {
            totemFound = true;
            break;
         }
      }
      owner.hasInventoryTotem = totemFound;
   }
   public static void bindModuleConnections(ModuleRegistry modules) {
      autoCrystalModule = (AutoCrystalModule)modules.getModule(
         AutoCrystalModule.class
      );
      offhandModule = (OffhandModule)modules.getModule(
         OffhandModule.class
      );
      noInteractModule = (NoInteractModule)modules.getModule(
         NoInteractModule.class
      );
      antiCheatModule = (AntiCheatModule)modules.getModule(
         AntiCheatModule.class
      );
      noSlowModule = (NoSlowModule)modules.getModule(
         NoSlowModule.class
      );
      mainhandModule = (MainhandModule)modules.getModule(
         MainhandModule.class
      );
      noFallModule = (NoFallModule)modules.getModule(
         NoFallModule.class
      );
      OffhandItemChoice.bindModuleRegistry(modules);
   }
   public OffhandModule() {
      super("Offhand", "Manages your offhand automatically.", ModuleCategory.COMBAT, new String[]{"autototem"});
      this.itemSetting = this.add(new EnumSetting<>("Item", OffhandItemChoice.Totem));
      this.customSetting = this.add(new RegistrySetSetting<>("Custom", BuiltInRegistries.ITEM, new Item[0]));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 25, 0, 500).withUnit("ms"));
      this.healthSetting = this.add(new NumberSetting<>("Health", 16.0F, 0.0F, 36.0F).withUnit("hp"));
      this.lethalSetting = this.add(new BooleanSetting("Lethal", true));
      this.nonFullArmorSetting = this.add(new BooleanSetting("NonFullArmor", false));
      this.elytraSetting = this.add(new BooleanSetting("Elytra", true));
      this.directSwapSetting = this.add(new BooleanSetting("1.17+", true));
      this.containersSetting = this.add(new BooleanSetting("Containers", true));
      this.gappleBindSetting = this.add(new BooleanSetting("GappleBind", true).markVisibilityDependency());
      Predicate<Object> safeVisibility = unused -> {
         Setting<Boolean> gappleBindOption = this.gappleBindSetting;
         return gappleBindOption.isExpanded();
      };
      this.safeSetting = this.add(new NumberSetting<>("Safe", 8.0F, 0.0F, 36.0F, safeVisibility).withUnit("hp"));
      this.safeInBlocksSetting = this.add(new NumberSetting<>("SafeInBlocks", 0.0F, 0.0F, 36.0F).withUnit("hp").dependsOn(this.gappleBindSetting));
      this.axeSetting = this.add(new BooleanSetting("Axe", true).dependsOn(this.gappleBindSetting));
      Predicate<Object> pickaxeVisibility = unused -> {
         Setting<Boolean> gappleBindOption = this.gappleBindSetting;
         return gappleBindOption.isExpanded();
      };
      this.pickaxeSetting = this.add(new BooleanSetting("Pickaxe", true, pickaxeVisibility));
      Predicate<Object> crystalsVisibility = unused -> {
         Setting<Boolean> gappleBindOption = this.gappleBindSetting;
         return gappleBindOption.isExpanded();
      };
      this.crystalsSetting = this.add(new BooleanSetting("Crystals", true, crystalsVisibility));
      this.totemsSetting = this.add(new BooleanSetting("Totems", false).dependsOn(this.gappleBindSetting));
      Predicate<Object> crappleVisibility = unused -> {
         Setting<OffhandItemChoice> itemOption = this.itemSetting;
         return itemOption.getValue() == OffhandItemChoice.Gapple || this.gappleBindSetting.isExpanded();
      };
      this.crappleSetting = this.add(new BooleanSetting("Crapple", false, crappleVisibility));
      this.swapDelayTimer = new ElapsedTimer();
      this.totemPopTimer = new ElapsedTimer();
      this.previousSwapSlot = -1;
      this.lethalDamageTracker = new LethalDamageTracker(this);
      Setting<Boolean> gappleBindOption = this.gappleBindSetting;
      gappleBindOption.setConfigName("GappleBind");
      this.safeSetting.setConfigName("SafeHealth");
      Setting<Set<Item>> customOption = this.customSetting;
      Runnable customItemCallback = () -> {
         RegistrySetSetting<Item> registryOption = (RegistrySetSetting<Item>)customOption;
         if (registryOption.getLastChangedEntry() == null) return;

         (customOption.getValue()).clear();

         (customOption.getValue()).add(((Item)registryOption.getLastChangedEntry()));
      };
      customOption.setChangeCallback(customItemCallback);
      this.safeInBlocksSetting.setBoundaryLabel("None", SettingLabelCondition.MIN);
      this.customSetting.addVisibilityPredicate( unused -> {
         Setting<OffhandItemChoice> itemOption = this.itemSetting;
         return itemOption.getValue() == OffhandItemChoice.Custom;
      });
   }
}

