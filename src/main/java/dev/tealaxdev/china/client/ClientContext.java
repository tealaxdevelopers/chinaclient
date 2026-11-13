/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client;

import dev.tealaxdev.china.client.gui.screens.ClickGuiScreen;
import dev.tealaxdev.china.client.gui.screens.HudEditorScreen;
import dev.tealaxdev.china.client.integrations.baritone.BaritoneBridge;
import dev.tealaxdev.china.client.integrations.xaero.WaypointAdapter;
import dev.tealaxdev.china.client.managers.AliasRegistry;
import dev.tealaxdev.china.client.managers.AutoPresetRegistry;
import dev.tealaxdev.china.client.managers.BlockColorRegistry;
import dev.tealaxdev.china.client.managers.ChatFilterRegistry;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.managers.CrystalInteractionManager;
import dev.tealaxdev.china.client.managers.GlintRegistry;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.managers.HudModuleRegistry;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.managers.KitRegistry;
import dev.tealaxdev.china.client.managers.MacroRegistry;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.managers.MovementPredictionManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.managers.SoundManager;
import dev.tealaxdev.china.client.managers.StashRegistry;
import dev.tealaxdev.china.client.managers.SwingInteractionManager;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.managers.TickRateController;
import dev.tealaxdev.china.client.managers.TradeRegistry;
import dev.tealaxdev.china.client.managers.WaypointRegistry;
import dev.tealaxdev.china.client.managers.WebhookManager;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.render.FeatureBoxRenderer;
import dev.tealaxdev.china.client.render.text.LanguageTable;
import dev.tealaxdev.china.client.utils.FrameTiming;
import dev.tealaxdev.china.client.utils.combat.TotemPopTracker;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.utils.movement.MovementSpeedTracker;
import dev.tealaxdev.china.client.utils.world.BlockBreakTracker;
import dev.tealaxdev.china.client.utils.world.MapDataCache;
import java.util.Objects;

public final class ClientContext {
   public static TickRateController tickRateController;
   public static ConfigurationManager configurationManager;
   public static RotationManager rotationManager;
   public static volatile ModuleRegistry moduleRegistry;
   public static CommandRegistry commandRegistry;
   public static FrameTiming frameTiming;
   public static ServerStateManager serverStateManager;
   public static SocialRegistry socialRegistry;
   public static WaypointRegistry waypointRegistry;
   public static HoleManager holeManager;
   public static SoundManager soundManager;
   public static MacroRegistry macroRegistry;
   public static InventoryStateManager inventoryStateManager;
   public static MovementPredictionManager movementPredictionManager;
   public static TotemPopTracker totemPopTracker;
   public static MovementSpeedTracker movementSpeedTracker;
   public static PlayerStateTracker playerStateTracker;
   public static FeatureBoxRenderer featureBoxRenderer;
   public static TickRateController.PlayerTicks playerTickController;
   public static StashRegistry stashRegistry;
   public static TaskScheduler taskScheduler;
   public static HudModuleRegistry hudModuleRegistry;
   public static WebhookManager webhookManager;
   public static WorldStateManager worldStateManager;
   public static CrystalInteractionManager crystalInteractionManager;
   public static MapDataCache mapDataCache;
   public static KitRegistry kitRegistry;
   public static AliasRegistry aliasRegistry;
   public static ChatFilterRegistry chatFilterRegistry;
   public static GlintRegistry glintRegistry;
   public static BlockBreakTracker blockBreakTracker;
   public static ShaderRegistry shaderRegistry;
   public static TradeRegistry tradeRegistry;
   public static BlockColorRegistry blockColorRegistry;
   public static AutoPresetRegistry autoPresetRegistry;
   public static InputOverrideManager inputOverrides;
   public static LanguageTable languageTable;
   public static SwingInteractionManager swingManager;
   public static BaritoneBridge baritoneBridge;
   public static WaypointAdapter waypointAdapter;
   public static ClickGuiScreen clickGui;
   private static HudEditorScreen hudEditor;

   private ClientContext() {
   }

   public static <T extends Module> T getModule(Class<T> moduleType) {
      Objects.requireNonNull(moduleType, "Module type");
      ModuleRegistry registry = moduleRegistry;
      return registry == null ? null : moduleType.cast(registry.getModule(moduleType));
   }

   public static ClickGuiScreen getClickGui() {
      if (clickGui == null) {
         clickGui = new ClickGuiScreen();
      }

      return clickGui;
   }

   public static HudEditorScreen getHudEditor() {
      if (hudEditor == null) {
         hudEditor = new HudEditorScreen();
      }

      return hudEditor;
   }
}
