package dev.tealaxdev.china.client.utils.collections;

import net.minecraft.resources.Identifier;

// ResourceLocation is final in 1.21.8, so compose one instead of extending it.
// The shared source uses the 26.1.2 Identifier name; the preprocessor rewrites
// both its fully-qualified and simple names to ResourceLocation for 1.21.8.
public final class NamedIdentifier {
   public static final NamedIdentifier NONE = new NamedIdentifier("none");
   private final String name;
   private final String category;
   private final Identifier location;

   public NamedIdentifier(String category, String name) {
      // Sound files and hand-edited config values are arbitrary text, but an
      // Identifier only accepts [a-z0-9/._-]. Sanitizing both sides with the
      // same rules keeps the file-based and the config-based key identical
      // instead of throwing (and aborting a config load) on "My Sound".
      String sanitizedCategory = sanitize(category, false);
      String sanitizedName = sanitize(name, true);
      this.location = Identifier.fromNamespaceAndPath(
         namespaceForCategory(sanitizedCategory),
         "sounds/" + sanitizedCategory + "/" + sanitizedName + ".ogg"
      );
      this.name = sanitizedName;
      this.category = sanitizedCategory;
   }

   public NamedIdentifier(String name) {
      this("system", name);
   }

   private static String sanitize(String text, boolean allowSlash) {
      if (text == null || text.isEmpty()) {
         return "none";
      }
      StringBuilder sanitized = new StringBuilder(text.length());
      for (int index = 0; index < text.length(); index++) {
         char character = Character.toLowerCase(text.charAt(index));
         boolean valid = character >= 'a' && character <= 'z'
            || character >= '0' && character <= '9'
            || character == '_' || character == '-' || character == '.'
            || allowSlash && character == '/';
         sanitized.append(valid ? character : '_');
      }
      return sanitized.toString();
   }

   private static String namespaceForCategory(String category) {
      return category.equalsIgnoreCase("system") ? "cnclient" : "cnclient-mount";
   }

   public String getCategory() {
      return this.category;
   }

   public String getName() {
      return this.name;
   }

   public String getNamespace() {
      return this.location.getNamespace();
   }

   public String getPath() {
      return this.location.getPath();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (other instanceof NamedIdentifier) {
         return this.location.equals(((NamedIdentifier)other).location);
      }
      return false;
   }

   @Override
   public int hashCode() {
      return this.location.hashCode();
   }

   @Override
   public String toString() {
      return this.location.toString();
   }
}
