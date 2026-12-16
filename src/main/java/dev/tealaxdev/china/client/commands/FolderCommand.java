package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.settings.options.PresetCategory;
import net.minecraft.Util;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public final class FolderCommand extends Command {

   public FolderCommand() {
      super("folder");
      String[] aliases = new String[]{"openfolder"};
      this.setAliases(aliases);
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      attachDirectory(builder, builder, ConfigurationManager.ROOT_DIRECTORY);

      attachDirectory(
         builder, Command.literal("spammer"), ConfigurationManager.SPAMMER_DIRECTORY
      );

      attachDirectory(
         builder, Command.literal("killsay"), ConfigurationManager.KILLSAY_DIRECTORY
      );

      attachDirectory(
         builder, Command.literal("textures"), ConfigurationManager.TEXTURES_DIRECTORY
      );

      attachDirectory(
         builder, Command.literal("sounds"), ConfigurationManager.SOUNDS_DIRECTORY
      );

      attachDirectory(
         builder, Command.literal("shaders"), ConfigurationManager.SHADERS_DIRECTORY
      );

      String[] presetAliases = new String[2];

      presetAliases[0] = "configs";

      presetAliases[1] = "presets";
      RequiredArgumentBuilder presetsBuilder = Command.aliasedLiteral(presetAliases);

      for (PresetCategory category : PresetCategory.values()) {
         String categoryName = category.getName();
         Locale locale = Locale.ROOT;
         String literalName = categoryName.toLowerCase(locale);
         LiteralArgumentBuilder categoryBuilder = Command.literal(literalName);
         attachDirectory(presetsBuilder, categoryBuilder, category.getDirectory());
      }

      attachDirectory(builder, presetsBuilder, ConfigurationManager.PRESETS_DIRECTORY);
   }

   private static int openDirectory(Path directory) {
      if (GraphicsEnvironment.isHeadless()) {
         Util.getPlatform().openPath(directory);
         return 1;
      }
      try {
         Desktop desktop = Desktop.getDesktop();
         File file = directory.toFile();
         // open() throws IllegalArgumentException for a missing path and
         // UnsupportedOperationException when the platform has no desktop;
         // neither is an IOException, so both used to crash the command.
         if (file.exists() && desktop.isSupported(Desktop.Action.OPEN)) {
            desktop.open(file);
            return 1;
         }
      } catch (IOException | RuntimeException failure) {
         failure.printStackTrace();
      }
      // Same cross-platform fallback the headless branch uses.
      Util.getPlatform().openPath(directory);
      return 1;
   }

   private static void attachDirectory(
      ArgumentBuilder parent, ArgumentBuilder child, Path directory
   ) {
      com.mojang.brigadier.Command<Object> executor = context -> openDirectory(directory);
      child.executes(executor);
      if (parent != child) {
         parent.then(child);
      }
   }

}
