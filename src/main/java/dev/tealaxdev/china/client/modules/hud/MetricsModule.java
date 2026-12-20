package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.FrameTiming;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.HudAnchor;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public class MetricsModule extends HudWidgetModule {
   private final Setting<Boolean> speedSetting;
   private final Setting<Boolean> bpsSetting;
   private final Setting<Boolean> tpsSetting;
   private final Setting<Boolean> pingSetting;
   private final Setting<Boolean> fpsSetting;
   private final Setting<Boolean> serverBrandSetting;
   private final Setting<Boolean> durabilitySetting;
   private final Setting<Boolean> shulkersSetting;
   private final Setting<Boolean> chestSetting;
   private final Setting<Boolean> doubleChestSetting;
   private final List<HudTextRow> metricRows;
   private Component cachedDurabilityText;
   private int chestAndBarrelCount;
   private int shulkerCount;

   private static Component formatStackDurability(ItemStack stack) {
      int maximumDamage = stack.getMaxDamage();
      if (maximumDamage <= 0) {
         // Not damageable: the division below would produce NaN.
         return Component.empty();
      }
      int remainingDurability = maximumDamage - stack.getDamageValue();
      float remainingFraction = (float)remainingDurability / maximumDamage;
      Color durabilityColor = ColorUtils.redToGreen(remainingFraction);
      int textColor = durabilityColor.hashCode();
      String text = String.valueOf(remainingDurability);
      MutableComponent component = Component.literal(text);
      int colorArgument = textColor;
      return component.withColor(colorArgument);
   }

   private Component getHeldItemDurability() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return Component.empty();
      }
      ItemStack heldStack = player.getMainHandItem();

      Component durabilityText = formatStackDurability(heldStack);
      if (heldStack.getMaxDamage() == 0 && this.cachedDurabilityText != null) {
         return this.cachedDurabilityText;
      }

      this.cachedDurabilityText = durabilityText;
      return durabilityText;
   }


   @Override
   public void onEnable() {
      this.metricRows.clear();
      List<HudTextRow> rowsForRegistration = this.metricRows;
      HudTextRow speedRow = new HudTextRow(() -> {
         Setting<Boolean> bpsOptionForSuffix = this.bpsSetting;
         Boolean useBpsSuffix = bpsOptionForSuffix.getValue();
         return formatSpeedMetric(this, useBpsSuffix);
      }, this.speedSetting::getValue);
      HudTextRow tpsRow = new HudTextRow(() -> {

         Object[] formatArguments = new Object[2];
         formatArguments[0] = ChatFormatting.WHITE;
         ServerStateManager networkTracker = ClientContext.serverStateManager;

         float ticksPerSecond = networkTracker.getTickRate();
         formatArguments[1] = ticksPerSecond;
         String format = "TPS %s%.2f";
         String formattedText = format.formatted(formatArguments);
         String text = formattedText.replace(",", ".");
         return Component.literal(text);
      }, this.tpsSetting::getValue);
      HudTextRow pingRow = new HudTextRow(() -> {

         Object[] formatArguments = new Object[2];
         formatArguments[0] = ChatFormatting.WHITE;
         ServerStateManager networkTracker = ClientContext.serverStateManager;

         int pingMillis = networkTracker.getLatencyMillis();
         formatArguments[1] = pingMillis;
         String format = "Ping %s%dms";
         String text = format.formatted(formatArguments);
         return Component.literal(text);
      }, this.pingSetting::getValue);
      HudTextRow fpsRow = new HudTextRow(() -> {

         Object[] formatArguments = new Object[2];
         formatArguments[0] = ChatFormatting.WHITE;
         FrameTiming frameTiming = ClientContext.frameTiming;

         int framesPerSecond = frameTiming.getFramesPerSecond();
         formatArguments[1] = framesPerSecond;
         String format = "FPS %s%d";
         String text = format.formatted(formatArguments);
         return Component.literal(text);
      }, this.fpsSetting::getValue);
      HudTextRow serverBrandRow = new HudTextRow(() -> {

         Object[] formatArguments = new Object[2];
         formatArguments[0] = ChatFormatting.WHITE;
         LocalPlayer playerForBrand = ClientAccess.mc().player;
         if (playerForBrand == null || playerForBrand.connection == null) {
            return Component.literal("ServerBrand ");
         }
         ClientPacketListener connection = playerForBrand.connection;
         formatArguments[1] = connection.serverBrand();
         String format = "ServerBrand %s%s";
         String text = format.formatted(formatArguments);
         return Component.literal(text);
      }, this.serverBrandSetting::getValue);
      HudTextRow durabilityRow = new HudTextRow(
         () -> formatDurabilityMetric(this),
         () -> {
            Setting<Boolean> durabilityOption = this.durabilitySetting;
            Boolean showDurability = durabilityOption.getValue();
            if (!showDurability) {
               return false;
            }
            LocalPlayer player = ClientAccess.mc().player;
            if (player == null) {
               return false;
            }
            ItemStack heldStack = player.getMainHandItem();
            return heldStack.isDamageableItem();
         }
      );
      HudTextRow chestRow = new HudTextRow(() -> {

         Object[] formatArguments = new Object[2];
         formatArguments[0] = ChatFormatting.WHITE;
         int count = this.chestAndBarrelCount;
         formatArguments[1] = count;
         String format = "Chests %s%d";
         String text = format.formatted(formatArguments);
         return Component.literal(text);
      }, this.chestSetting::getValue);
      HudTextRow shulkerRow = new HudTextRow(() -> {

         Object[] formatArguments = new Object[2];
         formatArguments[0] = ChatFormatting.WHITE;
         int count = this.shulkerCount;
         formatArguments[1] = count;
         String format = "Shulkers %s%d";
         String text = format.formatted(formatArguments);
         return Component.literal(text);
      }, this.shulkersSetting::getValue);

      rowsForRegistration.addAll(List.of(speedRow, tpsRow, pingRow, fpsRow, serverBrandRow, durabilityRow, chestRow, shulkerRow));
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent ignoredEvent) {
      List<HudTextRow> rowsToSort = this.metricRows;
      Function<HudTextRow, Float> metricWidth = row -> {
         FontRenderer textRenderer = FontRenderer.INSTANCE;
         return measureMetricWidth(textRenderer, row);
      };

      Comparator<HudTextRow> metricComparator = Comparator.comparing(metricWidth);

      rowsToSort.sort(metricComparator);
      this.shulkerCount = this.chestAndBarrelCount = 0;
      WorldStateManager worldTracker = ClientContext.worldStateManager;
      countContainers(this, worldTracker);
   }

   private static Component formatSpeedMetric(MetricsModule owner, boolean useBpsSuffix) {
      String speedTemplate = "Speed %s%.2f" + (useBpsSuffix ? "b/s" : "km/h");

      Object[] formatArguments = new Object[2];
      formatArguments[0] = ChatFormatting.WHITE;
      double displaySpeed = ClientContext.movementSpeedTracker.getDisplaySpeed();
      Setting<Boolean> bpsOptionForValue = owner.bpsSetting;
      Boolean useBpsValue = bpsOptionForValue.getValue();
      double unitDivisor;
      if (useBpsValue) {

         unitDivisor = 3.6D;
      } else {

         unitDivisor = 1.0D;
      }

      double speedValue = displaySpeed / unitDivisor;
      formatArguments[1] = speedValue;
      String formattedText = speedTemplate.formatted(formatArguments);
      String text = formattedText.replace(",", ".");
      return Component.literal(text);
   }

   private static Component formatDurabilityMetric(MetricsModule owner) {
      String label = "Durability ";
      MutableComponent labelComponent = Component.literal(label);

      Component durabilityText = owner.getHeldItemDurability();
      return labelComponent.append(durabilityText);
   }

   private static float measureMetricWidth(FontRenderer textRenderer, HudTextRow row) {
      Component rowText = row.getText();
      return -textRenderer.getWidth(rowText.getString());
   }

   private static void countContainers(MetricsModule owner, WorldStateManager worldTracker) {
      Setting<Boolean> doubleChestOption = owner.doubleChestSetting;
      boolean combineChestPairs = doubleChestOption.getValue();
      int chestAndBarrelCount = 0;
      int shulkerCount = 0;
      for (BlockEntity blockEntity : worldTracker.getBlockEntities()) {
         if (blockEntity instanceof ChestBlockEntity) {
            // A double chest is two block entities. Count its RIGHT half as
            // part of the LEFT one instead of halving every chest and barrel
            // afterwards, which also undercounted single chests and barrels.
            ChestType chestType = blockEntity.getBlockState().hasProperty(ChestBlock.TYPE)
               ? blockEntity.getBlockState().getValue(ChestBlock.TYPE)
               : ChestType.SINGLE;
            if (!combineChestPairs || chestType != ChestType.RIGHT) {
               chestAndBarrelCount++;
            }
         } else if (blockEntity instanceof BarrelBlockEntity) {
            chestAndBarrelCount++;
         } else if (blockEntity instanceof ShulkerBoxBlockEntity) {
            shulkerCount++;
         }
      }
      owner.chestAndBarrelCount = chestAndBarrelCount;
      owner.shulkerCount = shulkerCount;
   }

   private static String[] createAliases() {
      String[] aliases = new String[2];
      aliases[0] = "infohud";
      aliases[1] = "info";
      return aliases;
   }

   public MetricsModule() {
      super("Metrics", createAliases());

      this.speedSetting = this.add(new BooleanSetting("Speed", true).markVisibilityDependency());
      this.bpsSetting = this.add(new BooleanSetting("BPS", false).dependsOn(new Setting<?>[]{this.speedSetting}));
      this.tpsSetting = this.add(new BooleanSetting("TPS", true));
      this.pingSetting = this.add(new BooleanSetting("Ping", true));
      this.fpsSetting = this.add(new BooleanSetting("FPS", true));
      this.serverBrandSetting = this.add(new BooleanSetting("ServerBrand", true));
      this.durabilitySetting = this.add(new BooleanSetting("Durability", false));
      this.shulkersSetting = this.add(new BooleanSetting("Shulkers", false));
      this.chestSetting = this.add(new BooleanSetting("Chest", false).markVisibilityDependency());
      this.doubleChestSetting = this.add(new BooleanSetting("Double", false).dependsOn(new Setting<?>[]{this.chestSetting}));
      this.metricRows = new ArrayList<>();
      this.setRenderer(
         new HudTextListRenderer(this, this.metricRows)
      );

      this.getRenderer()
         .setAnchor(HudAnchor.BOTTOM_RIGHT);
   }
}
