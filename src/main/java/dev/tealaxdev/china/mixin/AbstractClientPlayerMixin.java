package dev.tealaxdev.china.mixin;

import com.mojang.authlib.GameProfile;
import dev.tealaxdev.china.client.events.AbstractClientPlayerTickEvent;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.CapeEntry;
import dev.tealaxdev.china.client.modules.client.CapesModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.resources.PlayerSkin;
//#if MC_1_21_8
import net.minecraft.client.resources.PlayerSkin.Model;
//#else
//#if MC_1_21_8
//#else
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.core.ClientAsset.Texture;
import net.minecraft.world.entity.player.PlayerModelType;
//#endif
//#endif
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin extends Player {
   @Unique
   private static final Identifier protectedSkinTexture = Identifier.fromNamespaceAndPath(
      "cnclient-mount", "textures/skin_protect.png"
   );
   @Unique
   private static final List<CapeEntry> playerCapes = List.of(
      new CapeEntry("cattyyyn", "pepsi.png"), new CapeEntry("u3o", "tetris.png"), new CapeEntry("asphyxia1337", "suckmy.png")
   );

   public AbstractClientPlayerMixin(Level level, GameProfile profile) {
//#if MC_1_21_5
      super(level, net.minecraft.core.BlockPos.ZERO, 0.0F, profile);
//#else
      super(level, profile);
//#endif
   }

   @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
   private void overridePlayerSkin(CallbackInfoReturnable<PlayerSkin> callback) {
      LocalPlayer localPlayer = Minecraft.getInstance().player;
      PlayerSkin originalSkin = callback.getReturnValue();
      if (originalSkin == null) {
         return;
      }
      //#if MC_1_21_8
      ResourceLocation bodyTexture = originalSkin.texture();
      ResourceLocation capeTexture = originalSkin.capeTexture();
      Model modelType = originalSkin.model();
      //#else
      Texture bodyTexture = originalSkin.body();
      Texture capeTexture = originalSkin.cape();
      PlayerModelType modelType = originalSkin.model();
      //#endif
      String playerName = this.getGameProfile().name();
      if (localPlayer != null
         && cnclient$AbstractClientPlayerMixin$getNameProtectModule().isToggled()
         && cnclient$AbstractClientPlayerMixin$getNameProtectModule().skinSetting.getValue()
         && localPlayer.getGameProfile().name().equals(playerName)) {
          //#if MC_1_21_8
          bodyTexture = protectedSkinTexture;
          modelType = cnclient$AbstractClientPlayerMixin$getNameProtectModule().slimSetting.getValue() ? Model.SLIM : Model.WIDE;
          //#else
          bodyTexture = new ResourceTexture(protectedSkinTexture, protectedSkinTexture);
          modelType = cnclient$AbstractClientPlayerMixin$getNameProtectModule().slimSetting.getValue() ? PlayerModelType.SLIM : PlayerModelType.WIDE;
          //#endif
      }

       CapesModule capesModule = ClientAccess.isLocalPlayer(this) ? ClientContext.getModule(CapesModule.class) : null;
       if (capesModule != null && capesModule.isToggled()) {
          capeTexture = capesModule.getCapeTexture();
       } else {
         for (CapeEntry candidate : playerCapes) {
            if (candidate.playerName().equals(playerName)) {
               Identifier textureId = candidate.getTexture();
                //#if MC_1_21_8
                capeTexture = textureId;
                //#else
                capeTexture = new ResourceTexture(textureId, textureId);
                //#endif
               break;
            }
         }
      }

       //#if MC_1_21_8
       if (bodyTexture != originalSkin.texture() || capeTexture != originalSkin.capeTexture()) {
          callback.setReturnValue(new PlayerSkin(bodyTexture, originalSkin.textureUrl(), capeTexture, originalSkin.elytraTexture(), modelType, originalSkin.secure()));
       }
       //#else
       if (bodyTexture != originalSkin.body() || capeTexture != originalSkin.cape()) {
         callback.setReturnValue(new PlayerSkin(bodyTexture, capeTexture, originalSkin.elytra(), modelType, originalSkin.secure()));
       }
       //#endif
   }

   @Inject(method = "tick", at = @At("TAIL"))
   public void postLocalPlayerTickEvent(CallbackInfo callback) {
      if (ClientAccess.isLocalPlayer(this)) {
         ClientAccess.eventBus
            .post(new AbstractClientPlayerTickEvent());
      }
   }
   @Unique
   private static NameProtectModule cnclient$AbstractClientPlayerMixin$getNameProtectModule() {
      return ClientContext.getModule(NameProtectModule.class);
   }
}
