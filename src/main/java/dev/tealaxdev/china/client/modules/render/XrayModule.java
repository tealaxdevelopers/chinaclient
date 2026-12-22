package dev.tealaxdev.china.client.modules.render;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.render.IrisShaderBridge;
import dev.tealaxdev.china.client.render.GameOptionsOverrides;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class XrayModule extends Module {
   private static final long SHADER_PACK_CACHE_MILLIS = 500L;
   private static XrayModule instance;
   private final Setting<Set<Block>> blocksSetting;
   private final Setting<ListFilterMode> selectionSetting;
   public final Setting<Integer> alphaSetting;
   private final Setting<Boolean> bypassSetting;
   private double previousGamma;
   // Read from the chunk-meshing workers (shouldHideUnselectedBlocks runs per
   // block face) while the render thread refreshes the cache: volatile so a
   // worker sees the completed (timestamp, value) pair instead of a torn one.
   private volatile boolean shaderPackPresent;
   private volatile long shaderPackCheckedAtMillis;

   @Override
   public void onEnable() {
      OptionInstance<Double> previousGammaOption = ClientAccess.mc().options.gamma();
      // Another module (e.g. Ambience fullbright) may already have forced the
      // gamma far outside the vanilla slider range. Restoring that value on
      // disable would leave fullbright stuck on, so only accept a real user
      // setting and fall back to the default otherwise. Same rule as
      // AmbienceModule.captureSafeGamma.
      double capturedGamma = previousGammaOption.get();
      this.previousGamma = capturedGamma >= 0.0D && capturedGamma <= 1.0D ? capturedGamma : 0.5D;
      OptionInstance<Double> gammaOption = ClientAccess.mc().options.gamma();
      GameOptionsOverrides.forceSetOptionValue(gammaOption, 1000.0D);
   }

   @Override
   public void onToggle() {
      WorldUtils.reloadRenderer();
   }

   @Override
   public void onDisable() {
      Options options = ClientAccess.mc().options;
      OptionInstance<Double> gammaOption = options.gamma();
      double savedGamma = this.previousGamma;
      GameOptionsOverrides.forceSetOptionValue(gammaOption, savedGamma);
   }

   private void reloadRendererIfEnabled() {
      if (this.isToggled()) {
         WorldUtils.reloadRenderer();
      }
   }

   public boolean shouldRenderBlock(
      BlockPos position, Block block
   ) {
      if (block == null || position == null || this.isWorldUnavailable()) {
         return false;
      }
      ListFilterMode selectionMode = this.selectionSetting.getValue();
      if (selectionMode.isAny()) {
         return true;
      }

      ListFilterMode mode = this.selectionSetting.getValue();
      Setting<Set<Block>> blocks = this.blocksSetting;
      if (!ListFilterMode.matches(mode, block, blocks)) {
         return false;
      }
      Setting<Boolean> bypass = this.bypassSetting;
      if (!(bypass.getValue())) {
         return true;
      }

      return this.hasNonOccludingNeighbor(position);
   }

   /**
    * Whitelist-only filtre kontrolu. Blok pozisyonu bilinmiyorsa (orn.
    * Block.shouldRenderFace) bypass komsu denetimi atlanir ve sadece
    * whitelist eslesmesi sure filtrelenir.
    */
   public boolean shouldRenderBlockByFilter(Block block) {
      if (block == null || this.isWorldUnavailable()) {
         return false;
      }
      ListFilterMode mode = this.selectionSetting.getValue();
      if (mode.isAny()) {
         return true;
      }
      Setting<Set<Block>> blocks = this.blocksSetting;
      return ListFilterMode.matches(mode, block, blocks);
   }

   public boolean shouldHideUnselectedBlocks() {
      Setting<Integer> alpha = this.alphaSetting;
      if (!alpha.isAtMaximum()) {
         // Runs per block face during chunk meshing; isShaderPackPresent()
         // crosses a method handle into Iris, so cache it briefly instead of
         // paying that cost for every face.
         if (this.isShaderPackActive()) {
            return true;
         }
      }

      return (this.alphaSetting.getValue()) == 0;
   }

   private boolean isShaderPackActive() {
      long now = System.currentTimeMillis();
      if (now - this.shaderPackCheckedAtMillis >= SHADER_PACK_CACHE_MILLIS) {
         this.shaderPackCheckedAtMillis = now;
         this.shaderPackPresent = IrisShaderBridge.isHandRendererAvailable()
            && IrisShaderBridge.isShaderPackPresent();
      }
      return this.shaderPackPresent;
   }

   public static XrayModule getInstance() {
      return instance;
   }

   private boolean hasNonOccludingNeighbor(BlockPos position) {

      for (Direction direction : Direction.values()) {
         ClientLevel level = ClientAccess.mc().level;
         BlockPos neighborPosition = position.relative(direction);
         BlockState neighborState = level.getBlockState(neighborPosition);
         if (!neighborState.canOcclude()) {
            return true;
         }
      }

      return false;
   }

   public XrayModule() {
      super(
         "Xray",
         "Wallhack on ores.",
         ModuleCategory.RENDER,
         new String[0]
      );
      this.blocksSetting = this.add(new RegistrySetSetting<>("Blocks", BuiltInRegistries.BLOCK, new Block[]{
         Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
         Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
         Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
         Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.ANCIENT_DEBRIS
      }));
      this.selectionSetting = this.add(new EnumSetting<>("Selection", ListFilterMode.WHITELIST));
      this.alphaSetting = this.add(new NumberSetting<>("Alpha", 0, 0, 100).withUnit("%"));
      this.bypassSetting = this.add(new BooleanSetting("Bypass", false));
      instance = this;
      this.selectionSetting.setChangeCallback(this::reloadRendererIfEnabled);
      this.blocksSetting.setChangeCallback(this::reloadRendererIfEnabled);
      this.bypassSetting.setChangeCallback(this::reloadRendererIfEnabled);
      this.alphaSetting.setChangeCallback(this::reloadRendererIfEnabled);
   }
}
