package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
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
import net.minecraft.client.gui.GuiGraphicsExtractor;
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

   private static boolean extraTabEnabled() {
      return cnclient$PlayerTabOverlayMixin$getExtraTabModule() != null && cnclient$PlayerTabOverlayMixin$getExtraTabModule().isToggled();
   }

   @ModifyReceiver(
      method = "getPlayerInfos",
      at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;")
   )
   private Stream<PlayerInfo> filterTabPlayers(Stream<PlayerInfo> players, Comparator<PlayerInfo> comparator) {
      if (!extraTabEnabled()
         || cnclient$PlayerTabOverlayMixin$getExtraTabModule().displaySetting.getValue() != ExtraTabModule.DisplayChoice.SOCIALS) {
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
      return extraTabEnabled() && cnclient$PlayerTabOverlayMixin$getExtraTabModule().sortSetting.getValue()
         ? cnclient$PlayerTabOverlayMixin$getExtraTabModule().createPlayerComparator()
         : originalComparator;
   }

   @ModifyArg(method = "getPlayerInfos", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;"))
   private long overridePlayerLimit(long originalLimit) {
      if (!extraTabEnabled()) {
         return originalLimit;
      }
      return cnclient$PlayerTabOverlayMixin$getExtraTabModule().limitSetting.isAtMaximum()
         ? Long.MAX_VALUE
         : cnclient$PlayerTabOverlayMixin$getExtraTabModule().limitSetting.getValue().longValue();
   }

   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;showHat()Z"))
   private boolean enablePlayerHatLayer(boolean originalHatVisible) {
      return extraTabEnabled() && cnclient$PlayerTabOverlayMixin$getExtraTabModule().betterSkinSetting.getValue()
         ? true
         : originalHatVisible;
   }

   @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
   private void highlightPlayerName(
      PlayerInfo playerInfo, CallbackInfoReturnable<Component> callback
   ) {
      if (!extraTabEnabled() || !cnclient$PlayerTabOverlayMixin$getExtraTabModule().highlightSetting.getValue()) {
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
         return rgb(cnclient$PlayerTabOverlayMixin$getExtraTabModule().selfSetting.getValue());
      }

      if (!cnclient$PlayerTabOverlayMixin$getExtraTabModule().socialSetting.getValue()) {
         return null;
      }
      SocialRegistry socials = ClientContext.socialRegistry;
      return socials == null ? null : rgb(socials.getColor(profileName, null));
   }

   private static Integer rgb(Color color) {
      return color == null ? null : color.getRGB() & 0xFFFFFF;
   }

   private static final int MAX_TAB_ROWS = 40;

   @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"))
   private void updateTabLayout(
      GuiGraphicsExtractor graphics,
      int screenWidth,
      Scoreboard scoreboard,
      Objective objective,
      CallbackInfo callback,
      @Local(ordinal = 4) LocalIntRef playerCountRef,
      @Local(ordinal = 5) LocalIntRef rowCountRef,
      @Local(ordinal = 6) LocalIntRef columnCountRef,
      @Local(ordinal = 0) List<PlayerInfo> players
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

   @Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true)
   private void renderCustomLatency(
      GuiGraphicsExtractor graphics, int entryWidth, int entryX, int entryY, PlayerInfo playerInfo, CallbackInfo callback
   ) {
      if (!extraTabEnabled()) {
         return;
      }

      ExtraTabModule.LatencyChoice choice = cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue();
      if (choice == ExtraTabModule.LatencyChoice.NONE) {
         callback.cancel();
         return;
      }
      if (choice != ExtraTabModule.LatencyChoice.TEXT) {
         return;
      }

      int latency = playerInfo.getLatency();
      int latencyColor = cnclient$PlayerTabOverlayMixin$getExtraTabModule().coloredSetting.getValue()
         ? rgb(ColorUtils.getLatencyColor(latency))
         : 0xFFFF55;
      MutableComponent latencyText = Component.literal(Integer.toString(latency)).withColor(latencyColor);
      int textLeft = entryX + entryWidth - this.minecraft.font.width(latencyText);
      graphics.text(this.minecraft.font, latencyText, textLeft, entryY, -1);
      callback.cancel();
   }

   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "CONSTANT", args = "intValue=13"))
   private int overridePingIconWidth(int originalWidth) {
      return extraTabEnabled()
            && cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue() != ExtraTabModule.LatencyChoice.VANILLA
         ? 0
         : originalWidth;
   }

   @ModifyArgs(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I", ordinal = 0))
   private void includeLatencyTextInEntryWidth(Args arguments, @Local PlayerInfo playerInfo) {
      if (extraTabEnabled()
         && cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue() == ExtraTabModule.LatencyChoice.TEXT) {
         arguments.set(1, arguments.<Integer>get(1) + this.minecraft.font.width(" " + playerInfo.getLatency()));
      }
   }

   @ModifyArg(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractTablistScore(Lnet/minecraft/world/scores/Objective;ILnet/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry;IILjava/util/UUID;Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
      ),
      index = 3
   )
   private int reserveLatencyTextInLeftScoreBound(int originalBound) {
      return originalBound - this.latencyTextReserve();
   }

   @ModifyArg(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractTablistScore(Lnet/minecraft/world/scores/Objective;ILnet/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry;IILjava/util/UUID;Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
      ),
      index = 4
   )
   private int reserveLatencyTextInRightScoreBound(int originalBound) {
      return originalBound - this.latencyTextReserve();
   }

   // The score bounds are adjusted from extractRenderState, where the entry's
   // PlayerInfo is not a stable local. Reserve the widest plausible latency
   // text (four digits) instead of resolving the per-player value.
   private int latencyTextReserve() {
      if (!extraTabEnabled()
         || cnclient$PlayerTabOverlayMixin$getExtraTabModule().latencySetting.getValue() != ExtraTabModule.LatencyChoice.TEXT) {
         return 0;
      }
      return this.minecraft.font.width("9999") + 2;
   }

   @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;isEncrypted()Z"))
   private boolean suppressTabIcons(boolean originalVisible) {
      return originalVisible
         && (cnclient$PlayerTabOverlayMixin$getNoRenderModule() == null || !cnclient$PlayerTabOverlayMixin$getNoRenderModule().shouldHideTabIcons());
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void applyTabScale(
      GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo callback
   ) {
      float scale = cnclient$PlayerTabOverlayMixin$getExtraTabModule() == null ? 1.0F : cnclient$PlayerTabOverlayMixin$getExtraTabModule().getTabScale();
      if (scale != 1.0F) {
         graphics.pose().pushMatrix();
         graphics.pose().scale(scale, scale);
      }
   }

   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void restoreTabScale(
      GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo callback
   ) {
      float scale = cnclient$PlayerTabOverlayMixin$getExtraTabModule() == null ? 1.0F : cnclient$PlayerTabOverlayMixin$getExtraTabModule().getTabScale();
      if (scale != 1.0F) {
         graphics.pose().popMatrix();
      }
   }

   @ModifyVariable(method = "extractRenderState", at = @At("HEAD"), argsOnly = true)
   private int adjustTabWidthForScale(int originalWidth) {
      float scale = cnclient$PlayerTabOverlayMixin$getExtraTabModule() == null ? 1.0F : cnclient$PlayerTabOverlayMixin$getExtraTabModule().getTabScale();
      return scale == 1.0F ? originalWidth : (int)(originalWidth / scale);
   }

   // 26.1.2 replaced the name-lookup lambda with public getNameForDisplay(PlayerInfo).
   @Inject(method = "getNameForDisplay", at = @At("HEAD"), cancellable = true)
   private void protectPlayerName(
      PlayerInfo playerInfo, CallbackInfoReturnable<Component> callback
   ) {
      NameProtectModule nameProtect = cnclient$PlayerTabOverlayMixin$getNameProtectModule();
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
         callback.setReturnValue(Component.literal(nameProtect.getProtectedName()));
      } else if (nameProtect.othersSetting.getValue()) {
         callback.setReturnValue(Component.literal("redacted"));
      }
   }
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
}
