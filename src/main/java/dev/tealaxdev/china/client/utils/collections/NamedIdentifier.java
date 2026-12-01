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
      this.location = Identifier.fromNamespaceAndPath(
         namespaceForCategory(category),
         "sounds/" + category + "/" + name + ".ogg"
      );
      this.name = name;
      this.category = category;
   }

   public NamedIdentifier(String name) {
      this("system", name);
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
