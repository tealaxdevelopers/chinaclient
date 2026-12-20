package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.managers.SoundManager;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.tealaxdev.china.mixin.TextureManagerAccessor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
public final class ReloadCommand extends Command {
   private static final byte[] PNG_SIGNATURE;
   private CompletableFuture reloadFuture;

   public ReloadCommand() {
      super("reload");
      this.reloadFuture = CompletableFuture.completedFuture(null);
      this.setAliases(new String[]{"rl"});
   }

   static {

      byte[] signature = new byte[8];
      signature[0] = (byte)(-119);
      signature[1] = (byte)(80);
      signature[(2)] = (byte)(78);
      signature[(3)] = (byte)(71);
      signature[(4)] = (byte)(13);
      signature[(5)] = (byte)(10);
      signature[(6)] = (byte)(26);
      signature[(7)] = (byte)(10);
      PNG_SIGNATURE = signature;
   }

   @Override
   public void exec(LiteralArgumentBuilder commandBuilder) {
      commandBuilder.executes(
         (com.mojang.brigadier.Command<Object>)commandContext -> {
            CompletableFuture previousReload = this.reloadFuture;
            if (!previousReload.isDone()) {
               return 0;
            }

            MutableComponent reloadingMessage = Component.literal("Reloading cnclient resources...");
            ReloadCommand command = this;
            ChatUtils.printChat(
               reloadingMessage, ChatUtils.objectSignature(command)
            );
            this.reloadFuture = CompletableFuture.runAsync(
               (Runnable)this::reloadResources,
               ClientAccess.executorService
            );
            this.reloadFuture.whenComplete(

               (BiConsumer<Void, Throwable>)(ignoredResult, ignoredFailure) -> {

                  String failureDetail = ignoredFailure == null
                     ? null
                     : ignoredFailure.getMessage() != null ? ignoredFailure.getMessage() : ignoredFailure.getClass().getSimpleName();
                  MutableComponent completionMessage = Component.literal(failureDetail == null ? "Reload complete!" : "Reload failed: " + failureDetail).withStyle((java.util.function.UnaryOperator<Style>)(style -> {
                     ChatFormatting format = ignoredFailure == null ? ChatFormatting.GREEN : ChatFormatting.RED;
                     return style.applyFormat(format);
                  }));
                  ReloadCommand completedCommand = this;
                  ChatUtils.printChat(
                     completionMessage,
                     ChatUtils.objectSignature(completedCommand)
                  );
               }
            );
            return 1;
         }
      );
   }

   private void reloadResources() {
      ClientAccess.mc().execute((Runnable)() -> {
         ShaderRegistry queuedShaderRegistry = ClientContext.shaderRegistry;
         queuedShaderRegistry.reloadAll();
      });
      ConfigurationManager directoryManager = ClientContext.configurationManager;
      directoryManager.prepareDirectories();
      SoundManager soundManager = ClientContext.soundManager;
      soundManager.reload();
      HashSet mountedTextures = new HashSet();
      Minecraft textureClient = ClientAccess.mc();
      // getAllTextures() is the client thread's live map: iterating it from this
      // worker races with texture registration. Snapshot the keys on the client
      // thread first, then validate files here.
      CompletableFuture<HashSet<Identifier>> mountedSnapshot = new CompletableFuture<>();
      textureClient.execute((Runnable)() -> {
         try {
            HashSet<Identifier> mounted = new HashSet<>();
            for (Object textureKey : ((TextureManagerAccessor)textureClient.getTextureManager()).getAllTextures().keySet()) {
               Identifier texture = (Identifier)textureKey;
               String textureNamespace = texture.getNamespace();
               if (textureNamespace.equals("cnclient-mount")) {
                  mounted.add(texture);
               }
            }
            mountedSnapshot.complete(mounted);
         } catch (Throwable snapshotFailure) {
            // A failed snapshot must still complete the future: join() below
            // would otherwise block forever and /reload would never re-arm.
            mountedSnapshot.completeExceptionally(snapshotFailure);
         }
      });
      mountedTextures.addAll(mountedSnapshot.join());
      Iterator textures = mountedTextures.iterator();
      while (textures.hasNext()) {
         Identifier mountedTexture = (Identifier)textures.next();
         Path dataDirectory = ConfigurationManager.ROOT_DIRECTORY;
         Path imagePath = dataDirectory.resolve(mountedTexture.getPath());
         try {

            validatePngSignature(imagePath);
         } catch (IOException | RuntimeException invalidImage) {
            String errorDetail = invalidImage.getMessage();
            String errorText = "Invalid Image! " + String.valueOf(errorDetail);
            MutableComponent errorMessage = Component.literal(errorText).withStyle((java.util.function.UnaryOperator<Style>)(style -> {
               ChatFormatting format = ChatFormatting.RED;
               return style.applyFormat(format);
            }));
            ChatUtils.printChat(
               errorMessage, ChatUtils.createSignature(-999)
            );
            continue;
         }

         ClientAccess.mc().executeIfPossible((Runnable)() -> {
            Minecraft releaseClient = ClientAccess.mc();
            TextureManager textureManager = releaseClient.getTextureManager();
            textureManager.release((mountedTexture));
            Minecraft registrationClient = ClientAccess.mc();
            textureManager = registrationClient.getTextureManager();
            SimpleTexture replacementTexture = new SimpleTexture(mountedTexture);
            textureManager.registerAndLoad((mountedTexture), replacementTexture);
         });
      }
   }

   private static void validatePngSignature(Path imagePath) throws IOException {
      try (InputStream input = Files.newInputStream(imagePath, new OpenOption[0])) {
         int signatureLength = PNG_SIGNATURE.length;
         byte[] actualSignature = input.readNBytes(signatureLength);
         if (!Arrays.equals(actualSignature, PNG_SIGNATURE)) {
            throw new RuntimeException("File is not a png");
         }
      }
   }

}
