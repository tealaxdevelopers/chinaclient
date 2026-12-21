package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import org.jetbrains.annotations.Nullable;

public final class BuiltinResourcePack implements PackResources {
   PackLocationInfo location;

   public BuiltinResourcePack() {
      this.location = new PackLocationInfo("cnclient", Component.literal(CNClient.NAME), PackSource.BUILT_IN, Optional.empty());
   }

   public static Optional<Resource> resolveResource(Identifier id, Optional<Resource> original) {
      if (id.getNamespace().equals("cnclient-mount")) {
         // Resource ids may contain ".." segments; resolving them blindly
         // against the client directory would let a lookup read arbitrary
         // files. Normalise and keep the result inside the root.
         Path root = ConfigurationManager.ROOT_DIRECTORY.toAbsolutePath().normalize();
         Path path = root.resolve(id.getPath()).normalize();
         if (path.startsWith(root) && Files.isRegularFile(path)) {
            return Optional.of(new Resource(new BuiltinResourcePack(), () -> Files.newInputStream(path)));
         }
      } else if (original.isEmpty()) {
         String path = id.getPath();
         boolean builtinShader = path.contains("/blur_mask.") || path.contains("/bloom.");
         if (id.getNamespace().equals("cnclient") || builtinShader) {
            String namespace = builtinShader ? "minecraft" : "cnclient";
            URL resource = CNClient.class.getResource("/assets/%s/%s".formatted(namespace, path));
            if (resource != null) {
               return Optional.of(new Resource(new BuiltinResourcePack(), resource::openStream));
            }
         }
      }

      return original;
   }

   @Override
   public void close() {
   }

   @Override
   public Set getNamespaces(PackType packType) {
      return Set.of();
   }

   @Override
   public void listResources(PackType packType, String namespace, String path, ResourceOutput output) {
   }

   @Nullable
   @Override
   public Object getMetadataSection(MetadataSectionType metadataType) {
      return null;
   }

   @Nullable
   @Override
   public IoSupplier getResource(PackType packType, Identifier location) {
      return null;
   }

   @Override
   public PackLocationInfo location() {
      return this.location;
   }

   @Nullable
   @Override
   public IoSupplier getRootResource(String... path) {
      return null;
   }
}
