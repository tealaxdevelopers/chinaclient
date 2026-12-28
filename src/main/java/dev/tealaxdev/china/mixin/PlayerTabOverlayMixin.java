package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.mojang.authlib.GameProfile;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.modules.misc.ExtraTabModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
   @Shadow
   @Final
   private Minecraft minecraft;
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final ExtraTabModule extraTabModule = ClientContext.getModule(ExtraTabModule.class);
   private static final NameProtectModule nameProtectModule = ClientContext.getModule(NameProtectModule.class);
//#else
//#endif

   private static boolean extraTabEnabled() {
//#if MC_1_21_11
      return extraTabModule != null && extraTabModule.isToggled();
//#else
      return cnclient$PlayerTabOverlayMixin$getExtraTabModule() != null && cnclient$PlayerTabOverlayMixin$getExtraTabModule().isToggled();
//#endif
   }

   @ModifyReceiver(
      method = "getPlayerInfos",
      at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;")
   )
   private Stream<PlayerInfo> filterTabPlayers(Stream<PlayerInfo> players, Comparator<PlayerInfo> comparator) {
      if (!extraTabEnabled()
//#if MC_1_21_11
         || extraTabModule.displaySetting.getValue() != ExtraTabModule.DisplayChoice.SOCIALS) {
//#else
         || cnclient$PlayerTabOverlayMixin$getExtraTabModule().displaySetting.getValue() != ExtraTabModule.DisplayChoice.SOCIALS) {
//#endif
         return players;
      }

      SocialRegistry socials = ClientContext.socialRegistry;
      if (socials == null) {
         return players;
      }

      String ownName = this.minecraft.getUser().getName();
      return players.filter(
         playerInfo -> socials.getRole(playerInfo.getProfile().name()) != null
            || playerInfo.getProfile().name().equals(ownName)
      );
   }

   @ModifyExpressionValue(method = "getPlayerInfos", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;PLAYER_COMPARATOR:Ljava/util/Comparator;"))
   private Comparator<PlayerInfo> overridePlayerComparator(Comparator<PlayerInfo> originalComparator) {
//#if MC_1_21_11
      return extraTabEnabled() && extraTabModule.sortSetting.getValue()
         ? extraTabModule.createPlayerComparator()
//#else
      return extraTabEnabled() && cnclient$PlayerTabOverlayMixin$getExtraTabModule().sortSetting.getValue()
         ? cnclient$PlayerTabOverlayMixin$getExtraTabModule().createPlayerComparator()
//#endif
         : originalComparator;
   }

   @ModifyArg(method = "getPlayerInfos", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;"))
   private long overridePlayerLimit(long originalLimit) {
      if (!extraTabEnabled()) {
         return originalLimit;
      }
//#if MC_1_21_11
      return extraTabModule.limitSetting.isAtMaximum()
//#else
      return cnclient$PlayerTabOverlayMixin$getExtraTabModule().limitSetting.isAtMaximum()
//#endif
         ? Long.MAX_VALUE
//#if MC_1_21_11
         : extraTabModule.limitSetting.getValue().longValue();
//#else
         : cnclient$PlayerTabOverlayMixin$getExtraTabModule().limitSetting.getValue().longValue();
//#endif
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;showHat()Z"))
//#else
   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;showHat()Z"))
//#endif
   private boolean enablePlayerHatLayer(boolean originalHatVisible) {
//#if MC_1_21_11
      return extraTabEnabled() && extraTabModule.betterSkinSetting.getValue()
//#else
      return extraTabEnabled() && cnclient$PlayerTabOverlayMixin$getExtraTabModule().betterSkinSetting.getValue()
//#endif
         ? true
         : originalHatVisible;
   }

//#if MC_1_21_5
   // Intermediary 1.21.5 exposes the name lookup as method_1918(PlayerInfo) -> Component;
   // "getNameForDisplay" is only its dev-mapping name and does not match production.
   @Inject(method = "method_1918(Lnet/minecraft/class_640;)Lnet/minecraft/class_2561;", at = @At("RETURN"), cancellable = true, remap = false)
//#else
   @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
//#endif
   private void highlightPlayerName(
      PlayerInfo playerInfo, CallbackInfoReturnable<Component> callback
   ) {
//#if MC_1_21_11
      if (!extraTabEnabled() || !extraTabModule.highlightSetting.getValue()) {
//#else
      if (!extraTabEnabled() || !cnclient$PlayerTabOverlayMixin$getExtraTabModule().highlightSetting.getValue()) {
//#endif
         return;
      }

      Component displayName = callback.getReturnValue();
      if (displayName == null) {
         return;
      }

      Integer color = highlightColor(playerInfo.getProfile().name());
      if (color != null) {
         callback.setReturnValue(displayName.copy().withStyle(style -> style.withColor(color)));
      }
   }

   private Integer highlightColor(String profileName) {
      if (profileName == null) {
         return null;
      }

      if (this.minecraft.getUser().getName().equals(profileName)) {
//#if MC_1_21_11
         return rgb(extraTabModule.selfSetting.getValue());
//#else
         return rgb(cnclient$PlayerTabOverlayMixin$getExtraTabModule().selfSetting.getValue());
//#endif
      }

//#if MC_1_21_11
      if (!extraTabModule.socialSetting.getValue()) {
//#else
      if (!cnclient$PlayerTabOverlayMixin$getExtraTabModule().socialSetting.getValue()) {
//#endif
         return null;
      }
      SocialRegistry socials = ClientContext.socialRegistry;
      return socials == null ? null : rgb(socials.getColor(profileName, null));
   }

   private static Integer rgb(Color color) {
      return color == null ? null : color.getRGB() & 0xFFFFFF;
   }

   private static final int MAX_TAB_ROWS = 40;

//#if MC_1_21_11
   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"))
//#else
//#if MC_26_2
   @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;onlineMode()Z"))
//#else
   @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"))
//#endif
//#endif
   private void updateTabLayout(
//#if MC_1_21_11
      GuiGraphics graphics,
//#else
      GuiGraphicsExtractor graphics,
//#endif
      int screenWidth,
      Scoreboard scoreboard,
      Objective objective,
      CallbackInfo callback,
//#if MC_1_21_11
      @Local(index = 10) LocalIntRef playerCountRef,
      @Local(index = 11) LocalIntRef rowCountRef,
      @Local(index = 12) LocalIntRef columnCountRef,
      @Local(index = 5) List<PlayerInfo> players
//#else
      @Local(ordinal = 4) LocalIntRef playerCountRef,
      @Local(ordinal = 5) LocalIntRef rowCountRef,
      @Local(ordinal = 6) LocalIntRef columnCountRef,
      @Local(ordinal = 0) List<PlayerInfo> players
//#endif
   ) {
      if (!extraTabEnabled()) {
         return;
      }

      int playerCount = players.size();
      int columnCount = Math.max(1, (playerCount + MAX_TAB_ROWS - 1) / MAX_TAB_ROWS);
      int rowCount = (playerCount + columnCount - 1) / columnCount;

      playerCountRef.set(playerCount);
      rowCountRef.set(rowCount);
      columnCountRef.set(columnCount);
   }

//#if MC_1_21_11
   @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true)
//#endif
   private void renderCustomLatency(
//#if MC_1_21_11
      GuiGraphics graphics, int entryWidth, int entryX, int entryY, PlayerInfo playerInfo, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int entryWidth, int entryX, int entryY, PlayerInfo playerInfo, CallbackInfo callback
//#endif
   ) {
      if (!extraTabEnabled()) {
         return;
      }

//#if MC_1_21_11
      ExtraTabModule.LatencyChoice choice = extraTabModule.latencySetting.getValue();
//#else
      ExtraTabModule.LatencyChoice choice = cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue();
//#endif
      if (choice == ExtraTabModule.LatencyChoice.NONE) {
         callback.cancel();
         return;
      }
      if (choice != ExtraTabModule.LatencyChoice.TEXT) {
         return;
      }

      int latency = playerInfo.getLatency();
//#if MC_1_21_11
      int latencyColor = extraTabModule.coloredSetting.getValue()
//#else
      int latencyColor = cnclient$PlayerTabOverlayMixin$getExtraTabModule().coloredSetting.getValue()
//#endif
         ? rgb(ColorUtils.getLatencyColor(latency))
         : 0xFFFF55;
      MutableComponent latencyText = Component.literal(Integer.toString(latency)).withColor(latencyColor);
      int textLeft = entryX + entryWidth - this.minecraft.font.width(latencyText);
//#if MC_1_21_11
      graphics.drawString(this.minecraft.font, latencyText, textLeft, entryY, -1);
//#else
      graphics.text(this.minecraft.font, latencyText, textLeft, entryY, -1);
//#endif
      callback.cancel();
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=13"))
//#else
   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "CONSTANT", args = "intValue=13"))
//#endif
   private int overridePingIconWidth(int originalWidth) {
      return extraTabEnabled()
//#if MC_1_21_11
            && extraTabModule.latencySetting.getValue() != ExtraTabModule.LatencyChoice.VANILLA
//#else
            && cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue() != ExtraTabModule.LatencyChoice.VANILLA
//#endif
         ? 0
         : originalWidth;
   }

//#if MC_1_21_11
   @ModifyArgs(method = "render", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I", ordinal = 0))
//#else
   @ModifyArgs(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I", ordinal = 0))
//#endif
   private void includeLatencyTextInEntryWidth(Args arguments, @Local PlayerInfo playerInfo) {
      if (extraTabEnabled()
//#if MC_1_21_11
         && extraTabModule.latencySetting.getValue() == ExtraTabModule.LatencyChoice.TEXT) {
//#else
         && cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue() == ExtraTabModule.LatencyChoice.TEXT) {
//#endif
         arguments.set(1, arguments.<Integer>get(1) + this.minecraft.font.width(" " + playerInfo.getLatency()));
      }
   }

   @ModifyArg(
//#if MC_1_21_11
      method = "render",
//#else
      method = "extractRenderState",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;renderTablistScore(Lnet/minecraft/world/scores/Objective;ILnet/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry;IILjava/util/UUID;Lnet/minecraft/client/gui/GuiGraphics;)V"
//#else
         target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractTablistScore(Lnet/minecraft/world/scores/Objective;ILnet/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry;IILjava/util/UUID;Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
//#endif
      ),
      index = 3
   )
//#if MC_1_21_11
   private int reserveLatencyTextInLeftScoreBound(int originalBound, @Local PlayerInfo playerInfo) {
      return originalBound - this.latencyTextReserve(playerInfo);
//#else
   private int reserveLatencyTextInLeftScoreBound(int originalBound) {
      return originalBound - this.latencyTextReserve();
//#endif
   }

   @ModifyArg(
//#if MC_1_21_11
      method = "render",
//#else
      method = "extractRenderState",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;renderTablistScore(Lnet/minecraft/world/scores/Objective;ILnet/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry;IILjava/util/UUID;Lnet/minecraft/client/gui/GuiGraphics;)V"
//#else
         target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractTablistScore(Lnet/minecraft/world/scores/Objective;ILnet/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry;IILjava/util/UUID;Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
//#endif
      ),
      index = 4
   )
//#if MC_1_21_11
   private int reserveLatencyTextInRightScoreBound(int originalBound, @Local PlayerInfo playerInfo) {
      return originalBound - this.latencyTextReserve(playerInfo);
//#else
   private int reserveLatencyTextInRightScoreBound(int originalBound) {
      return originalBound - this.latencyTextReserve();
//#endif
   }

//#if MC_1_21_11
   private int latencyTextReserve(PlayerInfo playerInfo) {
//#else
   // The score bounds are adjusted from extractRenderState, where the entry's
   // PlayerInfo is not a stable local. Reserve the widest plausible latency
   // text (four digits) instead of resolving the per-player value.
   private int latencyTextReserve() {
//#endif
      if (!extraTabEnabled()
//#if MC_1_21_11
         || extraTabModule.latencySetting.getValue() != ExtraTabModule.LatencyChoice.TEXT) {
//#else
         || cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue() != ExtraTabModule.LatencyChoice.TEXT) {
//#endif
         return 0;
      }
//#if MC_1_21_11
      return this.minecraft.font.width(Integer.toString(playerInfo.getLatency())) + 2;
//#else
      return this.minecraft.font.width("9999") + 2;
//#endif
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;isEncrypted()Z"))
//#else
//#if MC_26_2
   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;onlineMode()Z"))
//#else
   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;isEncrypted()Z"))
//#endif
//#endif
   private boolean suppressTabIcons(boolean originalVisible) {
      return originalVisible
//#if MC_1_21_11
         && (noRenderModule == null || !noRenderModule.shouldHideTabIcons());
//#else
         && (cnclient$PlayerTabOverlayMixin$getNoRenderModule() == null || !cnclient$PlayerTabOverlayMixin$getNoRenderModule().shouldHideTabIcons());
//#endif
   }

//#if MC_1_21_11
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(method = "extractRenderState", at = @At("HEAD"))
//#endif
   private void applyTabScale(
//#if MC_1_21_11
      GuiGraphics graphics, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      float scale = extraTabModule == null ? 1.0F : extraTabModule.getTabScale();
//#else
      float scale = cnclient$PlayerTabOverlayMixin$getExtraTabModule() == null ? 1.0F : cnclient$PlayerTabOverlayMixin$getExtraTabModule().getTabScale();
//#endif
      if (scale != 1.0F) {
         graphics.pose().pushMatrix();
         graphics.pose().scale(scale, scale);
      }
   }

//#if MC_1_21_11
   @Inject(method = "render", at = @At("TAIL"))
//#else
   @Inject(method = "extractRenderState", at = @At("TAIL"))
//#endif
   private void restoreTabScale(
//#if MC_1_21_11
      GuiGraphics graphics, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      float scale = extraTabModule == null ? 1.0F : extraTabModule.getTabScale();
//#else
      float scale = cnclient$PlayerTabOverlayMixin$getExtraTabModule() == null ? 1.0F : cnclient$PlayerTabOverlayMixin$getExtraTabModule().getTabScale();
//#endif
      if (scale != 1.0F) {
         graphics.pose().popMatrix();
      }
   }

//#if MC_1_21_11
   @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
//#else
   @ModifyVariable(method = "extractRenderState", at = @At("HEAD"), argsOnly = true)
//#endif
   private int adjustTabWidthForScale(int originalWidth) {
//#if MC_1_21_11
      float scale = extraTabModule == null ? 1.0F : extraTabModule.getTabScale();
//#else
      float scale = cnclient$PlayerTabOverlayMixin$getExtraTabModule() == null ? 1.0F : cnclient$PlayerTabOverlayMixin$getExtraTabModule().getTabScale();
//#endif
      return scale == 1.0F ? originalWidth : (int)(originalWidth / scale);
   }

//#if MC_26_1_2
   // 26.1.2 exposes public getNameForDisplay(PlayerInfo) returning Component.
   @Inject(method = "getNameForDisplay", at = @At("HEAD"), cancellable = true)
   private void protectPlayerName(
      PlayerInfo playerInfo, CallbackInfoReturnable<Component> callback
//#else
//#if MC_1_21_11
   // Mojang leaves the player name lookup lambda unnamed.
   @Inject(method = "method_46511(Lnet/minecraft/client/multiplayer/PlayerInfo;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
   private static void protectPlayerName(
      PlayerInfo playerInfo, CallbackInfoReturnable<String> callback
//#else
   // 26.1.2 replaced the name-lookup lambda with public getNameForDisplay(PlayerInfo).
   @Inject(method = "getNameForDisplay", at = @At("HEAD"), cancellable = true)
   private void protectPlayerName(
      PlayerInfo playerInfo, CallbackInfoReturnable<Component> callback
//#endif
//#endif
   ) {
//#if MC_26_1_2
      // 1.21.5 shares the 1.21.11 branch above, where the @Unique helpers are
      // not compiled; resolve the module directly.
      NameProtectModule nameProtect = ClientContext.getModule(NameProtectModule.class);
//#else
//#if MC_1_21_11
      NameProtectModule nameProtect = nameProtectModule;
//#else
      NameProtectModule nameProtect = cnclient$PlayerTabOverlayMixin$getNameProtectModule();
//#endif
//#endif
      if (nameProtect == null || !nameProtect.isToggled()) {
         return;
      }

      LocalPlayer localPlayer = Minecraft.getInstance().player;
      if (localPlayer == null) {
         return;
      }

      GameProfile localProfile = localPlayer.getGameProfile();
      GameProfile profile = playerInfo.getProfile();
      if (profile.id() != null && profile.id().equals(localProfile.id())) {
//#if MC_26_1_2
         callback.setReturnValue(Component.literal(nameProtect.getProtectedName()));
//#else
//#if MC_1_21_11
         callback.setReturnValue(nameProtect.getProtectedName());
//#else
         callback.setReturnValue(Component.literal(nameProtect.getProtectedName()));
//#endif
//#endif
      } else if (nameProtect.othersSetting.getValue()) {
//#if MC_26_1_2
         callback.setReturnValue(Component.literal("redacted"));
//#else
//#if MC_1_21_11
         callback.setReturnValue("redacted");
//#else
         callback.setReturnValue(Component.literal("redacted"));
//#endif
//#endif
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$PlayerTabOverlayMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static ExtraTabModule cnclient$PlayerTabOverlayMixin$getExtraTabModule() {
      return ClientContext.getModule(ExtraTabModule.class);
   }
   @Unique
   private static NameProtectModule cnclient$PlayerTabOverlayMixin$getNameProtectModule() {
      return ClientContext.getModule(NameProtectModule.class);
   }
//#endif
}

