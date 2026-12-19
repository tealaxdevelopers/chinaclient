package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.settings.Setting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.loader.api.FabricLoader;

public class ExperimentalFeatures {
   private static final Logger LOGGER = LoggerFactory.getLogger(ExperimentalFeatures.class);

   // getDeclaredFields()/getDeclaredField() resolve every member type eagerly.
   // A member typed after a class of an absent optional mod (Baritone,
   // ViaFabricPlus, ...) therefore throws NoClassDefFoundError even though the
   // owning class is perfectly usable. Such classes are reported once and then
   // skipped instead of aborting client startup.
   private static final Set<Class<?>> UNRESOLVABLE_TYPES = ConcurrentHashMap.newKeySet();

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
      if (!isExperimentalDisabled()) {
         return false;
      }
      Class declaringClass = enumConstant.getDeclaringClass();
      String constantName = enumConstant.name();
      try {
         return declaringClass.getDeclaredField(constantName).isAnnotationPresent(Experimental.class);
      } catch (NoSuchFieldException missingField) {
         return false;
      } catch (LinkageError unresolvedMemberType) {
         reportSkipped(declaringClass, unresolvedMemberType);
         return false;
      }
   }

   public static boolean isClassHidden(Class type) {
      return isExperimentalDisabled() && type.isAnnotationPresent(Experimental.class);
   }

   public static void unregisterHiddenSettings(Module module) {
      Class moduleType = module.getClass();

      Field[] declaredFields;
      try {
         declaredFields = moduleType.getDeclaredFields();
      } catch (LinkageError unresolvedFieldType) {
         reportSkipped(moduleType, unresolvedFieldType);
         return;
      }

      for (Field field : declaredFields) {
         try {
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
            Setting<?> setting = (Setting<?>)field.get(module);
            module.unregister(setting);
         } catch (IllegalAccessException accessFailure) {
            LOGGER.warn("Experimental features: cannot read hidden setting {}", field.getName(), accessFailure);
         } catch (LinkageError unresolvedMemberType) {
            reportSkipped(moduleType, unresolvedMemberType);
         }
      }
   }

   private static void reportSkipped(Class<?> type, LinkageError failure) {
      if (UNRESOLVABLE_TYPES.add(type)) {
         LOGGER.warn(
            "Experimental features: skipping {} because a member type is unavailable ({}). "
               + "The client keeps running; hidden experimental settings of this class are not filtered.",
            type.getName(), failure.toString()
         );
      } else if (LOGGER.isDebugEnabled()) {
         LOGGER.debug("Experimental features: still skipping {} ({})", type.getName(), failure.toString());
      }
   }
}
