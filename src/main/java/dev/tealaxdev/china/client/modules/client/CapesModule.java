package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
//#if MC_1_21_8
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
//#endif

public final class CapesModule extends Module {
   private final EnumSetting<Cape> capeSetting;

   public CapesModule() {
      super("Capes", "Displays a cape on your player.", ModuleCategory.CLIENT);
      this.capeSetting = this.add(new EnumSetting<>("Cape", Cape.CNCLIENT));
   }

//#if MC_1_21_8
   public ResourceLocation getCapeTexture() {
      return this.capeSetting.getValue().getTexture();
   }
//#else
   public ClientAsset.Texture getCapeTexture() {
      Identifier texture = this.capeSetting.getValue().getTexture();
      return new ClientAsset.ResourceTexture(texture, texture);
   }
//#endif

//#if MC_1_21_8
   private static ResourceLocation texture(String name) {
      return ResourceLocation.fromNamespaceAndPath("cnclient", "capes/" + name + ".png");
//#else
   private static Identifier texture(String name) {
      return Identifier.fromNamespaceAndPath("cnclient", "capes/" + name + ".png");
//#endif
   }

   private enum Cape implements NamedEntry {
      CNCLIENT("cnclient"),
      PEPSI("pepsi"),
      TETRIS("tetris"),
      SUCKMY("suckmy");

      private final String displayName;
//#if MC_1_21_8
      private final ResourceLocation texture;
//#else
      private final Identifier texture;
//#endif

      Cape(String textureName) {
         this.displayName = switch (textureName) {
            case "cnclient" -> "cnclient";
            case "pepsi" -> "Pepsi";
            case "tetris" -> "Tetris";
            case "suckmy" -> "SuckMy";
            default -> textureName;
         };
         this.texture = CapesModule.texture(textureName);
      }

//#if MC_1_21_8
      public ResourceLocation getTexture() {
//#else
      public Identifier getTexture() {
//#endif
         return this.texture;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
