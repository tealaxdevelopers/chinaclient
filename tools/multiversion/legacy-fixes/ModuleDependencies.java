/*
 * ÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇ
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇÔöÇ
 */

package dev.tealaxdev.china.client.bootstrap;

import dev.tealaxdev.china.client.utils.world.BlockBreakTracker;
import dev.tealaxdev.china.client.utils.inventory.ChestSearchController;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.client.BaritoneModule;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.combat.AnchorAuraModule;
import dev.tealaxdev.china.client.modules.combat.AntiFeetPlaceModule;
import dev.tealaxdev.china.client.modules.combat.AntiPhaseModule;
import dev.tealaxdev.china.client.modules.combat.AuraModule;
import dev.tealaxdev.china.client.modules.combat.AutoArmorModule;
import dev.tealaxdev.china.client.modules.combat.AutoClickerModule;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.combat.AutoDropModule;
import dev.tealaxdev.china.client.modules.combat.AutoExpModule;
import dev.tealaxdev.china.client.modules.combat.AutoLogModule;
import dev.tealaxdev.china.client.modules.combat.AutoMaceModule;
import dev.tealaxdev.china.client.modules.combat.AutoMineModule;
import dev.tealaxdev.china.client.modules.combat.AutoTrapModule;
import dev.tealaxdev.china.client.modules.combat.BlockerModule;
import dev.tealaxdev.china.client.modules.combat.CriticalsModule;
import dev.tealaxdev.china.client.modules.combat.FeetPlaceModule;
import dev.tealaxdev.china.client.modules.combat.KeyPearlModule;
import dev.tealaxdev.china.client.modules.combat.MainhandModule;
import dev.tealaxdev.china.client.modules.combat.OffhandModule;
import dev.tealaxdev.china.client.modules.combat.PlainHoleFillPolicy;
import dev.tealaxdev.china.client.modules.combat.PusherModule;
import dev.tealaxdev.china.client.modules.combat.WebAuraModule;
import dev.tealaxdev.china.client.modules.exploit.ChorusControlModule;
import dev.tealaxdev.china.client.modules.exploit.FastLatencyModule;
import dev.tealaxdev.china.client.modules.exploit.PhaseModule;
import dev.tealaxdev.china.client.modules.exploit.ReachModule;
import dev.tealaxdev.china.client.modules.exploit.RocketExtenderModule;
import dev.tealaxdev.china.client.modules.exploit.TimerModule;
import dev.tealaxdev.china.client.modules.misc.AutoSignModule;
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
import dev.tealaxdev.china.client.modules.misc.MiddleClickModule;
import dev.tealaxdev.china.client.modules.movement.AutoWalkModule;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.FastClimbModule;
import dev.tealaxdev.china.client.modules.movement.FastFallModule;
import dev.tealaxdev.china.client.modules.movement.FastSwimModule;
import dev.tealaxdev.china.client.modules.movement.FastWebModule;
import dev.tealaxdev.china.client.modules.movement.FireworksModule;
import dev.tealaxdev.china.client.modules.movement.HighJumpModule;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.modules.movement.ObstaclePasserModule;
import dev.tealaxdev.china.client.modules.movement.SpeedModule;
import dev.tealaxdev.china.client.modules.movement.SprintModule;
import dev.tealaxdev.china.client.modules.movement.StepModule;
import dev.tealaxdev.china.client.modules.movement.VelocityModule;
import dev.tealaxdev.china.client.modules.movement.WarpModule;
import dev.tealaxdev.china.client.modules.player.AutoToolModule;
import dev.tealaxdev.china.client.modules.player.ChestStealerModule;
import dev.tealaxdev.china.client.modules.player.FastPlaceModule;
import dev.tealaxdev.china.client.modules.player.FreecamInput;
import dev.tealaxdev.china.client.modules.player.InventorySorterModule;
import dev.tealaxdev.china.client.modules.player.NukerModule;
import dev.tealaxdev.china.client.modules.player.ReplenishModule;
import dev.tealaxdev.china.client.modules.player.ScaffoldModule;
import dev.tealaxdev.china.client.modules.player.SourceFillModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.modules.render.ESPModule;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.render.HighlightModule;
import dev.tealaxdev.china.client.modules.render.HitmarkerModule;
import dev.tealaxdev.china.client.modules.render.LogoutSpotsModule;
import dev.tealaxdev.china.client.modules.render.NameTagsModule;
import dev.tealaxdev.china.client.modules.render.ParticlesModule;
import dev.tealaxdev.china.client.modules.render.ProjectileTrajectorySimulator;
import dev.tealaxdev.china.client.modules.render.SearchModule;
import dev.tealaxdev.china.client.modules.render.ShaderModule;
import dev.tealaxdev.china.client.modules.render.SkeletonModule;
import dev.tealaxdev.china.client.modules.render.TracersModule;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.mixin.BlockMixin;
import dev.tealaxdev.china.mixin.BundleContentsMixin;
import dev.tealaxdev.china.mixin.EntityMixin;
import dev.tealaxdev.china.mixin.HoneyBlockMixin;
import dev.tealaxdev.china.mixin.LevelMixin;
import dev.tealaxdev.china.mixin.LiquidBlockMixin;
import dev.tealaxdev.china.mixin.LivingEntityMixin;
import dev.tealaxdev.china.mixin.MaterialMixin;
import dev.tealaxdev.china.mixin.MinecraftMixin;
import dev.tealaxdev.china.mixin.MobMixin;
import dev.tealaxdev.china.mixin.PlayerMixin;
import dev.tealaxdev.china.mixin.RenderTypeColorMixin;
import dev.tealaxdev.china.mixin.SlimeBlockMixin;
import dev.tealaxdev.china.mixin.SweetBerryBushBlockMixin;
import dev.tealaxdev.china.mixin.TextureTransformMixin;
import dev.tealaxdev.china.mixin.TridentItemMixin;
import dev.tealaxdev.china.mixin.WebBlockMixin;
import java.util.Objects;

public final class ModuleDependencies {
   private ModuleDependencies() {}

   public static void bind(ModuleRegistry registry) {
      Objects.requireNonNull(registry, "Module manager is not initialized");
      bindMinecraftHooks(registry);
      ServerStateManager.bindModules(registry);
      BlockBreakTracker.bindModules(registry);
      RotationManager.bindReferencedModules(registry);
      SprintModule.bindReferencedModules(registry);
      ColorSetting.bindModuleRegistry(registry);
      CriticalsModule.bindModules(registry);
      HighlightModule.bindModuleDependencies(registry);
      AuraModule.bindModuleRegistry(registry);
      ScaffoldModule.bindReferencedModules(registry);
      NoSlowModule.bindReferencedModules(registry);
      VelocityModule.bindModules(registry);
      OffhandModule.bindModuleConnections(registry);
      SpeedModule.bindReferencedModules(registry);
      StepModule.bindReferencedModules(registry);
      ESPModule.bindModules(registry);
      MiddleClickModule.bindReferencedModules(registry);
      TimerModule.bindReferencedModules(registry);
      AutoLogModule.bindModules(registry);
      FastPlaceModule.bindModules(registry);
      ElytraFlyModule.bindModuleReferences(registry);
      AutoWalkModule.bindReferencedModules(registry);
      AnchorAuraModule.bindReferencedModules(registry);
      PlacementModule.bindModules(registry);
      FeetPlaceModule.bindReferencedModules(registry);
      FastFallModule.bindReferencedModules(registry);
      ReplenishModule.bindModules(registry);
      PlainHoleFillPolicy.connectSpeedMineModule(registry);
      AutoTrapModule.bindReferencedModules(registry);
      AutoCrystalModule.bindReferencedModules(registry);
      SpeedMineModule.bindModules(registry);
      AutoExpModule.bindReferencedModules(registry);
      BetterChatModule.bindReferencedModules(registry);
      HUDModule.bindReferencedModules(registry);
      ChamsModule.bindReferencedModules(registry);
      NameTagsModule.bindReferencedModules(registry);
      KeyPearlModule.bindReferencedModules(registry);
      ChestSearchController.bindReferencedModules(registry);
      ShaderModule.bindModules(registry);
      HitmarkerModule.bindCrosshair(registry);
      SearchModule.bindModules(registry);
      AutoArmorModule.bindModuleRegistry(registry);
      NukerModule.bindReferencedModules(registry);
      LogoutSpotsModule.bindFontsModule(registry);
      ChorusControlModule.bindModules(registry);
      FastSwimModule.bindReferencedModules(registry);
      SkeletonModule.bindModuleDependencies(registry);
      BlockerModule.bindReferencedModules(registry);
      WarpModule.bindReferencedModules(registry);
      AutoToolModule.bindModules(registry);
      ParticlesModule.bindColorsModule(registry);
      FreecamInput.bindModules(registry);
      TracersModule.bindReferencedModules(registry);
      FreeLookModule.bindReferencedModules(registry);
      ProjectileTrajectorySimulator.bindModules(registry);
      ReachModule.bindModuleDependencies(registry);
      WebAuraModule.bindModules(registry);
      ChestStealerModule.bindReferencedModules(registry);
      FastLatencyModule.bindReferencedModules(registry);
      AntiCheatModule.bindReferencedModules(registry);
      FastWebModule.bindModules(registry);
      RocketExtenderModule.bindReferencedModules(registry);
      ColorsModule.bindSearchModule(registry);
      AutoDropModule.bindModules(registry);
      PhaseModule.bindReferencedModules(registry);
      AutoMineModule.bindReferencedModules(registry);
      AutoSignModule.bindModules(registry);
      PusherModule.bindModules(registry);
      dev.tealaxdev.china.client.modules.combat.PistonCrystalModule.bindModules(registry);
      AutoClickerModule.bindModules(registry);
      FireworksModule.bindModules(registry);
      HighJumpModule.bindReferencedModules(registry);
      MainhandModule.bindModuleConnections(registry);
      AntiPhaseModule.bindMultiTaskModule(registry);
      FastClimbModule.bindModules(registry);
      SourceFillModule.bindModuleReferences(registry);
      InventorySorterModule.bindModules(registry);
      AutoMaceModule.bindReferencedModules(registry);
      AntiFeetPlaceModule.bindModules(registry);
      BaritoneModule.bindModuleDependencies(registry);
      ObstaclePasserModule.bindModules(registry);
   }

   private static void bindMinecraftHooks(ModuleRegistry registry) {
      // Direct calls into the mixin classes; no Mixin @Invoker indirection.
      BlockMixin.cnclient$bindBlockModules(registry);
      LiquidBlockMixin.cnclient$bindLiquidBlockModules(registry);
      WebBlockMixin.cnclient$bindWebBlockModules(registry);
      SlimeBlockMixin.cnclient$bindSlimeBlockModules(registry);
      SweetBerryBushBlockMixin.cnclient$bindSweetBerryBushBlockModules(registry);
      HoneyBlockMixin.cnclient$bindHoneyBlockModules(registry);
      MinecraftMixin.cnclient$bindMinecraftModules(registry);
      BundleContentsMixin.cnclient$bindBundleContentsModules(registry);
      LevelMixin.cnclient$bindLevelModules(registry);
      EntityMixin.cnclient$bindEntityModules(registry);
      LivingEntityMixin.cnclient$bindLivingEntityModules(registry);
      TridentItemMixin.cnclient$bindTridentItemModules(registry);
      TextureTransformMixin.cnclient$bindTextureTransformModules(registry);
      RenderTypeColorMixin.cnclient$bindRenderTypeColorModules(registry);
      MaterialMixin.cnclient$bindMaterialModules(registry);
      MobMixin.cnclient$bindMobModules(registry);
      PlayerMixin.cnclient$bindPlayerModules(registry);
   }
}
