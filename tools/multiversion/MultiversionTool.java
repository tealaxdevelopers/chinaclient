import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Single-source multi-version build tool. Replaces the former Node scripts so
 * only a JDK is required.
 *
 * <pre>
 * java MultiversionTool.java preprocess &lt;src-root&gt; &lt;version&gt;
 * java MultiversionTool.java validate   &lt;java-root&gt; &lt;resources-root&gt;
 * java MultiversionTool.java check-json &lt;file&gt;...
 * </pre>
 *
 * Guards are sets of versions, not two fixed branches:
 * MC_1_21_11 -&gt; 1.21.11 + 1.21.8 + 1.21.5 (the legacy 1.21.x family)
 * MC_1_21_8  -&gt; 1.21.8 + 1.21.5 (everything up to 1.21.8's flat layout)
 * MC_1_21_5  -&gt; 1.21.5 only (pre-1.21.6 GUI/render stack)
 * MC_26_1_2  -&gt; 26.1 + 26.1.2 + 26.2 (the modern 26.x family; the name is
 *               historical - the shared source already uses it to mean
 *               "any 26.x target")
 * MC_26_1    -&gt; 26.1 only (base release of the 26.1 line)
 * MC_26_2    -&gt; 26.2 only
 */
public final class MultiversionTool {
   private static final List<String> ALL = List.of("26.1.2", "26.1", "26.2", "1.21.11", "1.21.8", "1.21.5");
   // 1.21.8 and 1.21.5 share the flat pre-26 package layout and name table.
   private static final Set<String> OLD_API = Set.of("1.21.8", "1.21.5");
   private static final Map<String, Set<String>> GUARDS = new LinkedHashMap<>();

   static {
      GUARDS.put("MC_1_21_11", Set.of("1.21.11", "1.21.8", "1.21.5"));
      GUARDS.put("MC_1_21_8", Set.of("1.21.8", "1.21.5"));
      GUARDS.put("MC_1_21_5", Set.of("1.21.5"));
      // The modern 26.x family. 26.1.2 is a patch of 26.1, and 26.2 has no
      // locally verified API delta yet, so every 26.x target shares the
      // 26.1.2 baseline branch. The name is kept because the shared source
      // already uses it; MC_26_1 / MC_26_2 narrow it when a real jar proves
      // a difference.
      GUARDS.put("MC_26_1_2", Set.of("26.1", "26.1.2", "26.2"));
      GUARDS.put("MC_26_1", Set.of("26.1"));
      GUARDS.put("MC_26_2", Set.of("26.2"));
   }

   // 1.21.8 moved many MC classes into flatter packages. These are pure
   // fully-qualified-name rewrites (same simple name), plus the one real rename
   // ResourceLocation -> Identifier that happened in 1.21.11. Applied to the
   // 1.21.8 copy only; the shared source keeps the 1.21.11 spelling.
   private static final Map<String, String> RENAMES_1218 = new LinkedHashMap<>();

   static {
      RENAMES_1218.put("net.minecraft.world.entity.player.PlayerSkin", "net.minecraft.client.resources.PlayerSkin");
      RENAMES_1218.put("net.minecraft.util.Util", "net.minecraft.Util");
      RENAMES_1218.put("net.minecraft.client.renderer.rendertype.RenderTypes", "net.minecraft.client.renderer.RenderType");
      RENAMES_1218.put("net.minecraft.client.renderer.rendertype.RenderType", "net.minecraft.client.renderer.RenderType");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.arrow.Arrow", "net.minecraft.world.entity.projectile.Arrow");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl", "net.minecraft.world.entity.projectile.ThrownEnderpearl");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle", "net.minecraft.world.entity.projectile.ThrownExperienceBottle");
      RENAMES_1218.put("net.minecraft.world.entity.vehicle.minecart.MinecartTNT", "net.minecraft.world.entity.vehicle.MinecartTNT");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion", "net.minecraft.world.entity.projectile.ThrownSplashPotion");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge", "net.minecraft.world.entity.projectile.windcharge.WindCharge");
      RENAMES_1218.put("net.minecraft.world.entity.decoration.painting.Painting", "net.minecraft.world.entity.decoration.Painting");
      RENAMES_1218.put("net.minecraft.world.entity.animal.equine.AbstractChestedHorse", "net.minecraft.world.entity.animal.horse.AbstractChestedHorse");
      RENAMES_1218.put("net.minecraft.world.entity.vehicle.minecart.MinecartChest", "net.minecraft.world.entity.vehicle.MinecartChest");
      RENAMES_1218.put("net.minecraft.world.entity.animal.fish.WaterAnimal", "net.minecraft.world.entity.animal.WaterAnimal");
      RENAMES_1218.put("net.minecraft.world.entity.npc.villager.AbstractVillager", "net.minecraft.world.entity.npc.AbstractVillager");
      RENAMES_1218.put("net.minecraft.world.entity.animal.equine.AbstractHorse", "net.minecraft.world.entity.animal.horse.AbstractHorse");
      RENAMES_1218.put("net.minecraft.world.entity.vehicle.boat.Boat", "net.minecraft.world.entity.vehicle.Boat");
      RENAMES_1218.put("net.minecraft.world.entity.animal.equine.Donkey", "net.minecraft.world.entity.animal.horse.Donkey");
      RENAMES_1218.put("net.minecraft.world.entity.animal.equine.Horse", "net.minecraft.world.entity.animal.horse.Horse");
      RENAMES_1218.put("net.minecraft.world.entity.animal.feline.Cat", "net.minecraft.world.entity.animal.Cat");
      RENAMES_1218.put("net.minecraft.world.entity.animal.parrot.Parrot", "net.minecraft.world.entity.animal.Parrot");
      RENAMES_1218.put("net.minecraft.world.entity.npc.villager.Villager", "net.minecraft.world.entity.npc.Villager");
      RENAMES_1218.put("net.minecraft.world.entity.animal.fish.AbstractFish", "net.minecraft.world.entity.animal.AbstractFish");
      RENAMES_1218.put("net.minecraft.world.entity.animal.squid.Squid", "net.minecraft.world.entity.animal.Squid");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.arrow.AbstractArrow", "net.minecraft.world.entity.projectile.AbstractArrow");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile", "net.minecraft.world.entity.projectile.AbstractHurtingProjectile");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.arrow.ThrownTrident", "net.minecraft.world.entity.projectile.ThrownTrident");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball", "net.minecraft.world.entity.projectile.Snowball");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg", "net.minecraft.world.entity.projectile.ThrownEgg");
      RENAMES_1218.put("net.minecraft.world.entity.vehicle.minecart.AbstractMinecart", "net.minecraft.world.entity.vehicle.AbstractMinecart");
      RENAMES_1218.put("net.minecraft.client.model.player.PlayerModel", "net.minecraft.client.model.PlayerModel");
      RENAMES_1218.put("net.minecraft.client.renderer.entity.player.AvatarRenderer", "net.minecraft.client.renderer.entity.player.PlayerRenderer");
      RENAMES_1218.put("net.minecraft.client.renderer.entity.state.AvatarRenderState", "net.minecraft.client.renderer.entity.state.PlayerRenderState");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull", "net.minecraft.world.entity.projectile.WitherSkull");
      RENAMES_1218.put("net.minecraft.client.model.animal.frog.FrogModel", "net.minecraft.client.model.FrogModel");
      RENAMES_1218.put("net.minecraft.client.model.monster.witch.WitchModel", "net.minecraft.client.model.WitchModel");
      RENAMES_1218.put("net.minecraft.client.model.npc.VillagerModel", "net.minecraft.client.model.VillagerModel");
      RENAMES_1218.put("net.minecraft.world.entity.projectile.hurtingprojectile.Fireball", "net.minecraft.world.entity.projectile.Fireball");
      RENAMES_1218.put("net.minecraft.world.entity.animal.dolphin.Dolphin", "net.minecraft.world.entity.animal.Dolphin");
      RENAMES_1218.put("net.minecraft.world.entity.animal.polarbear.PolarBear", "net.minecraft.world.entity.animal.PolarBear");
      RENAMES_1218.put("net.minecraft.world.entity.boss.enderdragon.EnderDragonPart", "net.minecraft.world.entity.boss.EnderDragonPart");
      RENAMES_1218.put("net.minecraft.world.entity.vehicle.boat.AbstractBoat", "net.minecraft.world.entity.vehicle.AbstractBoat");
      RENAMES_1218.put("net.minecraft.world.timeline.Timeline", "net.minecraft.world.entity.schedule.Timeline");
      RENAMES_1218.put("net.minecraft.client.model.object.crystal.EndCrystalModel", "net.minecraft.client.model.EndCrystalModel");
      RENAMES_1218.put("net.minecraft.world.entity.monster.zombie.ZombifiedPiglin", "net.minecraft.world.entity.monster.ZombifiedPiglin");
      RENAMES_1218.put("net.minecraft.client.renderer.rendertype.OutlineBufferSource", "net.minecraft.client.renderer.OutlineBufferSource");
      RENAMES_1218.put("net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation");
   }

   // Mojang renamed plain record accessors to getX() between 1.21.8 and the
   // current shared source. These are exact call-site spellings so unrelated
   // name()/handle() methods are left alone.
   private static final String[][] METHOD_RENAMES_1218 = {
      {".handle()", ".getWindow()"},
      {".getGameProfile().name()", ".getGameProfile().getName()"},
      {".getGameProfile().id()", ".getGameProfile().getId()"},
      {"profile.name()", "profile.getName()"},
      {"profile.id()", "profile.getId()"},
      {"camera.yRot()", "camera.getYRot()"},
      {"camera.xRot()", "camera.getXRot()"},
      {"getMainCamera().yRot()", "getMainCamera().getYRot()"},
      {"getMainCamera().xRot()", "getMainCamera().getXRot()"},
      {"getSoundInstance().getIdentifier()", "getSoundInstance().getLocation()"},
      {".getPlainTextName()", ".getName().getString()"},
      {".identifier()", ".location()"},
      {"joinedProfile.name()", "joinedProfile.getName()"},
      {"removedProfile.name()", "removedProfile.getName()"},
      {"Mth.cos((double)", "Mth.cos("},
      {"Mth.sin((double)", "Mth.sin("},
      {"camera.blockPosition()", "camera.getBlockPosition()"},
      {"resetOnlyAttackStrengthTicker()", "resetAttackStrengthTicker()"},
      {"getMainCamera().blockPosition()", "getMainCamera().getBlockPosition()"},
      {".getProfile().name()", ".getProfile().getName()"},
      {"friendProfile.name()", "friendProfile.getName()"},
      {"enemyProfile.name()", "enemyProfile.getName()"},
      {"joiningProfile.name()", "joiningProfile.getName()"},
      {"departingProfile.name()", "departingProfile.getName()"},
      {"onlineProfile.id()", "onlineProfile.getId()"},
      {"localProfile.name()", "localProfile.getName()"},
      {"gameModeProfile.id()", "gameModeProfile.getId()"},
      {"cameraForYaw.yRot()", "cameraForYaw.getYRot()"},
      {"cameraForPitch.xRot()", "cameraForPitch.getXRot()"},
      {"getProfile().id()", "getProfile().getId()"},
      {"localProfile.id()", "localProfile.getId()"},
      {"session.profile().name()", "session.profile().getName()"},
      {"self.id()", "self.getId()"},
      {"renderWithTooltipAndSubtitles", "renderWithTooltip"},
      {"debugEntries.isOverlayVisible()", "getDebugOverlay().showDebugScreen()"},
      {"this.minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE)", "this.minecraft.level.disconnect(net.minecraft.network.chat.Component.literal(\"Quit\"))"},
      {"player.raycastHitResult(partialTick, cameraEntity)", "ClientAccess.mc().hitResult"},
      {"ItemTags.SPEARS", "ItemTags.SWORDS"},
      {"playingSound.getIdentifier()", "playingSound.getLocation()"},
      {"Blocks.IRON_CHAIN", "Blocks.CHAIN"},
      {"slice(0L,", "slice(0,"},
      {"bufferCapture.slice(0, sliceLength)", "bufferCapture.slice(0, (int)sliceLength)"}
   };

   // 26.2 rewrote the client render/format stack. The exact-string renames below
   // are applied only to the 26.2 copy; the shared source keeps the 26.1.2
   // spelling that every other target still compiles against.
   private static final String[][] RENAMES_262 = {
      // VertexFormat.Mode was promoted to PrimitiveTopology and IndexType moved
      // to the blaze3d root (the VertexFormatElement buffer formats collapsed
      // into GpuFormat).
      {"com.mojang.blaze3d.vertex.VertexFormat.Mode", "com.mojang.blaze3d.PrimitiveTopology"},
      {"com.mojang.blaze3d.vertex.VertexFormat.IndexType", "com.mojang.blaze3d.IndexType"},
      {"com.mojang.blaze3d.textures.TextureFormat", "com.mojang.blaze3d.GpuFormat"},
      {"TextureFormat.RGBA8", "GpuFormat.RGBA8_UNORM"},
      // GpuBuffer.MappedView folded into GpuBufferSlice.
      {"com.mojang.blaze3d.buffers.GpuBuffer.MappedView", "com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView"}
   };

   private MultiversionTool() {
   }

   public static void main(String[] args) {
      if (args.length < 2) {
         usage();
      }
      switch (args[0]) {
         case "preprocess" -> preprocess(Path.of(args[1]), args[2]);
         case "validate" -> validate(Path.of(args[1]), Path.of(args[2]));
         case "check-json" -> checkJson(args);
         default -> usage();
      }
   }

   private static void usage() {
      System.err.println("usage: java MultiversionTool.java <preprocess <src-root> <version> | validate <java-root> <resources-root> | check-json <file>...>");
      System.exit(2);
   }

   // ----------------------------------------------------------------- preprocess

   private static void preprocess(Path root, String version) {
      if (!ALL.contains(version)) {
         System.err.println("usage: java MultiversionTool.java preprocess <src-root> <" + String.join("|", ALL) + ">");
         System.exit(2);
      }
      try (Stream<Path> files = Files.walk(root)) {
         int processed = files.filter(Files::isRegularFile)
            .filter(MultiversionTool::isPreprocessable)
            .mapToInt(file -> {
               try {
                  return processFile(file, version) ? 1 : 0;
               } catch (IOException failure) {
                  throw new RuntimeException(file + ": " + failure.getMessage(), failure);
               }
            })
            .sum();
         System.out.println("preprocessed " + processed + " files for " + version);
      } catch (IOException | RuntimeException failure) {
         System.err.println("preprocess failed: " + failure.getMessage());
         System.exit(1);
      }
   }

   private static boolean isPreprocessable(Path file) {
      String name = file.getFileName().toString();
      int dot = name.lastIndexOf('.');
      if (dot < 0) {
         return false;
      }
      return switch (name.substring(dot + 1)) {
         case "java", "json", "accesswidener", "ini", "frag", "vert", "vsh", "fsh", "glsl" -> true;
         default -> false;
      };
   }

   private static boolean processFile(Path file, String version) throws IOException {
      String text = Files.readString(file, StandardCharsets.UTF_8);
      if (!OLD_API.contains(version)) {
         // Shared source keeps the flat 1.21.8 entity/model packages. Modern
         // targets need the nested packages; reverse the same authoritative table.
         for (Map.Entry<String, String> rename : RENAMES_1218.entrySet()) {
            String from = rename.getKey();
            String to = rename.getValue();
            if (from.endsWith(".RenderTypes") || from.endsWith(".OutlineBufferSource")) {
               continue;
            }
            text = text.replace(to, from);
         }
         text = text.replace(
            "net.minecraft.client.renderer.RenderType",
            "net.minecraft.client.renderer.rendertype.RenderType"
         );
      }
      if (OLD_API.contains(version)) {
         for (String[] rename : METHOD_RENAMES_1218) {
            text = text.replace(rename[0], rename[1]);
         }
         text = text.replace("DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH", "DefaultVertexFormat.POSITION_COLOR");
         // POSITION_COLOR lines carry no normal/width, so they cannot use the vanilla expanded-line
         // (Mode.LINES) pipeline; plain GL lines (DEBUG_LINES + position_color) match that vertex layout.
         text = regexReplace(text, "\\bMode\\.LINES\\b", "Mode.DEBUG_LINES");
         text = regexReplace(text, "@Override(\\s*)public VertexConsumer setLineWidth", "public VertexConsumer setLineWidth$1");
         text = regexReplace(text, "(?m)^[^\\n]*avatarState\\(\\)[^\\n]*\\r?\\n", "");
         text = regexReplace(text, "(?m)^[^\\n]*addWalkedDistance\\([^\\n]*\\r?\\n", "");
         text = regexReplace(text, "(float\\s+\\w+\\s*=\\s*)Mth\\.(sin|cos)\\(([^;]+)\\);", "$1(float)Mth.$2($3);");
         text = regexReplace(text, "Mth\\.(sin|cos)\\((?!\\(float\\))([A-Za-z_$][\\w$.]*)\\)", "Mth.$1((float)$2)");
         text = text.replace("ARGB.multiplyAlpha(", "dev.tealaxdev.china.client.render.ColorUtils.scaleAlpha(");
         // Mixin string targets use the JVM form (net/minecraft/...;), which the
         // dotted rewrite below never touches. Rewrite them with the same table so
         // @At(target=...) / method descriptors name the 1.21.8 classes.
         for (Map.Entry<String, String> rename : RENAMES_1218.entrySet()) {
            String slashFrom = rename.getKey().replace('.', '/');
            if (!text.contains(slashFrom)) {
               continue;
            }
            Pattern slashPattern = Pattern.compile(Pattern.quote(slashFrom) + "(?![\\w$])");
            text = slashPattern.matcher(text).replaceAll(Matcher.quoteReplacement(rename.getValue().replace('.', '/')));
         }
         for (Map.Entry<String, String> rename : RENAMES_1218.entrySet()) {
            String from = rename.getKey();
            String to = rename.getValue();
            if (!text.contains(from)) {
               continue;
            }
            text = text.replace(from, to);
            String oldSimple = from.substring(from.lastIndexOf('.') + 1);
            String newSimple = to.substring(to.lastIndexOf('.') + 1);
            if (!oldSimple.equals(newSimple)) {
               text = regexReplace(text, "\\b" + Pattern.quote(oldSimple) + "\\b", Matcher.quoteReplacement(newSimple));
            }
         }
      }
      if (version.equals("1.21.5")) {
         // 1.21.5 predates the record-style accessors of later Camera versions.
         text = regexReplace(text, "(?<![A-Za-z0-9_])([A-Za-z0-9_]*[Cc]amera|getMainCamera[(][)][)]?)(\\s*)[.]position[(][)]", "$1$2.getPosition()");
         text = regexReplace(text, "(?<![A-Za-z0-9_])([A-Za-z0-9_]*[Cc]amera)[.]yaw[(][)]", "$1.getYRot()");
         // Window.getGuiScale() is a double here (int later); shared code stores it in floats.
         text = regexReplace(text, "(?<![A-Za-z0-9_.])((?:ClientAccess\\.mc\\(\\)\\.)?[A-Za-z0-9_.]*(?:[Ww]indow|getWindow[(][)]))[.]getGuiScale[(][)]", "((float)$1.getGuiScale())");
         // GUI pose is a PoseStack here (a JOML Matrix3x2fStack later). Retype it and bridge the
         // 2-D translate/scale calls, which need an explicit z on PoseStack.
         text = text.replace("org.joml.Matrix3x2fStack", "com.mojang.blaze3d.vertex.PoseStack");
         text = regexReplace(text, "(?<![A-Za-z0-9_])Matrix3x2fStack(?![A-Za-z0-9_])", "PoseStack");
         text = text.replace(".pushMatrix()", ".pushPose()").replace(".popMatrix()", ".popPose()");
         text = bridgePoseCalls(text);
         // 1.21.5 GuiGraphics draws tooltips immediately (no deferred frame stage) and has no strata.
         text = text.replace("setTooltipForNextFrameInternal", "renderTooltipInternal");
         text = text.replace("setTooltipForNextFrame", "renderTooltip");
         text = regexReplace(text, "[.]nextStratum[(][)]", ".flush()");
         // blit/blitSprite take a RenderType factory here instead of a RenderPipeline.
         text = regexReplace(text, "(blit(?:Sprite)?[(]\\s*)RenderPipelines[.]GUI_TEXTURED(?![A-Za-z_])", "$1net.minecraft.client.renderer.RenderType::guiTextured");
         text = text.replace(".disconnectWithSavingScreen()", ".disconnect()").replace(".disconnectWithProgressScreen()", ".disconnect()");
         text = text.replace(".leashStates = null", ".leashState = null");
         // PauseScreen: hook the named onDisconnect() instead of an intermediary-named lambda.
         text = text.replace("method = \"method_72129()V\"", "method = \"onDisconnect()V\"");
         text = text.replace(
            "this.minecraft.level.disconnect(net.minecraft.network.chat.Component.literal(\"Quit\"))",
            "((net.minecraft.client.gui.screens.PauseScreen)(Object)this).onDisconnect()"
         );
         // Textures are bound as GpuTexture here; the GpuTextureView wrapper arrived in 1.21.6.
         text = text.replace("GpuTextureView", "GpuTexture");
         text = regexReplace(text, "get(Color|Depth)?TextureView[(][)]", "get$1Texture()");
         text = text.replace("RenderPipelines.MATRICES_PROJECTION_SNIPPET", "RenderPipelines.MATRICES_COLOR_SNIPPET");
         // Lighting.Entry (and GameRenderer.getLighting) are 1.21.6+; call sites branch on MC_1_21_5.
         text = regexReplace(text, "(?m)^import com[.]mojang[.]blaze3d[.]platform[.]Lighting[.]Entry;\\r?\\n", "");
         // ARGB.color(float alpha, int rgb) and friends are missing; route through ColorUtils.
         if (!file.getFileName().toString().endsWith("ColorUtils.java")) {
            text = text.replace("ARGB.color(", "dev.tealaxdev.china.client.render.ColorUtils.argb(");
         }
      }
      if (version.equals("26.2")) {
         text = apply262(text);
      }
      if (!text.contains("//#")) {
         if (version.equals("26.2")) {
            text = apply262Imports(text);
         }
         Files.writeString(file, text, StandardCharsets.UTF_8);
         return false;
      }
      String nl = text.contains("\r\n") ? "\r\n" : "\n";
      String[] lines = text.split("\\r?\\n", -1);
      List<String> out = new ArrayList<>(lines.length);
      Deque<Guard> stack = new ArrayDeque<>();
      for (int index = 0; index < lines.length; index++) {
         String line = lines[index];
         String trimmed = line.trim();
         if (trimmed.startsWith("//#if MC_")) {
            String name = trimmed.substring("//#if ".length());
            Set<String> versions = GUARDS.get(name);
            if (versions == null) {
               fail(file, index + 1, "unknown guard " + trimmed);
            }
            stack.push(new Guard(versions));
            continue;
         }
         if (trimmed.equals("//#else")) {
            if (stack.isEmpty()) {
               fail(file, index + 1, "//#else without //#if");
            }
            Guard frame = stack.peek();
            if (frame.hadElse) {
               fail(file, index + 1, "duplicate //#else in one guard");
            }
            frame.hadElse = true;
            Set<String> complement = new LinkedHashSet<>();
            for (String candidate : ALL) {
               if (!frame.active.contains(candidate)) {
                  complement.add(candidate);
               }
            }
            frame.active = complement;
            continue;
         }
         if (trimmed.equals("//#endif")) {
            if (stack.isEmpty()) {
               fail(file, index + 1, "//#endif without //#if");
            }
            stack.pop();
            continue;
         }
         // A nested guard is only active when every enclosing guard is active too;
         // checking just the top frame would leak lines through an inactive parent.
         boolean active = true;
         for (Guard frame : stack) {
            if (!frame.active.contains(version)) {
               active = false;
               break;
            }
         }
         if (active) {
            out.add(line);
         }
      }
      if (!stack.isEmpty()) {
         fail(file, lines.length, stack.size() + " unclosed guard(s)");
      }

      if (version.equals("26.2")) {
         text = apply262Imports(String.join(nl, out));
      } else {
         text = String.join(nl, out);
      }
      Files.writeString(file, text, StandardCharsets.UTF_8);
      return true;
   }

   private static final class Guard {
      private Set<String> active;
      private boolean hadElse;

      private Guard(Set<String> active) {
         this.active = active;
      }
   }

   private static void fail(Path file, int line, String message) {
      throw new IllegalStateException(file + ":" + line + ": " + message);
   }

   // ---------------------------------------------------------------- 26.2 pass

   /**
    * Rewrites the 26.1.2 API spellings that Minecraft 26.2 removed or renamed.
    * Runs only for the 26.2 target, so every other version's preprocessed
    * output stays byte-identical.
    */
   private static String apply262(String text) {
      boolean vertexMode = text.contains("VertexFormat.Mode");
      for (String[] rename : RENAMES_262) {
         text = text.replace(rename[0], rename[1]);
      }
      if (vertexMode) {
         // The file used the nested enum through its simple name; only touch
         // enum constants and type declarations, never the "Mode" setting label.
         text = text.replace("VertexFormat.Mode", "PrimitiveTopology");
         text = regexReplace(
            text,
            "\\bMode\\.(QUADS|LINES|TRIANGLES|TRIANGLE_STRIP|TRIANGLE_FAN|POINTS|DEBUG_LINES|DEBUG_LINE_STRIP)\\b",
            "PrimitiveTopology.$1"
         );
         text = regexReplace(text, "\\bMode(\\s+)([a-z][\\w]*)(\\s*[=;,)]|\\s*$)", "PrimitiveTopology$1$2$3");
      }
      // 26.2 moved the entity type constants from EntityType to EntityTypes.
      text = regexReplace(text, "\\bEntityType\\.([A-Z][A-Z0-9_]*)\\b", "EntityTypes.$1");
      // GameRenderer accessors became record-style.
      text = text.replace(".getMainCamera()", ".mainCamera()")
         .replace(".getGameRenderState()", ".gameRenderState()")
         .replace(".getLighting()", ".lighting()")
         .replace(".getMainRenderTarget()", ".gameRenderer.mainRenderTarget()")
         .replace(".getFeatureRenderDispatcher()", ".featureRenderDispatcher()")
         .replace(".getSubmitNodeStorage()", ".handAndScreenSubmitNodeStorage")
         .replace(".getVertexFormat()", ".getVertexFormatBinding(0)")
         .replace("ChatFormatting.GRAY.getColor()", "ChatUtils.formattingColor(ChatFormatting.GRAY)");
      // Guarded source may already spell the 26.2 receiver; never prefix twice.
      text = regexReplace(text, "(?<!\\.gameRenderer)\\.renderBuffers\\(\\)", ".gameRenderer.renderBuffers()");
      // Minecraft's screen state moved onto Gui (Minecraft.screen -> Gui.screen()).
      text = text.replace("ClientAccess.mc().screen", "ClientAccess.mc().gui.screen()");
      text = regexReplace(
         text,
         "(?<![\\w$.])(this\\.minecraft|client|minecraft|Minecraft\\.getInstance\\(\\))\\.screen\\b(?!\\s*=(?!=))",
         "$1.gui.screen()"
      );
      text = regexReplace(text, "(?<!this)\\.setScreen\\(", ".gui.setScreen(");
      // The chat overlay and gui ticks moved from Gui to Hud.
      text = text.replace(".getChat()", ".hud.getChat()").replace(".getGuiTicks()", ".hud.getGuiTicks()");
      // ChatFormatting lost its colour/code accessors; the colour now lives in
      // TextColor and the code char in toString() ("Â§c").
      text = text.replace("format.getColor()", "ChatUtils.formattingColor(format)")
         .replace("labelColor.getColor()", "ChatUtils.formattingColor(labelColor)")
         .replace("rarityFormatting.getColor()", "ChatUtils.formattingColor(rarityFormatting)")
         .replace("enabledColor.getColor()", "ChatUtils.formattingColor(enabledColor)")
         .replace("disabledColor.getColor()", "ChatUtils.formattingColor(disabledColor)")
         .replace("format.getChar()", "format.toString().charAt(1)");
      // BlockPos.getCenter()/getBottomCenter() moved to Vec3; the overloaded
      // MathUtils helpers keep AABB receivers working through the same rewrite.
      // Receivers are identifier chains with at most one level of simple
      // arguments (path.get(i), pos.relative(dir)); anything more complex is
      // left for a targeted fix.
      String receiver = "([A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*(?:\\([^()]*\\))?)*)";
      text = regexReplace(text, receiver + "\\.getCenter\\(\\)", "MathUtils.center($1)");
      text = regexReplace(text, receiver + "\\.getBottomCenter\\(\\)", "MathUtils.bottomCenter($1)");
      // ((Cast)expression).getCenter() keeps the cast inside the helper argument.
      text = regexReplace(text, "\\(\\(([A-Za-z_$][\\w$.]*)\\)([^()]*(?:\\([^()]*\\))?)\\)\\.getCenter\\(\\)", "MathUtils.center((($1)$2))");
      // RenderSystem.getModelViewMatrix() returned the live stack; the copy
      // accessor would silently break every in-place transform.
      text = text.replace("RenderSystem.getModelViewMatrix()", "RenderSystem.getModelViewStack()");
      // F1 state moved from Options.hideGui onto the Hud.
      text = regexReplace(text, "\\.options\\.hideGui\\b(?!\\s*=)", ".gui.hud.isHidden()");
      // 26.2 fixed the isInstantenous spelling.
      text = text.replace("isInstantenous()", "isInstantaneous()");
      // GlStateManager blend state is per color target now.
      text = text.replace("GlStateManager._enableBlend()", "GlStateManager._enableBlend(0)")
         .replace("GlStateManager._disableBlend()", "GlStateManager._disableBlend(0)");
      // RenderPass draws carry instance parameters and clear colours became
      // Vector4fc; the render pass clear colour is an Optional<Vector4fc>.
      text = text.replace("pass.draw(0, 3)", "pass.draw(3, 1, 0, 0)")
         .replace("renderPass.draw(0, 3)", "renderPass.draw(3, 1, 0, 0)")
         .replace("OptionalInt.empty()", "java.util.Optional.empty()");
      text = regexReplace(
         text,
         "(clearColorAndDepthTextures\\([^,\"']+,\\s*)([^,)\"']+)(,)",
         "$1net.minecraft.util.ARGB.vector4fFromARGB32($2)$3"
      );
      text = regexReplace(
         text,
         "(clearColorTexture\\([^,\"']+,\\s*)([^)\"']+)(\\))",
         "$1net.minecraft.util.ARGB.vector4fFromARGB32($2)$3"
      );
      // RenderPipeline.Builder got explicit vertex bindings and a topology.
      text = regexReplace(text, "\\.withVertexFormat\\(\\s*DefaultVertexFormat\\.EMPTY\\s*,\\s*", ".withPrimitiveTopology(");
      text = regexReplace(
         text,
         "\\.withVertexFormat\\(([^,()]+),\\s*([A-Za-z0-9_.]+)\\)",
         ".withVertexBinding(0, $1).withPrimitiveTopology($2)"
      );
      // withSampler/withUniform moved onto an explicit BindGroupLayout; a run of
      // consecutive calls formed one implicit layout and becomes one builder.
      text = regexReplace(
         text,
         "((?:\\.with(?:Sampler|Uniform)\\([^()]*\\))+)",
         ".withBindGroupLayout(BindGroupLayout.builder()$1.build())"
      );
      // 26.2 removed the projection/fog snippets; transforms are part of the
      // pipeline's standard layout now.
      text = regexReplace(text, "RenderPipelines\\.(?:MATRICES_PROJECTION|FOG)_SNIPPET,\\s*", "");
      text = regexReplace(text, "\\s*RenderPipelines\\.(?:MATRICES_PROJECTION|FOG)_SNIPPET(?=\\s*\\))", "");
      // ColorTargetState gained an explicit format; the default covers the
      // previous (no blend, write all) instance.
      text = text.replace("new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_ALL)", "ColorTargetState.DEFAULT");
      // 26.2 renamed the sodium vertex writer methods.
      text = text.replace("public void push(MemoryStack", "public void sodium$push(MemoryStack")
         .replace("public boolean canUseIntrinsics()", "public boolean sodium$canUseIntrinsics()");
      // RenderBuffers.bufferSource() is gone; the project-side accessor keeps
      // the shared call sites compiling with an inert buffer source.
      text = regexReplace(text, "([A-Za-z_$][\\w$.()]*)\\s*\\.bufferSource\\(\\)", "BufferSourceUtils.getEntityBuffers()");
      return text;
   }

   /**
    * Adds the imports the 26.2 rewrites introduced. Runs after the guards are
    * collapsed so an import never lands in a dropped branch (some files carry
    * a second package declaration inside a legacy guard).
    */
   private static String apply262Imports(String text) {
      text = insertImport(text, "PrimitiveTopology", "com.mojang.blaze3d.PrimitiveTopology");
      text = insertImport(text, "EntityTypes", "net.minecraft.world.entity.EntityTypes");
      text = insertImport(text, "ChatUtils", "dev.tealaxdev.china.client.utils.chat.ChatUtils");
      text = insertImport(text, "MathUtils", "dev.tealaxdev.china.client.utils.math.MathUtils");
      text = insertImport(text, "BindGroupLayout", "com.mojang.blaze3d.pipeline.BindGroupLayout");
      text = insertImport(text, "ByteBufferBuilder", "com.mojang.blaze3d.vertex.ByteBufferBuilder");
      text = insertImport(text, "BufferSourceUtils", "dev.tealaxdev.china.client.render.BufferSourceUtils");
      return text;
   }

   /**
    * Adds an import when the simple name is referenced and the import is
    * missing. Imports from the file's own package are never added.
    */
   private static String insertImport(String text, String simpleName, String fullyQualified) {
      if (!text.contains(simpleName) || text.contains("import " + fullyQualified + ";")) {
         return text;
      }
      String ownPackage = fullyQualified.substring(0, fullyQualified.lastIndexOf('.'));
      if (text.contains("package " + ownPackage + ";")) {
         return text;
      }
      String nl = text.contains("\r\n") ? "\r\n" : "\n";
      Matcher pkg = Pattern.compile("(?m)^package\\s+[^;]+;[ \\t]*\\r?\\n").matcher(text);
      int end = -1;
      while (pkg.find()) {
         end = pkg.end();
      }
      if (end < 0) {
         return text;
      }
      return text.substring(0, end) + "import " + fullyQualified + ";" + nl + text.substring(end);
   }

   private static String regexReplace(String text, String regex, String replacement) {
      return Pattern.compile(regex).matcher(text).replaceAll(replacement);
   }

   /**
    * Port of the JS bridge: for one/two-argument 2-D translate/scale calls on a
    * PoseStack, append the missing z argument (0.0 or 1.0).
    */
   private static String bridgePoseCalls(String text) {
      Pattern pattern = Pattern.compile(
         "(graphics[.]pose[(][)]|[A-Za-z_]*poses|[A-Za-z_]*pose)(\\s*)[.](translate|scale)[(]"
      );
      StringBuilder out = new StringBuilder();
      int last = 0;
      Matcher matcher = pattern.matcher(text);
      while (matcher.find()) {
         int depth = 1;
         int commas = 0;
         int index = matcher.end();
         for (; index < text.length() && depth > 0; index++) {
            char character = text.charAt(index);
            if (character == '(' || character == '[' || character == '{') {
               depth++;
            } else if (character == ')' || character == ']' || character == '}') {
               depth--;
            } else if (character == ',' && depth == 1) {
               commas++;
            }
         }
         // index is one past the closing parenthesis
         if (commas == 1) {
            String extra = "scale".equals(matcher.group(3)) ? ", 1.0F" : ", 0.0F";
            out.append(text, last, index - 1).append(extra).append(')');
            last = index;
         }
      }
      out.append(text.substring(last));
      return out.toString();
   }

   // ------------------------------------------------------------------ validate

   // Fully-qualified @org.spongepowered.asm.mixin.Mixin(...) is legal too.
   private static final Pattern MIXIN_ANNOTATION = Pattern.compile("@(?:[A-Za-z_$][\\w$]*\\.)*Mixin\\s*\\(");

   /**
    * Checks the materialized target's metadata against its preprocessed source:
    * registered mixins and entrypoints must exist, and every registered mixin
    * must still carry an @Mixin annotation (Mixin aborts the game during
    * PREPARE when a registered class has none).
    */
   private static void validate(Path javaRoot, Path resourcesRoot) {
      List<String> failures = new ArrayList<>();
      Path mixinConfigFile = resourcesRoot.resolve("cnclient.mixins.json");
      Map<String, Object> mixinConfig = null;
      if (Files.exists(mixinConfigFile)) {
         mixinConfig = asObject(readJson(mixinConfigFile, failures));
         if (mixinConfig != null && mixinConfig.get("package") instanceof String packageName) {
            Path packageDir = javaRoot.resolve(packageName.replace('.', '/'));
            Set<String> available = new LinkedHashSet<>();
            if (Files.isDirectory(packageDir)) {
               try (Stream<Path> files = Files.walk(packageDir)) {
                  files.filter(Files::isRegularFile)
                     .filter(file -> file.getFileName().toString().endsWith(".java"))
                     .forEach(file -> {
                        String name = file.getFileName().toString();
                        available.add(name.substring(0, name.length() - ".java".length()));
                     });
               } catch (IOException failure) {
                  failures.add(packageDir + ": " + failure.getMessage());
               }
            }
            List<Object> listed = mixinConfig.get("mixins") instanceof List<?> list ? new ArrayList<>(list) : List.of();
            Set<String> seen = new LinkedHashSet<>();
            for (Object entry : listed) {
               String name = String.valueOf(entry);
               if (!seen.add(name)) {
                  failures.add(mixinConfigFile + ": duplicate mixin entry '" + name + "'");
               }
               if (!available.contains(name)) {
                  failures.add(mixinConfigFile + ": mixin '" + name + "' is listed but " + packageName + "." + name + " does not exist for this version");
                  continue;
               }
               Path source = packageDir.resolve(name + ".java");
               if (!hasMixinAnnotation(source)) {
                  failures.add(mixinConfigFile + ": mixin '" + name + "' is registered but " + source + " has no @Mixin annotation for this version");
               }
            }
         }
      }

      Path modMetadataFile = resourcesRoot.resolve("fabric.mod.json");
      if (Files.exists(modMetadataFile)) {
         Map<String, Object> metadata = asObject(readJson(modMetadataFile, failures));
         if (metadata != null && metadata.get("entrypoints") instanceof Map<?, ?> entrypoints) {
            for (Map.Entry<?, ?> entry : entrypoints.entrySet()) {
               String key = String.valueOf(entry.getKey());
               Object value = entry.getValue();
               List<?> values = value instanceof List<?> list ? list : List.of(value);
               for (Object candidate : values) {
                  Object className = candidate instanceof Map<?, ?> map ? map.get("value") : candidate;
                  if (!(className instanceof String classNameText)) {
                     continue;
                  }
                  Path classFile = javaRoot.resolve(classNameText.replace('.', '/') + ".java");
                  if (!Files.exists(classFile)) {
                     failures.add(modMetadataFile + ": entrypoint '" + key + "' references missing class " + classNameText);
                  }
               }
            }
         }
      }

      if (mixinConfig != null && mixinConfig.get("plugin") instanceof String plugin) {
         Path pluginFile = javaRoot.resolve(plugin.replace('.', '/') + ".java");
         if (!Files.exists(pluginFile)) {
            failures.add(mixinConfigFile + ": mixin plugin " + plugin + " does not exist");
         }
      }

      if (!failures.isEmpty()) {
         System.err.println("multiversion validation failed:");
         for (String failure : failures) {
            System.err.println("  - " + failure);
         }
         System.exit(1);
      }
      System.out.println("multiversion metadata OK");
   }

   @SuppressWarnings("unchecked")
   private static Map<String, Object> asObject(Object value) {
      return value instanceof Map<?, ?> map ? (Map<String, Object>)map : null;
   }

   /**
    * Whether the source declares an @Mixin annotation outside comments.
    * A registered mixin class without one crashes the game at preLaunch, so
    * the build must reject it first.
    */
   private static boolean hasMixinAnnotation(Path source) {
      String text;
      try {
         text = Files.readString(source, StandardCharsets.UTF_8);
      } catch (IOException failure) {
         return false;
      }
      boolean inBlockComment = false;
      for (String line : text.split("\\R", -1)) {
         StringBuilder code = new StringBuilder();
         for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            char next = index + 1 < line.length() ? line.charAt(index + 1) : '\0';
            if (inBlockComment) {
               if (character == '*' && next == '/') {
                  inBlockComment = false;
                  index++;
               }
            } else if (character == '/' && next == '/') {
               break;
            } else if (character == '/' && next == '*') {
               inBlockComment = true;
               index++;
            } else {
               code.append(character);
            }
         }
         if (MIXIN_ANNOTATION.matcher(code).find()) {
            return true;
         }
      }
      return false;
   }

   // ------------------------------------------------------------------ json

   private static void checkJson(String[] files) {
      List<String> failures = new ArrayList<>();
      for (int index = 1; index < files.length; index++) {
         readJson(Path.of(files[index]), failures);
      }
      if (!failures.isEmpty()) {
         for (String failure : failures) {
            System.err.println(failure);
         }
         System.exit(1);
      }
   }

   private static Object readJson(Path file, List<String> failures) {
      try {
         String text = Files.readString(file, StandardCharsets.UTF_8);
         return new JsonParser(text, file.toString()).parse();
      } catch (IOException failure) {
         failures.add(file + ": " + failure.getMessage());
         return null;
      } catch (IllegalArgumentException failure) {
         failures.add(file + ": " + failure.getMessage());
         return null;
      }
   }

   /** Minimal strict JSON parser (objects, arrays, strings, numbers, booleans, null). */
   private static final class JsonParser {
      private final String text;
      private final String file;
      private int index;

      private JsonParser(String text, String file) {
         this.text = text;
         this.file = file;
      }

      private Object parse() {
         Object value = this.value();
         this.skipWhitespace();
         if (this.index < this.text.length()) {
            throw this.error("unexpected trailing content");
         }
         return value;
      }

      private Object value() {
         this.skipWhitespace();
         if (this.index >= this.text.length()) {
            throw this.error("unexpected end of input");
         }
         char character = this.text.charAt(this.index);
         return switch (character) {
            case '{' -> this.object();
            case '[' -> this.array();
            case '"' -> this.string();
            case 't' -> this.literal("true", Boolean.TRUE);
            case 'f' -> this.literal("false", Boolean.FALSE);
            case 'n' -> this.literal("null", null);
            default -> {
               if (character == '-' || (character >= '0' && character <= '9')) {
                  yield this.number();
               }
               throw this.error("unexpected character '" + character + "'");
            }
         };
      }

      private Map<String, Object> object() {
         Map<String, Object> object = new LinkedHashMap<>();
         this.index++; // {
         this.skipWhitespace();
         if (this.peek() == '}') {
            this.index++;
            return object;
         }
         while (true) {
            this.skipWhitespace();
            if (this.peek() != '"') {
               throw this.error("expected object key");
            }
            String key = this.string();
            this.skipWhitespace();
            if (this.peek() != ':') {
               throw this.error("expected ':'");
            }
            this.index++;
            object.put(key, this.value());
            this.skipWhitespace();
            char next = this.peek();
            this.index++;
            if (next == '}') {
               return object;
            }
            if (next != ',') {
               throw this.error("expected ',' or '}'");
            }
         }
      }

      private List<Object> array() {
         List<Object> array = new ArrayList<>();
         this.index++; // [
         this.skipWhitespace();
         if (this.peek() == ']') {
            this.index++;
            return array;
         }
         while (true) {
            array.add(this.value());
            this.skipWhitespace();
            char next = this.peek();
            this.index++;
            if (next == ']') {
               return array;
            }
            if (next != ',') {
               throw this.error("expected ',' or ']'");
            }
         }
      }

      private String string() {
         StringBuilder result = new StringBuilder();
         this.index++; // opening quote
         while (true) {
            if (this.index >= this.text.length()) {
               throw this.error("unterminated string");
            }
            char character = this.text.charAt(this.index++);
            if (character == '"') {
               return result.toString();
            }
            if (character == '\\') {
               if (this.index >= this.text.length()) {
                  throw this.error("unterminated escape");
               }
               char escaped = this.text.charAt(this.index++);
               switch (escaped) {
                  case '"' -> result.append('"');
                  case '\\' -> result.append('\\');
                  case '/' -> result.append('/');
                  case 'b' -> result.append('\b');
                  case 'f' -> result.append('\f');
                  case 'n' -> result.append('\n');
                  case 'r' -> result.append('\r');
                  case 't' -> result.append('\t');
                  case 'u' -> {
                     if (this.index + 4 > this.text.length()) {
                        throw this.error("bad unicode escape");
                     }
                     result.append((char)Integer.parseInt(this.text.substring(this.index, this.index + 4), 16));
                     this.index += 4;
                  }
                  default -> throw this.error("bad escape '\\" + escaped + "'");
               }
            } else {
               result.append(character);
            }
         }
      }

      private Double number() {
         int start = this.index;
         if (this.peek() == '-') {
            this.index++;
         }
         while (this.index < this.text.length() && "0123456789.eE+-".indexOf(this.text.charAt(this.index)) >= 0) {
            this.index++;
         }
         String slice = this.text.substring(start, this.index);
         try {
            return Double.valueOf(slice);
         } catch (NumberFormatException failure) {
            throw this.error("invalid number '" + slice + "'");
         }
      }

      private Object literal(String literal, Object value) {
         if (!this.text.startsWith(literal, this.index)) {
            throw this.error("expected '" + literal + "'");
         }
         this.index += literal.length();
         return value;
      }

      private char peek() {
         return this.index < this.text.length() ? this.text.charAt(this.index) : '\0';
      }

      private void skipWhitespace() {
         while (this.index < this.text.length()) {
            char character = this.text.charAt(this.index);
            if (character == ' ' || character == '\t' || character == '\n' || character == '\r') {
               this.index++;
            } else {
               return;
            }
         }
      }

      private IllegalArgumentException error(String message) {
         return new IllegalArgumentException("invalid JSON at offset " + this.index + ": " + message + " (" + this.file + ")");
      }
   }
}
