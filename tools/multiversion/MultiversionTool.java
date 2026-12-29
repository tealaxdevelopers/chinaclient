import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Single-source multi-version build tool. Replaces the former Node scripts so
 * only a JDK is required.
 *
 * <pre>
 * java MultiversionTool.java preprocess    &lt;src-root&gt; &lt;version&gt;
 * java MultiversionTool.java validate      &lt;java-root&gt; &lt;resources-root&gt;
 * java MultiversionTool.java verify-mixins &lt;java-root&gt; &lt;minecraft-jar&gt; [mixin-config.json]
 * java MultiversionTool.java check-json    &lt;file&gt;...
 * java MultiversionTool.java check-manifest &lt;fabric.mod.json&gt; &lt;minecraft&gt; &lt;java&gt;
 * java MultiversionTool.java parity        &lt;repo-root&gt;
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
         case "verify-mixins" -> verifyMixins(
            Path.of(args[1]),
            Path.of(args[2]),
            args.length > 3 ? Path.of(args[3]) : null
         );
         case "check-json" -> checkJson(args);
         case "check-manifest" -> {
            if (args.length < 4) {
               usage();
            }
            checkManifest(Path.of(args[1]), args[2], args[3]);
         }
         case "parity" -> parity(Path.of(args[1]));
         default -> usage();
      }
   }

   private static void usage() {
      System.err.println("usage: java MultiversionTool.java <preprocess <src-root> <version> | validate <java-root> <resources-root> | verify-mixins <java-root> <minecraft-jar> [mixin-config] | check-json <file>... | check-manifest <fabric.mod.json> <minecraft> <java> | parity <repo-root>>");
      System.exit(2);
   }

   // --------------------------------------------------------------------- parity

   private static final Pattern METHOD_HEADER = Pattern.compile(
      "(?m)^[ \\t]*(?:(?:public|private|protected|static|final|synchronized|default)[ \\t]+)+"
         + "[\\w<>\\[\\],.? ]+[ \\t]+(\\w+)[ \\t]*\\(");
   private static final Pattern NULL_CONSTANT = Pattern.compile(
      "static\\s+final\\s+[\\w<>.]+\\s+(\\w+)\\s*=\\s*null\\s*;");

   /**
    * Lists what works on some versions and is an empty stand-in on others: stub
    * classes and methods, constants left {@code null}, and mixins with a body
    * that no config registers. A report, not a failure: some gaps are deliberate.
    */
   private static void parity(Path repo) {
      Path javaRoot = repo.resolve("src/main/java");
      // finding -> versions that have the stand-in; symbol -> versions that have real code
      Map<String, Set<String>> stubbed = new java.util.TreeMap<>();
      Map<String, Set<String>> real = new HashMap<>();
      try {
         for (String version : ALL) {
            Path copy = Files.createTempDirectory("parity-" + version + "-");
            try {
               List<Path> sources;
               try (Stream<Path> files = Files.walk(javaRoot)) {
                  sources = files.filter(file -> file.toString().endsWith(".java")).toList();
               }
               Set<String> mixins = registeredMixins(repo, version);
               for (Path source : sources) {
                  String name = javaRoot.relativize(source).toString().replace('\\', '/');
                  Path target = copy.resolve(name);
                  Files.createDirectories(target.getParent());
                  Files.copy(source, target);
                  processFile(target, version);
                  String text = stripComments(Files.readString(target));
                  collectParity(name, text, version, stubbed, real);
                  if (name.contains("/mixin/") && text.contains("@Mixin") && !isStubClass(text)) {
                     String simple = name.substring(name.lastIndexOf('/') + 1, name.length() - 5);
                     String key = name + ": mixin registration";
                     (mixins.contains(simple) ? real : stubbed)
                        .computeIfAbsent(key, ignored -> new LinkedHashSet<>()).add(version);
                  }
               }
            } finally {
               try (Stream<Path> files = Files.walk(copy)) {
                  files.sorted(java.util.Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
               }
            }
         }
      } catch (IOException failure) {
         System.err.println("parity failed: " + failure.getMessage());
         System.exit(1);
      }
      int gaps = 0;
      for (Map.Entry<String, Set<String>> gap : stubbed.entrySet()) {
         Set<String> working = real.get(gap.getKey());
         // Overloads and enum-constant bodies can be both on one version: real code wins.
         Set<String> missing = new LinkedHashSet<>(gap.getValue());
         if (working != null) {
            missing.removeAll(working);
         }
         if (working != null && !missing.isEmpty()) {
            System.out.println(gap.getKey() + " | missing on " + String.join(",", missing)
               + " | present on " + String.join(",", working));
            gaps++;
         }
      }
      System.out.println("parity: " + gaps + " gaps");
   }

   private static Set<String> registeredMixins(Path repo, String version) throws IOException {
      String resource = "src/main/resources/cnclient.mixins.json";
      Path overlay = repo.resolve("tools/multiversion/config/" + version + "/resources/" + resource);
      Path config = Files.isRegularFile(overlay) ? overlay : repo.resolve(resource);
      Path copy = Files.createTempFile("parity-mixins-", ".json");
      try {
         Files.copy(config, copy, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
         processFile(copy, version);
         Set<String> names = new HashSet<>();
         Matcher matcher = Pattern.compile("\"([\\w.]+)\"").matcher(Files.readString(copy));
         while (matcher.find()) {
            names.add(matcher.group(1).substring(matcher.group(1).lastIndexOf('.') + 1));
         }
         return names;
      } finally {
         Files.deleteIfExists(copy);
      }
   }

   private static boolean isStubClass(String text) {
      int open = text.indexOf('{');
      return open >= 0 && matchingBrace(text, open) > open
         && text.substring(open + 1, matchingBrace(text, open)).isBlank();
   }

   private static void collectParity(
      String name, String text, String version, Map<String, Set<String>> stubbed, Map<String, Set<String>> real
   ) {
      if (text.indexOf('{') < 0) {
         return;
      }
      (isStubClass(text) ? stubbed : real)
         .computeIfAbsent(name + ": class", ignored -> new LinkedHashSet<>()).add(version);
      Matcher constant = NULL_CONSTANT.matcher(text);
      while (constant.find()) {
         stubbed.computeIfAbsent(name + ": " + constant.group(1), ignored -> new LinkedHashSet<>()).add(version);
      }
      Matcher assigned = Pattern.compile("static\\s+final\\s+[\\w<>.]+\\s+(\\w+)\\s*=\\s*(?!null\\s*;)").matcher(text);
      while (assigned.find()) {
         real.computeIfAbsent(name + ": " + assigned.group(1), ignored -> new LinkedHashSet<>()).add(version);
      }
      Matcher method = METHOD_HEADER.matcher(text);
      while (method.find()) {
         int close = matchingParen(text, method.end() - 1);
         int open = close < 0 ? -1 : text.indexOf('{', close);
         int end = open < 0 ? -1 : matchingBrace(text, open);
         if (end < 0 || text.substring(close, open).contains(";")) {
            continue;
         }
         String key = name + ": " + method.group(1) + "/" + countParameters(text.substring(method.end(), close));
         String body = text.substring(open + 1, end).trim();
         (body.matches("(return( (null|false|0))?;)?") ? stubbed : real)
            .computeIfAbsent(key, ignored -> new LinkedHashSet<>()).add(version);
      }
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
      return MIXIN_ANNOTATION.matcher(stripComments(text)).find();
   }

   // ------------------------------------------------------------ verify-mixins

   private static final Pattern IMPORT_PATTERN = Pattern.compile("(?m)^\\s*import\\s+(static\\s+)?([\\w.$]+)\\s*;");
   private static final Pattern PACKAGE_PATTERN = Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;");
   private static final Pattern TARGETS_ATTRIBUTE = Pattern.compile("\\btargets\\s*=\\s*(\\{[^}]*}|\"[^\"]*\")");
   private static final Pattern CLASS_LITERAL = Pattern.compile("([A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*)\\.class");
   private static final Pattern MEMBER_ANNOTATION = Pattern.compile("@(?:[A-Za-z_$][\\w$]*\\.)*(Shadow|Accessor|Invoker)\\b");
   private static final Pattern INJECTOR_ANNOTATION = Pattern.compile(
      "@(?:[A-Za-z_$][\\w$]*\\.)*(Inject|ModifyExpressionValue|ModifyArgs|ModifyArg|ModifyVariable"
         + "|ModifyConstant|WrapWithCondition|WrapOperation|WrapMethod|Redirect|ModifyReceiver)\\b"
   );
   private static final Pattern STRING_LITERAL = Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"");
   private static final Pattern METHOD_ATTRIBUTE = Pattern.compile("\\bmethod\\s*=\\s*");
   // Legacy targets may name intermediary members directly (they only run on the
   // 1.21.x line, where the runtime namespace is intermediary).
   private static final Pattern INTERMEDIARY_MEMBER = Pattern.compile("^(?:method|field)_\\d+.*$");
   private static final Set<String> OBJECT_METHODS = Set.of(
      "equals", "hashCode", "toString", "clone", "finalize", "getClass", "notify", "notifyAll", "wait"
   );

   /**
    * Verifies every @Shadow/@Accessor/@Invoker member and every injector
    * {@code method = "..."} reference of the registered mixins against the real
    * Minecraft jar for this version. A member that moved to another class still
    * compiles, then crashes when the client loads the mixin ("@Shadow field
    * screen was not located in the target class ..."), so the check runs at
    * build time instead.
    *
    * <pre>java MultiversionTool.java verify-mixins &lt;java-root&gt; &lt;minecraft-jar&gt; [mixin-config.json]</pre>
    */
   private static void verifyMixins(Path javaRoot, Path jarFile, Path mixinConfig) {
      List<String> failures = new ArrayList<>();
      // Injector target misses do not crash (the config sets defaultRequire 0),
      // they silently disable a hook, so they are reported without failing the
      // build. @Shadow misses always abort the client and are fatal.
      List<String> injectorWarnings = new ArrayList<>();
      Set<String> registered = null;
      if (mixinConfig != null && Files.exists(mixinConfig)) {
         Map<String, Object> config = asObject(readJson(mixinConfig, failures));
         if (config != null && config.get("package") instanceof String packageName) {
            registered = new LinkedHashSet<>();
            for (String key : List.of("mixins", "client", "server")) {
               if (config.get(key) instanceof List<?> list) {
                  for (Object entry : list) {
                     registered.add(packageName + "." + entry);
                  }
               }
            }
         }
      }
      int groups = 0;
      int members = 0;
      int injectors = 0;
      Set<String> unresolved = new LinkedHashSet<>();
      try (MinecraftJar jar = new MinecraftJar(jarFile)) {
         List<Path> files = new ArrayList<>();
         try (Stream<Path> walk = Files.walk(javaRoot)) {
            walk.filter(Files::isRegularFile)
               .filter(file -> file.getFileName().toString().endsWith(".java"))
               .forEach(files::add);
         }
         files.sort(null);
         for (Path file : files) {
            String relative = javaRoot.relativize(file).toString().replace('\\', '/');
            relative = relative.substring(0, relative.length() - ".java".length()).replace('/', '.');
            if (registered != null && !registered.contains(relative)) {
               continue;
            }
            String text;
            try {
               text = stripComments(Files.readString(file, StandardCharsets.UTF_8));
            } catch (IOException failure) {
               failures.add(file + ": " + failure.getMessage());
               continue;
            }
            List<MixinGroup> mixinGroups = findMixinGroups(text, jar);
            if (mixinGroups.isEmpty()) {
               continue;
            }
            groups += mixinGroups.size();
            if (isInterfaceMixin(text, mixinGroups.get(0).offset())) {
               boolean classTarget = false;
               for (MixinGroup group : mixinGroups) {
                  for (String internal : group.classNames()) {
                     ClassInfo info = jar.get(internal);
                     if (info != null && !info.isInterface) {
                        classTarget = true;
                        break;
                     }
                  }
                  if (classTarget) {
                     break;
                  }
               }
               if (classTarget) {
                  for (InterfaceMember member : nonAccessorInterfaceMembers(text, mixinGroups.get(0).offset())) {
                     failures.add(
                        file + ":" + lineOf(text, member.offset()) + ": interface mixin on a class target "
                           + "declares " + member.kind() + " '" + member.name() + "'; Mixin requires every method "
                           + "of such a mixin to be an @Accessor/@Invoker"
                     );
                  }
               }
            }
            for (MixinShadow shadow : findShadows(text)) {
               MixinGroup group = groupAt(mixinGroups, shadow.offset());
               if (group == null) {
                  continue;
               }
               if (group.classNames().isEmpty()) {
                  continue;
               }
               members++;
               String failure = checkShadow(jar, group, shadow);
               if (failure != null) {
                  failures.add(file + ":" + lineOf(text, shadow.offset()) + ": " + failure);
               }
            }
            for (InjectorTarget injector : findInjectorTargets(text)) {
               MixinGroup group = groupAt(mixinGroups, injector.offset());
               if (group == null || group.classNames().isEmpty()) {
                  continue;
               }
               if (OBJECT_METHODS.contains(injector.name())
                  || INTERMEDIARY_MEMBER.matcher(injector.name()).matches()) {
                  continue;
               }
               injectors++;
               String failure = checkInjector(jar, group, injector);
               if (failure != null) {
                  injectorWarnings.add(file + ":" + lineOf(text, injector.offset()) + ": " + failure);
               }
            }
            for (MixinGroup group : mixinGroups) {
               if (group.classNames().isEmpty() && group.requested() != null) {
                  unresolved.add(group.requested());
               }
            }
         }
      } catch (IOException failure) {
         failures.add(jarFile + ": " + failure.getMessage());
      }
      if (!failures.isEmpty()) {
         System.err.println("mixin member verification failed:");
         for (String failure : failures) {
            System.err.println("  - " + failure);
         }
         System.exit(1);
      }
      System.out.println(
         "mixin members OK: " + groups + " mixin groups, " + members + " shadow/accessor members, "
            + injectors + " injector targets"
      );
      if (!injectorWarnings.isEmpty()) {
         System.err.println(
            "WARNING: " + injectorWarnings.size()
               + " injector method target(s) do not exist in this version (require=0: the hook silently no-ops):"
         );
         for (String warning : injectorWarnings) {
            System.err.println("  - " + warning);
         }
      }
      if (!unresolved.isEmpty()) {
         System.out.println(
            "  targets not in the jar (libraries/external mods) were skipped: " + String.join(", ", unresolved)
         );
      }
   }

   private enum MemberKind {
      SHADOW_FIELD, SHADOW_METHOD, ACCESSOR, INVOKER
   }

   private record MixinGroup(int offset, List<String> classNames, String requested) {
   }

   private record MixinShadow(MemberKind kind, String name, String explicit, int arity, int offset) {
   }

   private record InjectorTarget(String name, int arity, int offset) {
   }

   private record InterfaceMember(String kind, String name, int offset) {
   }

   private static boolean isInterfaceMixin(String text, int offset) {
      Matcher matcher = Pattern.compile("\\b(class|interface)\\s+[A-Za-z_$][\\w$]*").matcher(text);
      return matcher.find(offset) && "interface".equals(matcher.group(1));
   }

   /**
    * Methods declared by an interface mixin. Mixin only allows such a mixin on
    * a class target when every method is an @Accessor/@Invoker; anything else
    * (helper, default or @Shadow method) aborts the client during PREPARE with
    * "target type mismatch: ... is not an interface".
    */
   private static List<InterfaceMember> nonAccessorInterfaceMembers(String text, int mixinOffset) {
      List<InterfaceMember> offenders = new ArrayList<>();
      Matcher declaration = Pattern.compile("\\b(?:class|interface)\\s+[A-Za-z_$][\\w$]*").matcher(text);
      if (!declaration.find(mixinOffset)) {
         return offenders;
      }
      int open = text.indexOf('{', declaration.end());
      int close = open < 0 ? -1 : matchingBrace(text, open);
      if (close < 0) {
         return offenders;
      }
      int position = open + 1;
      while (position < close) {
         position = skipWhitespace(text, position);
         if (position >= close) {
            break;
         }
         int annotationsStart = position;
         position = skipAnnotations(text, position);
         Set<String> annotations = annotationNames(text.substring(annotationsStart, position));
         int end = declarationEnd(text, position);
         if (end < 0 || end > close) {
            break;
         }
         String member = text.substring(position, end);
         int paren = member.indexOf('(');
         if (paren >= 0) {
            int nameEnd = paren - 1;
            while (nameEnd >= 0 && Character.isWhitespace(member.charAt(nameEnd))) {
               nameEnd--;
            }
            int nameStart = nameEnd;
            while (nameStart >= 0 && isIdentifierPart(member.charAt(nameStart))) {
               nameStart--;
            }
            if (!annotations.contains("Accessor") && !annotations.contains("Invoker")) {
               String name = member.substring(nameStart + 1, nameEnd + 1);
               offenders.add(new InterfaceMember(
                  annotations.contains("Shadow") ? "@Shadow method" : "method", name, position
               ));
            }
         }
         char terminator = text.charAt(end);
         if (terminator == '{') {
            int bodyClose = matchingBrace(text, end);
            if (bodyClose < 0) {
               break;
            }
            position = bodyClose + 1;
         } else if (terminator == '=') {
            position = skipFieldInitializer(text, end + 1, close);
         } else {
            position = end + 1;
         }
      }
      return offenders;
   }

   private static Set<String> annotationNames(String annotations) {
      Set<String> names = new LinkedHashSet<>();
      Matcher matcher = Pattern.compile("@([A-Za-z_$][\\w$.]*)").matcher(annotations);
      while (matcher.find()) {
         String name = matcher.group(1);
         names.add(name.substring(name.lastIndexOf('.') + 1));
      }
      return names;
   }

   private static int skipFieldInitializer(String text, int position, int limit) {
      int depth = 0;
      for (int index = position; index < limit; index++) {
         char character = text.charAt(index);
         if (character == '"' || character == '\'') {
            index = skipLiteral(text, index);
         } else if (character == '(' || character == '[' || character == '{') {
            depth++;
         } else if (character == ')' || character == ']' || character == '}') {
            if (depth == 0) {
               return index;
            }
            depth--;
         } else if (character == ';' && depth == 0) {
            return index + 1;
         }
      }
      return limit;
   }

   /** The @Mixin annotation whose arguments precede an annotation at {@code offset}. */
   private static MixinGroup groupAt(List<MixinGroup> groups, int offset) {
      MixinGroup found = null;
      for (MixinGroup group : groups) {
         if (group.offset() < offset) {
            found = group;
         }
      }
      return found;
   }

   private static int lineOf(String text, int offset) {
      int line = 1;
      for (int index = 0; index < offset && index < text.length(); index++) {
         if (text.charAt(index) == '\n') {
            line++;
         }
      }
      return line;
   }

   private static List<MixinGroup> findMixinGroups(String text, MinecraftJar jar) {
      Map<String, String> imports = new LinkedHashMap<>();
      Matcher importMatcher = IMPORT_PATTERN.matcher(text);
      while (importMatcher.find()) {
         String imported = importMatcher.group(2);
         String simple = imported.substring(imported.lastIndexOf('.') + 1);
         if (importMatcher.group(1) != null) {
            // import static a.b.C.D -> D names the nested class a.b.C$D
            imported = imported.substring(0, imported.lastIndexOf('.')) + "$" + simple;
         }
         imports.putIfAbsent(simple, imported);
      }
      String packageName = "";
      Matcher packageMatcher = PACKAGE_PATTERN.matcher(text);
      if (packageMatcher.find()) {
         packageName = packageMatcher.group(1);
      }
      List<MixinGroup> groups = new ArrayList<>();
      Matcher matcher = MIXIN_ANNOTATION.matcher(text);
      while (matcher.find()) {
         int open = matcher.end() - 1;
         int close = matchingParen(text, open);
         if (close < 0) {
            continue;
         }
         String args = text.substring(open + 1, close);
         List<String> names = new ArrayList<>();
         String requested = null;
         Matcher targetsAttribute = TARGETS_ATTRIBUTE.matcher(args);
         if (targetsAttribute.find()) {
            Matcher literal = STRING_LITERAL.matcher(targetsAttribute.group(1));
            while (literal.find()) {
               String internal = literal.group(1).contains("/")
                  ? literal.group(1)
                  : resolveNested(literal.group(1), jar);
               if (internal == null) {
                  if (requested == null) {
                     requested = literal.group(1);
                  }
               } else {
                  names.add(internal);
               }
            }
         } else {
            Matcher classLiteral = CLASS_LITERAL.matcher(args);
            while (classLiteral.find()) {
               String internal = resolveClassLiteral(classLiteral.group(1), imports, packageName, jar);
               if (internal == null) {
                  if (requested == null) {
                     requested = classLiteral.group(1);
                  }
               } else {
                  names.add(internal);
               }
            }
         }
         groups.add(new MixinGroup(matcher.start(), names, requested));
      }
      return groups;
   }

   private static String resolveClassLiteral(
      String literal, Map<String, String> imports, String packageName, MinecraftJar jar
   ) {
      String[] parts = literal.split("\\.");
      String base = imports.get(parts[0]);
      int next = 1;
      if (base == null) {
         if (parts.length > 1 && Character.isLowerCase(parts[0].charAt(0))) {
            return resolveNested(literal, jar);
         }
         String samePackage = packageName.isEmpty() ? parts[0] : packageName + "." + parts[0];
         if (jar.contains(samePackage.replace('.', '/'))) {
            base = samePackage;
         } else {
            String unique = jar.uniqueSimpleName(parts[0]);
            if (unique == null) {
               return null;
            }
            base = unique.replace('/', '.');
         }
      }
      StringBuilder candidate = new StringBuilder(base);
      for (int index = next; index < parts.length; index++) {
         candidate.append('$').append(parts[index]);
      }
      return resolveNested(candidate.toString(), jar);
   }

   /**
    * Resolves a dotted name to a jar entry. Source writes nested classes with
    * dots too ({@code net.minecraft.Foo.Bar}), so the class part is guessed from
    * the right until the jar knows the name.
    */
   private static String resolveNested(String dotted, MinecraftJar jar) {
      String candidate = dotted;
      while (true) {
         String internal = candidate.replace('.', '/');
         if (jar.contains(internal)) {
            return internal;
         }
         int dot = candidate.lastIndexOf('.');
         if (dot < 0) {
            return null;
         }
         candidate = candidate.substring(0, dot) + '$' + candidate.substring(dot + 1);
      }
   }

   private static List<MixinShadow> findShadows(String text) {
      List<MixinShadow> shadows = new ArrayList<>();
      Matcher matcher = MEMBER_ANNOTATION.matcher(text);
      while (matcher.find()) {
         String annotation = matcher.group(1);
         int position = matcher.end();
         int open = skipWhitespace(text, position);
         String explicit = null;
         if (open < text.length() && text.charAt(open) == '(') {
            int close = matchingParen(text, open);
            if (close < 0) {
               continue;
            }
            explicit = firstStringLiteral(text.substring(open + 1, close));
            position = close + 1;
         }
         int declarationStart = skipAnnotations(text, position);
         int declarationEnd = declarationEnd(text, declarationStart);
         if (declarationEnd < 0) {
            continue;
         }
         String declaration = text.substring(declarationStart, declarationEnd);
         MixinShadow shadow = parseShadow(annotation, explicit, declaration, matcher.start());
         if (shadow != null) {
            shadows.add(shadow);
         }
      }
      return shadows;
   }

   private static MixinShadow parseShadow(String annotation, String explicit, String declaration, int offset) {
      int open = declaration.indexOf('(');
      if (open >= 0) {
         int end = open - 1;
         while (end >= 0 && Character.isWhitespace(declaration.charAt(end))) {
            end--;
         }
         int start = end;
         while (start >= 0 && isIdentifierPart(declaration.charAt(start))) {
            start--;
         }
         if (end < 0) {
            return null;
         }
         String name = declaration.substring(start + 1, end + 1);
         int close = matchingParen(declaration, open);
         String params = close < 0 ? "" : declaration.substring(open + 1, close);
         MemberKind kind = switch (annotation) {
            case "Shadow" -> MemberKind.SHADOW_METHOD;
            case "Accessor" -> MemberKind.ACCESSOR;
            default -> MemberKind.INVOKER;
         };
         return new MixinShadow(kind, name, explicit, countParameters(params), offset);
      }
      Matcher last = Pattern.compile("([A-Za-z_$][\\w$]*)\\s*$").matcher(declaration);
      if (!last.find()) {
         return null;
      }
      MemberKind kind = "Shadow".equals(annotation) ? MemberKind.SHADOW_FIELD : MemberKind.ACCESSOR;
      return new MixinShadow(kind, last.group(1), explicit, -1, offset);
   }

   private static String checkShadow(MinecraftJar jar, MixinGroup group, MixinShadow shadow) {
      boolean resolved = false;
      boolean all = true;
      List<String> present = new ArrayList<>();
      for (String internal : group.classNames()) {
         if (!jar.contains(internal)) {
            continue;
         }
         resolved = true;
         present.add(readableName(internal));
         boolean ok = switch (shadow.kind()) {
            case SHADOW_FIELD -> jar.hasField(internal, shadow.name());
            case SHADOW_METHOD -> jar.hasMethod(internal, shadow.name(), shadow.arity());
            case ACCESSOR -> shadow.explicit() != null
               ? jar.hasField(internal, shadow.explicit())
               : jar.hasField(internal, shadow.name())
                  || jar.hasField(internal, stripAccessorPrefix(shadow.name()));
            case INVOKER -> jar.hasMethod(
               internal,
               shadow.explicit() != null ? shadow.explicit() : shadow.name(),
               shadow.arity()
            );
         };
         all &= ok;
      }
      if (!resolved || all) {
         return null;
      }
      String description = switch (shadow.kind()) {
         case SHADOW_FIELD -> "@Shadow field '" + shadow.name() + "'";
         case SHADOW_METHOD -> "@Shadow method '" + shadow.name() + "' (" + shadow.arity() + " params)";
         case ACCESSOR -> "@Accessor field '" + (shadow.explicit() != null ? shadow.explicit() : shadow.name()) + "'";
         case INVOKER -> "@Invoker method '" + (shadow.explicit() != null ? shadow.explicit() : shadow.name()) + "'";
      };
      return description + " not found in " + String.join(", ", present);
   }

   private static List<InjectorTarget> findInjectorTargets(String text) {
      List<InjectorTarget> targets = new ArrayList<>();
      Matcher matcher = INJECTOR_ANNOTATION.matcher(text);
      while (matcher.find()) {
         int open = skipWhitespace(text, matcher.end());
         if (open >= text.length() || text.charAt(open) != '(') {
            continue;
         }
         int close = matchingParen(text, open);
         if (close < 0) {
            continue;
         }
         String args = text.substring(open + 1, close);
         Matcher attribute = METHOD_ATTRIBUTE.matcher(args);
         while (attribute.find()) {
            int index = skipWhitespace(args, attribute.end());
            List<String> literals = new ArrayList<>();
            if (index < args.length() && args.charAt(index) == '{') {
               int end = args.indexOf('}', index);
               Matcher literal = STRING_LITERAL.matcher(
                  end < 0 ? args.substring(index) : args.substring(index, end)
               );
               while (literal.find()) {
                  literals.add(literal.group(1));
               }
            } else {
               Matcher literal = STRING_LITERAL.matcher(args);
               if (literal.find(index)) {
                  literals.add(literal.group(1));
               }
            }
            for (String literal : literals) {
               for (String part : splitMemberReferences(literal)) {
                  addInjectorTarget(targets, part.trim(), matcher.start());
               }
            }
         }
      }
      return targets;
   }

   /**
    * Splits a method attribute on top-level ';' (multiple targets), leaving the
    * ';' inside descriptors - {@code foo(Lnet/minecraft/Foo;)V} - untouched.
    */
   private static List<String> splitMemberReferences(String literal) {
      List<String> parts = new ArrayList<>();
      int depth = 0;
      int start = 0;
      for (int index = 0; index < literal.length(); index++) {
         char character = literal.charAt(index);
         if (character == '(') {
            depth++;
         } else if (character == ')') {
            depth--;
         } else if (character == ';' && depth == 0) {
            parts.add(literal.substring(start, index));
            start = index + 1;
         }
      }
      parts.add(literal.substring(start));
      return parts;
   }

   private static void addInjectorTarget(List<InjectorTarget> targets, String reference, int offset) {
      if (reference.isEmpty()) {
         return;
      }
      String member = reference;
      // Fully qualified member reference: Lowner;name(desc)ret
      if (member.startsWith("L") && member.contains(";")) {
         member = member.substring(member.indexOf(';') + 1);
      }
      int paren = member.indexOf('(');
      String name;
      int arity;
      if (paren >= 0) {
         name = member.substring(0, paren).trim();
         arity = descriptorArity(member.substring(paren));
      } else {
         name = member.trim();
         arity = -1;
      }
      if (name.isEmpty() || name.contains("*")) {
         return;
      }
      targets.add(new InjectorTarget(name, arity, offset));
   }

   private static String checkInjector(MinecraftJar jar, MixinGroup group, InjectorTarget injector) {
      boolean resolved = false;
      boolean found = false;
      List<String> present = new ArrayList<>();
      for (String internal : group.classNames()) {
         if (!jar.contains(internal)) {
            continue;
         }
         resolved = true;
         present.add(readableName(internal));
         // A multi-target mixin hooks whichever target has the method.
         found |= jar.hasMethod(internal, injector.name(), injector.arity());
      }
      if (!resolved || found) {
         return null;
      }
      String parameters = injector.arity() < 0 ? "" : " (" + injector.arity() + " params)";
      return "injector method target '" + injector.name() + "'" + parameters
         + " not found in " + String.join(", ", present);
   }

   /** Param count of a JVM or source descriptor, e.g. (Ljava/lang/String;I)V. */
   private static int descriptorArity(String descriptor) {
      int count = 0;
      int index = descriptor.indexOf('(') + 1;
      while (index > 0 && index < descriptor.length() && descriptor.charAt(index) != ')') {
         char character = descriptor.charAt(index);
         if (character == '[') {
            index++;
            continue;
         }
         if (character == 'L') {
            int end = descriptor.indexOf(';', index);
            if (end < 0) {
               break;
            }
            index = end + 1;
         } else {
            index++;
         }
         count++;
      }
      return count;
   }

   private static int countParameters(String parameters) {
      if (parameters.isBlank()) {
         return 0;
      }
      int count = 0;
      int depth = 0;
      for (int index = 0; index < parameters.length(); index++) {
         char character = parameters.charAt(index);
         if (character == '<' || character == '(' || character == '[') {
            depth++;
         } else if (character == '>' || character == ')' || character == ']') {
            depth--;
         } else if (character == ',' && depth == 0) {
            count++;
         }
      }
      return count + 1;
   }

   private static String stripAccessorPrefix(String name) {
      for (String prefix : List.of("get", "set", "is")) {
         if (name.startsWith(prefix) && name.length() > prefix.length()) {
            String rest = name.substring(prefix.length());
            return Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
         }
      }
      return name;
   }

   private static String readableName(String internal) {
      return internal.replace('/', '.');
   }

   private static String firstStringLiteral(String text) {
      Matcher matcher = STRING_LITERAL.matcher(text);
      return matcher.find() ? matcher.group(1) : null;
   }

   private static int skipWhitespace(String text, int position) {
      int index = position;
      while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
         index++;
      }
      return index;
   }

   /** Skips stacked annotations ({@code @Nullable}, {@code @Final}, ...) after the one already consumed. */
   private static int skipAnnotations(String text, int position) {
      while (true) {
         int index = skipWhitespace(text, position);
         if (index >= text.length() || text.charAt(index) != '@') {
            return index;
         }
         int nameEnd = index + 1;
         while (nameEnd < text.length()
            && (Character.isLetterOrDigit(text.charAt(nameEnd))
               || text.charAt(nameEnd) == '_'
               || text.charAt(nameEnd) == '$'
               || text.charAt(nameEnd) == '.')) {
            nameEnd++;
         }
         int after = skipWhitespace(text, nameEnd);
         if (after < text.length() && text.charAt(after) == '(') {
            int close = matchingParen(text, after);
            if (close < 0) {
               return index;
            }
            position = close + 1;
         } else {
            position = nameEnd;
         }
      }
   }

   /** End of a field or method declaration: the first ';' or '{' outside (), [], &lt;&gt;. */
   private static int declarationEnd(String text, int position) {
      int depth = 0;
      for (int index = position; index < text.length(); index++) {
         char character = text.charAt(index);
         if (character == '(' || character == '[' || character == '<') {
            depth++;
         } else if (character == '>' && depth > 0) {
            depth--;
         } else if (character == ')' || character == ']') {
            depth--;
         } else if (depth == 0 && (character == ';' || character == '{' || character == '=')) {
            return index;
         }
      }
      return -1;
   }

   private static int matchingParen(String text, int open) {
      int depth = 0;
      for (int index = open; index < text.length(); index++) {
         char character = text.charAt(index);
         if (character == '"' || character == '\'') {
            index = skipLiteral(text, index);
         } else if (character == '(') {
            depth++;
         } else if (character == ')') {
            depth--;
            if (depth == 0) {
               return index;
            }
         }
      }
      return -1;
   }

   private static int matchingBrace(String text, int open) {
      int depth = 0;
      for (int index = open; index < text.length(); index++) {
         char character = text.charAt(index);
         if (character == '"' || character == '\'') {
            index = skipLiteral(text, index);
         } else if (character == '{') {
            depth++;
         } else if (character == '}') {
            depth--;
            if (depth == 0) {
               return index;
            }
         }
      }
      return -1;
   }

   private static int skipLiteral(String text, int start) {
      char quote = text.charAt(start);
      for (int index = start + 1; index < text.length(); index++) {
         char character = text.charAt(index);
         if (character == '\\') {
            index++;
         } else if (character == quote) {
            return index;
         }
      }
      return text.length() - 1;
   }

   private static boolean isIdentifierPart(char character) {
      return Character.isLetterOrDigit(character) || character == '_' || character == '$';
   }

   /** Removes comments while keeping string literals, line count and offsets intact. */
   private static String stripComments(String text) {
      StringBuilder out = new StringBuilder(text.length());
      boolean lineComment = false;
      boolean blockComment = false;
      for (int index = 0; index < text.length(); index++) {
         char character = text.charAt(index);
         char next = index + 1 < text.length() ? text.charAt(index + 1) : '\0';
         if (lineComment) {
            if (character == '\n') {
               lineComment = false;
               out.append(character);
            } else {
               out.append(' ');
            }
            continue;
         }
         if (blockComment) {
            if (character == '*' && next == '/') {
               blockComment = false;
               out.append("  ");
               index++;
            } else {
               out.append(character == '\n' ? character : ' ');
            }
            continue;
         }
         if (character == '"' || character == '\'') {
            int end = skipLiteral(text, index);
            out.append(text, index, end + 1);
            index = end;
            continue;
         }
         if (character == '/' && next == '/') {
            lineComment = true;
            out.append(' ');
            index++;
            continue;
         }
         if (character == '/' && next == '*') {
            blockComment = true;
            out.append(' ');
            index++;
            continue;
         }
         out.append(character);
      }
      return out.toString();
   }

   // ---------------------------------------------------------- class file data

   private static final class MinecraftJar implements AutoCloseable {
      private final ZipFile zip;
      private final Map<String, ClassInfo> classes = new HashMap<>();
      private final Map<String, List<String>> simpleNames = new HashMap<>();

      private MinecraftJar(Path jarFile) throws IOException {
         this.zip = new ZipFile(jarFile.toFile());
         Enumeration<? extends ZipEntry> entries = this.zip.entries();
         while (entries.hasMoreElements()) {
            String name = entries.nextElement().getName();
            if (!name.endsWith(".class")) {
               continue;
            }
            String internal = name.substring(0, name.length() - ".class".length());
            String simple = internal.substring(internal.lastIndexOf('/') + 1);
            int dollar = simple.indexOf('$');
            String top = dollar < 0 ? simple : simple.substring(0, dollar);
            this.simpleNames.computeIfAbsent(top, key -> new ArrayList<>()).add(internal);
         }
      }

      private boolean contains(String internal) {
         return this.zip.getEntry(internal + ".class") != null;
      }

      private ClassInfo get(String internal) {
         if (internal == null) {
            return null;
         }
         if (this.classes.containsKey(internal)) {
            return this.classes.get(internal);
         }
         ClassInfo info = null;
         ZipEntry entry = this.zip.getEntry(internal + ".class");
         if (entry != null) {
            try (InputStream stream = this.zip.getInputStream(entry)) {
               info = parseClass(stream.readAllBytes());
            } catch (IOException | RuntimeException ignored) {
               info = null;
            }
         }
         this.classes.put(internal, info);
         return info;
      }

      private boolean hasField(String internal, String name) {
         Set<String> seen = new HashSet<>();
         String current = internal;
         while (current != null && seen.add(current)) {
            ClassInfo info = this.get(current);
            if (info == null) {
               return false;
            }
            if (info.fields.contains(name)) {
               return true;
            }
            current = info.superName;
         }
         return false;
      }

      private boolean hasMethod(String internal, String name, int arity) {
         return this.hasMethod(internal, name, arity, new HashSet<>());
      }

      private boolean hasMethod(String internal, String name, int arity, Set<String> seen) {
         if (internal == null || !seen.add(internal)) {
            return false;
         }
         ClassInfo info = this.get(internal);
         if (info == null) {
            return false;
         }
         for (String[] method : info.methods) {
            if (method[0].equals(name) && (arity < 0 || descriptorArity(method[1]) == arity)) {
               return true;
            }
         }
         if (this.hasMethod(info.superName, name, arity, seen)) {
            return true;
         }
         for (String iface : info.interfaces) {
            if (this.hasMethod(iface, name, arity, seen)) {
               return true;
            }
         }
         return false;
      }

      /** A simple name that maps to exactly one class, preferring net/minecraft when ambiguous. */
      private String uniqueSimpleName(String simple) {
         List<String> candidates = this.simpleNames.get(simple);
         if (candidates == null) {
            return null;
         }
         if (candidates.size() == 1) {
            return candidates.get(0);
         }
         String minecraft = null;
         for (String candidate : candidates) {
            if (candidate.startsWith("net/minecraft/")) {
               if (minecraft != null) {
                  return null;
               }
               minecraft = candidate;
            }
         }
         return minecraft;
      }

      @Override
      public void close() throws IOException {
         this.zip.close();
      }
   }

   private static final class ClassInfo {
      private String superName;
      private boolean isInterface;
      private final List<String> interfaces = new ArrayList<>();
      private final Set<String> fields = new LinkedHashSet<>();
      private final List<String[]> methods = new ArrayList<>();
   }

   /** Minimal class file reader: constant pool, super type, interfaces, fields and methods. */
   private static ClassInfo parseClass(byte[] bytes) throws IOException {
      DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
      if (in.readInt() != 0xCAFEBABE) {
         throw new IOException("not a class file");
      }
      in.readUnsignedShort();
      in.readUnsignedShort();
      int constantCount = in.readUnsignedShort();
      String[] utf8 = new String[constantCount];
      int[] classNameIndexes = new int[constantCount];
      for (int index = 1; index < constantCount; index++) {
         int tag = in.readUnsignedByte();
         switch (tag) {
            case 1 -> utf8[index] = in.readUTF();
            case 7 -> classNameIndexes[index] = in.readUnsignedShort();
            case 8, 16, 19, 20 -> in.skipBytes(2);
            case 15 -> in.skipBytes(3);
            case 3, 4, 9, 10, 11, 12, 17, 18 -> in.skipBytes(4);
            case 5, 6 -> {
               in.skipBytes(8);
               index++;
            }
            default -> throw new IOException("bad constant pool tag " + tag);
         }
      }
      int access = in.readUnsignedShort();
      int thisClass = in.readUnsignedShort();
      int superClass = in.readUnsignedShort();
      ClassInfo info = new ClassInfo();
      info.isInterface = (access & 0x0200) != 0;
      info.superName = superClass == 0 ? null : utf8[classNameIndexes[superClass]];
      int interfaceCount = in.readUnsignedShort();
      for (int index = 0; index < interfaceCount; index++) {
         info.interfaces.add(utf8[classNameIndexes[in.readUnsignedShort()]]);
      }
      int fieldCount = in.readUnsignedShort();
      for (int index = 0; index < fieldCount; index++) {
         in.readUnsignedShort();
         int nameIndex = in.readUnsignedShort();
         in.readUnsignedShort();
         skipAttributes(in);
         info.fields.add(utf8[nameIndex]);
      }
      int methodCount = in.readUnsignedShort();
      for (int index = 0; index < methodCount; index++) {
         in.readUnsignedShort();
         int nameIndex = in.readUnsignedShort();
         int descriptorIndex = in.readUnsignedShort();
         skipAttributes(in);
         info.methods.add(new String[]{utf8[nameIndex], utf8[descriptorIndex]});
      }
      return info;
   }

   private static void skipAttributes(DataInputStream in) throws IOException {
      int count = in.readUnsignedShort();
      for (int index = 0; index < count; index++) {
         in.readUnsignedShort();
         in.skipBytes(in.readInt());
      }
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

   /**
    * Validates the fabric.mod.json that Loom emitted into the jar. Loom rewrites
    * it with Gson when it injects the included jars, so {@code >=} arrives as
    * unicode escapes: match parsed values, never raw text.
    */
   private static void checkManifest(Path file, String expectedMinecraft, String expectedJava) {
      List<String> failures = new ArrayList<>();
      Object parsed = readJson(file, failures);
      if (parsed != null) {
         Map<String, Object> root = asObject(parsed);
         Map<String, Object> depends = root == null ? null : asObject(root.get("depends"));
         Map<?, ?> dependencies = depends == null ? Map.of() : depends;
         checkDependency(dependencies, "minecraft", expectedMinecraft, failures);
         checkDependency(dependencies, "java", expectedJava, failures);
      }
      if (!failures.isEmpty()) {
         for (String failure : failures) {
            System.err.println("MANIFEST CHECK FAILED: " + failure);
         }
         System.exit(1);
      }
   }

   private static void checkDependency(Map<?, ?> depends, String key, String expected, List<String> failures) {
      Object value = depends.get(key);
      if (!(value instanceof String actual)) {
         failures.add("missing string dependency \"" + key + "\" (expected \"" + expected + "\")");
      } else if (!expected.equals(actual)) {
         failures.add("\"" + key + "\" is \"" + actual + "\", expected \"" + expected + "\"");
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
