package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.core.ClientAsset.Texture;
import net.minecraft.resources.Identifier;

public final class CapesModule extends Module {
   private final EnumSetting<Cape> capeSetting;

   public CapesModule() {
      super("Capes", "Displays a cape on your player.", ModuleCategory.CLIENT);
      this.capeSetting = this.add(new EnumSetting<>("Cape", Cape.CNCLIENT));
   }

   public Texture getCapeTexture() {
      return this.capeSetting.getValue().texture;
   }

   private enum Cape implements NamedEntry {
      CNCLIENT("cnclient", "cnclient.png"),
      PEPSI("Pepsi", "pepsi.png"),
      TETRIS("Tetris", "tetris.png"),
      SUCKMY("SuckMy", "suckmy.png");

      private final String displayName;
      private final ResourceTexture texture;

      Cape(String displayName, String fileName) {
         this.displayName = displayName;
         Identifier textureId = Identifier.fromNamespaceAndPath("cnclient", "capes/" + fileName);
         this.texture = new ResourceTexture(textureId, textureId);
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
