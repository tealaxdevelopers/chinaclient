package dev.tealaxdev.china.client.bootstrap;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.DiscordModule;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.combat.ArrowsModule;
import dev.tealaxdev.china.client.modules.combat.AutoClickerModule;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.combat.NoHitDelayModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.exploit.ReachModule;
import dev.tealaxdev.china.client.modules.exploit.TridentModule;
import dev.tealaxdev.china.client.modules.misc.AntiQuitModule;
import dev.tealaxdev.china.client.modules.misc.SwingModule;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.EntityControlModule;
import dev.tealaxdev.china.client.modules.movement.FastClimbModule;
import dev.tealaxdev.china.client.modules.movement.FastWebModule;
import dev.tealaxdev.china.client.modules.movement.HighJumpModule;
import dev.tealaxdev.china.client.modules.movement.JesusModule;
import dev.tealaxdev.china.client.modules.movement.NoJumpDelayModule;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.modules.movement.SprintModule;
import dev.tealaxdev.china.client.modules.movement.VelocityModule;
import dev.tealaxdev.china.client.modules.player.AutoEatModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.player.ScaffoldModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.render.GlintModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.TooltipsModule;

/**
 * Module references shared between bootstrap code and mixins.
 *
 * <p>Mixin copies private static members declared in a mixin into the target
 * class. Writing such a member from ordinary code would update the copy left
 * on the mixin class instead of the copy read by injected methods. Keeping the
 * references in this plain class makes both sides use the same fields.
 */
public final class MixinModuleBindings {
   // Written once from initializeClient() but read from the render, packet and
   // worker threads. volatile publishes the fully constructed module instances.
   public static volatile NoSlowModule noslow = ClientContext.getModule(NoSlowModule.class);
   public static volatile TooltipsModule tooltipsModule = ClientContext.getModule(TooltipsModule.class);
   public static volatile NoSlowModule noSlowModule = ClientContext.getModule(NoSlowModule.class);
   public static volatile ElytraFlyModule elytraFlyModule = ClientContext.getModule(ElytraFlyModule.class);
   public static volatile FreecamModule freecamModule = ClientContext.getModule(FreecamModule.class);
   public static volatile VelocityModule velocityModule = ClientContext.getModule(VelocityModule.class);
   public static volatile FreeLookModule freelook = ClientContext.getModule(FreeLookModule.class);
   public static volatile NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   public static volatile AmbienceModule ambience = ClientContext.getModule(AmbienceModule.class);
   public static volatile ElytraFlyModule efly = ClientContext.getModule(ElytraFlyModule.class);
   public static volatile NoJumpDelayModule noJumpDelayModule = ClientContext.getModule(NoJumpDelayModule.class);
   public static volatile JesusModule jesusModule = ClientContext.getModule(JesusModule.class);
   public static volatile SwingModule swing = ClientContext.getModule(SwingModule.class);
   public static volatile FastClimbModule fastClimbModule = ClientContext.getModule(FastClimbModule.class);
   public static volatile HighJumpModule highJumpModule = ClientContext.getModule(HighJumpModule.class);
   public static volatile ReachModule reach = ClientContext.getModule(ReachModule.class);
   public static volatile EntityControlModule entityControlModule = ClientContext.getModule(EntityControlModule.class);
   public static volatile UIModule uiModule = ClientContext.getModule(UIModule.class);
   public static volatile MultiTaskModule multiTaskModule = ClientContext.getModule(MultiTaskModule.class);
   public static volatile AutoEatModule autoEatModule = ClientContext.getModule(AutoEatModule.class);
   public static volatile AntiQuitModule antiQuitModule = ClientContext.getModule(AntiQuitModule.class);
   public static volatile NoHitDelayModule noHitDelayModule = ClientContext.getModule(NoHitDelayModule.class);
   public static volatile AutoClickerModule autoClickerModule = ClientContext.getModule(AutoClickerModule.class);
   public static volatile ArrowsModule arrowsModule = ClientContext.getModule(ArrowsModule.class);
   public static volatile AutoCrystalModule autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
   public static volatile DiscordModule discordModule = ClientContext.getModule(DiscordModule.class);
   public static volatile FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   public static volatile GlintModule glintModule = ClientContext.getModule(GlintModule.class);
   public static volatile ChamsModule chamsGlintModule = ClientContext.getModule(ChamsModule.class);
   public static volatile ScaffoldModule scaffoldModule = ClientContext.getModule(ScaffoldModule.class);
   public static volatile SpeedMineModule speedMineModule = ClientContext.getModule(SpeedMineModule.class);
   public static volatile SprintModule sprintModule = ClientContext.getModule(SprintModule.class);
   public static volatile ReachModule reachModule = ClientContext.getModule(ReachModule.class);
   public static volatile FastWebModule fastWebModule = ClientContext.getModule(FastWebModule.class);
   public static volatile TridentModule tridentModule = ClientContext.getModule(TridentModule.class);
   public static volatile ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);

   private MixinModuleBindings() {
   }

   public static void bind(ModuleRegistry moduleRegistry) {
      noslow = (NoSlowModule)moduleRegistry.getModule(NoSlowModule.class);
      tooltipsModule = (TooltipsModule)moduleRegistry.getModule(TooltipsModule.class);
      noSlowModule = (NoSlowModule)moduleRegistry.getModule(NoSlowModule.class);
      elytraFlyModule = (ElytraFlyModule)moduleRegistry.getModule(ElytraFlyModule.class);
      freecamModule = (FreecamModule)moduleRegistry.getModule(FreecamModule.class);
      velocityModule = (VelocityModule)moduleRegistry.getModule(VelocityModule.class);
      freelook = (FreeLookModule)moduleRegistry.getModule(FreeLookModule.class);
      noRenderModule = (NoRenderModule)moduleRegistry.getModule(NoRenderModule.class);
      ambience = (AmbienceModule)moduleRegistry.getModule(AmbienceModule.class);
      efly = (ElytraFlyModule)moduleRegistry.getModule(ElytraFlyModule.class);
      noJumpDelayModule = (NoJumpDelayModule)moduleRegistry.getModule(NoJumpDelayModule.class);
      jesusModule = (JesusModule)moduleRegistry.getModule(JesusModule.class);
      swing = (SwingModule)moduleRegistry.getModule(SwingModule.class);
      fastClimbModule = (FastClimbModule)moduleRegistry.getModule(FastClimbModule.class);
      highJumpModule = (HighJumpModule)moduleRegistry.getModule(HighJumpModule.class);
      reach = (ReachModule)moduleRegistry.getModule(ReachModule.class);
      entityControlModule = (EntityControlModule)moduleRegistry.getModule(EntityControlModule.class);
      uiModule = (UIModule)moduleRegistry.getModule(UIModule.class);
      multiTaskModule = (MultiTaskModule)moduleRegistry.getModule(MultiTaskModule.class);
      autoEatModule = (AutoEatModule)moduleRegistry.getModule(AutoEatModule.class);
      antiQuitModule = (AntiQuitModule)moduleRegistry.getModule(AntiQuitModule.class);
      noHitDelayModule = (NoHitDelayModule)moduleRegistry.getModule(NoHitDelayModule.class);
      autoClickerModule = (AutoClickerModule)moduleRegistry.getModule(AutoClickerModule.class);
      arrowsModule = (ArrowsModule)moduleRegistry.getModule(ArrowsModule.class);
      autoCrystalModule = (AutoCrystalModule)moduleRegistry.getModule(AutoCrystalModule.class);
      discordModule = (DiscordModule)moduleRegistry.getModule(DiscordModule.class);
      freecam = (FreecamModule)moduleRegistry.getModule(FreecamModule.class);
      glintModule = (GlintModule)moduleRegistry.getModule(GlintModule.class);
      chamsGlintModule = (ChamsModule)moduleRegistry.getModule(ChamsModule.class);
      scaffoldModule = (ScaffoldModule)moduleRegistry.getModule(ScaffoldModule.class);
      speedMineModule = (SpeedMineModule)moduleRegistry.getModule(SpeedMineModule.class);
      sprintModule = (SprintModule)moduleRegistry.getModule(SprintModule.class);
      reachModule = (ReachModule)moduleRegistry.getModule(ReachModule.class);
      fastWebModule = (FastWebModule)moduleRegistry.getModule(FastWebModule.class);
      tridentModule = (TridentModule)moduleRegistry.getModule(TridentModule.class);
      chamsModule = (ChamsModule)moduleRegistry.getModule(ChamsModule.class);
   }

   public static AmbienceModule getAmbienceModule() {
      if (ambience == null) {
         ambience = ClientContext.getModule(AmbienceModule.class);
      }
      return ambience;
   }
}
