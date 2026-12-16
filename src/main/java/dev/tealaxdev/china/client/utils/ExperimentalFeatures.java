package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.settings.Setting;

import java.lang.reflect.Field;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class ExperimentalFeatures {
   private static boolean experimentalFeaturesAllowed;

   public static boolean isExperimentalDisabled() {
      return !experimentalFeaturesAllowed;
   }

   static {
      experimentalFeaturesAllowed = false;

      FabricLoader loader = FabricLoader.getInstance();

      for (String launchArgument : loader.getLaunchArguments(true)) {
         if ("--cnclient-allow-experimental".equals(launchArgument)) {
            experimentalFeaturesAllowed = true;
            break;
         }
      }

      Properties propertiesForPresenceCheck = System.getProperties();
      if (propertiesForPresenceCheck.get("cnclient.allowExperimental") != null) {
         String expectedPropertyValue = "true";
         Properties propertiesForValueCheck = System.getProperties();
         String propertyValue = (String)propertiesForValueCheck.get("cnclient.allowExperimental");
         if (expectedPropertyValue.equalsIgnoreCase(propertyValue)) {
            experimentalFeaturesAllowed = true;
         }
      }
   }

   public static boolean isFieldHidden(Field field) {
      return isExperimentalDisabled() && field.isAnnotationPresent(Experimental.class);
   }

   public static boolean isEnumConstantHidden(Enum enumConstant) {
      try {
         if (!isExperimentalDisabled()) {
            return false;
         }
         Class declaringClass = enumConstant.getDeclaringClass();
         String constantName = enumConstant.name();
         return declaringClass.getDeclaredField(constantName).isAnnotationPresent(Experimental.class);
      } catch (NoSuchFieldException missingField) {
         return false;
      }
   }

   public static boolean isClassHidden(Class type) {
      return isExperimentalDisabled() && type.isAnnotationPresent(Experimental.class);
   }

   public static void unregisterHiddenSettings(Module module) {
      Class moduleType = module.getClass();

      for (Field field : moduleType.getDeclaredFields()) {
         // Only fields that can actually hold a Setting are unregistered;
         // an @Experimental marker on a plain field must not crash the loop
         // with a ClassCastException.
         if (!Setting.class.isAssignableFrom(field.getType())) {
            continue;
         }
         if (!isFieldHidden(field)) {
            continue;
         }
         field.setAccessible(true);
         try {
            Setting<?> setting = (Setting<?>)field.get(module);
            module.unregister(setting);
         } catch (IllegalAccessException accessFailure) {
            accessFailure.printStackTrace();
         }
      }
   }
}
