import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Checks the compiled injectors of every registered mixin against the Minecraft
 * jar: target method, {@code @At} instruction and handler signature, plus writes
 * to final fields. javac cannot see any of these, so a mismatch otherwise only
 * shows up as a crash in the game.
 *
 * <pre>java -cp asm.jar;asm-tree.jar MixinInjectorCheck.java &lt;classes-dir&gt; &lt;minecraft-jar&gt; &lt;mixin-config.json&gt;</pre>
 */
public final class MixinInjectorCheck {
   private static final List<String> INJECTORS = List.of("Inject", "Redirect", "ModifyArg", "ModifyArgs",
      "ModifyVariable", "ModifyConstant", "ModifyExpressionValue", "ModifyReturnValue", "ModifyReceiver",
      "WrapOperation", "WrapWithCondition", "WrapMethod");
   private static final List<String> SUGAR = List.of("Local", "Share", "Cancellable");

   private static final List<String> errors = new ArrayList<>();
   private static int checked;

   public static void main(String[] args) throws IOException {
      if (args.length != 3) {
         System.err.println("usage: MixinInjectorCheck <classes-dir> <minecraft-jar> <mixin-config.json>");
         System.exit(2);
      }
      Path classes = Path.of(args[0]);
      String config = Files.readString(Path.of(args[2]), StandardCharsets.UTF_8);
      Matcher pkg = Pattern.compile("\"package\"\\s*:\\s*\"([^\"]+)\"").matcher(config);
      if (!pkg.find()) {
         throw new IOException("mixin config has no package");
      }
      String base = pkg.group(1).replace('.', '/') + "/";
      try (JarFile jar = new JarFile(args[1])) {
         Matcher lists = Pattern.compile("\"(mixins|client|server)\"\\s*:\\s*\\[([^\\]]*)]").matcher(config);
         while (lists.find()) {
            Matcher name = Pattern.compile("\"([^\"]+)\"").matcher(lists.group(2));
            while (name.find()) {
               Path file = classes.resolve(base + name.group(1).replace('.', '/') + ".class");
               checkMixin(jar, read(Files.readAllBytes(file)));
            }
         }
      }
      errors.forEach(error -> System.err.println("  " + error));
      if (!errors.isEmpty()) {
         System.err.println("MIXIN INJECTOR CHECK FAILED: " + errors.size() + " problem(s)");
         System.exit(1);
      }
      System.out.println("mixin injectors OK: " + checked + " handler/target pairs");
   }

   private static ClassNode read(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
      return node;
   }

   private static List<AnnotationNode> annotations(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
      List<AnnotationNode> all = new ArrayList<>();
      if (visible != null) {
         all.addAll(visible);
      }
      if (invisible != null) {
         all.addAll(invisible);
      }
      return all;
   }

   private static String simpleName(AnnotationNode annotation) {
      String desc = annotation.desc.substring(0, annotation.desc.length() - 1);
      return desc.substring(Math.max(desc.lastIndexOf('/'), desc.lastIndexOf('$')) + 1);
   }

   private static Object value(AnnotationNode annotation, String key) {
      if (annotation.values != null) {
         for (int i = 0; i < annotation.values.size(); i += 2) {
            if (key.equals(annotation.values.get(i))) {
               return annotation.values.get(i + 1);
            }
         }
      }
      return null;
   }

   private static List<?> list(Object value) {
      if (value == null) {
         return List.of();
      }
      return value instanceof List<?> values ? values : List.of(value);
   }

   private static void checkMixin(JarFile jar, ClassNode mixin) throws IOException {
      List<String> targets = new ArrayList<>();
      for (AnnotationNode annotation : annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations)) {
         if (simpleName(annotation).equals("Mixin")) {
            list(value(annotation, "value")).forEach(type -> targets.add(((Type) type).getInternalName()));
            list(value(annotation, "targets")).forEach(name -> targets.add(((String) name).replace('.', '/')));
         }
      }
      for (String target : targets) {
         JarEntry entry = jar.getJarEntry(target + ".class");
         if (entry == null) {
            continue; // library or optional mod class; nothing to compare against
         }
         ClassNode node;
         try (InputStream stream = jar.getInputStream(entry)) {
            node = read(stream.readAllBytes());
         }
         for (MethodNode handler : mixin.methods) {
            for (AnnotationNode annotation : annotations(handler.visibleAnnotations, handler.invisibleAnnotations)) {
               if (INJECTORS.contains(simpleName(annotation))) {
                  checkInjector(mixin, handler, annotation, node);
               }
            }
         }
         checkFieldWrites(jar, mixin, node);
      }
   }

   /**
    * The JVM only lets a constructor write a final field. Mixin strips the flag
    * for {@code @Mutable} members; without it the write throws IllegalAccessError
    * the first time it runs.
    */
   private static void checkFieldWrites(JarFile jar, ClassNode mixin, ClassNode target) throws IOException {
      String mixinName = mixin.name.substring(mixin.name.lastIndexOf('/') + 1);
      for (MethodNode method : mixin.methods) {
         for (AnnotationNode annotation : annotations(method.visibleAnnotations, method.invisibleAnnotations)) {
            if (!simpleName(annotation).equals("Accessor") || Type.getArgumentTypes(method.desc).length != 1) {
               continue;
            }
            String name = (String) value(annotation, "value");
            if (name == null || name.isEmpty()) {
               name = method.name.substring(method.name.lastIndexOf('$') + 1);
               name = Character.toLowerCase(name.charAt(3)) + name.substring(4);
            }
            if (isFinal(jar, target.name, name) && !isMutable(method.visibleAnnotations, method.invisibleAnnotations)) {
               errors.add(mixinName + "." + method.name + ": @Accessor setter for final " + target.name + "." + name
                  + " needs @Mutable");
            }
         }
         if (method.name.equals("<init>") || method.name.equals("<clinit>")) {
            continue;
         }
         for (AbstractInsnNode insn : method.instructions) {
            if (!(insn instanceof FieldInsnNode write) || (write.getOpcode() != 0xB5 && write.getOpcode() != 0xB3)) {
               continue;
            }
            String owner = write.owner;
            if (owner.equals(mixin.name)) {
               boolean frozen = mixin.fields.stream().anyMatch(f -> f.name.equals(write.name)
                  && annotations(f.visibleAnnotations, f.invisibleAnnotations).stream()
                     .anyMatch(a -> simpleName(a).equals("Shadow"))
                  && !isMutable(f.visibleAnnotations, f.invisibleAnnotations));
               if (!frozen) {
                  continue;
               }
               owner = target.name;
            }
            if (isFinal(jar, owner, write.name)) {
               errors.add(mixinName + "." + method.name + ": writes final " + owner + "." + write.name
                  + " (needs @Mutable)");
            }
         }
      }
   }

   private static boolean isMutable(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
      return annotations(visible, invisible).stream().anyMatch(a -> simpleName(a).equals("Mutable"));
   }

   /** Looks the field up in {@code owner} and its superclasses inside the Minecraft jar. */
   private static boolean isFinal(JarFile jar, String owner, String name) throws IOException {
      while (owner != null) {
         JarEntry entry = jar.getJarEntry(owner + ".class");
         if (entry == null) {
            return false;
         }
         ClassNode node;
         try (InputStream stream = jar.getInputStream(entry)) {
            node = read(stream.readAllBytes());
         }
         for (var field : node.fields) {
            if (field.name.equals(name)) {
               return (field.access & 0x10) != 0;
            }
         }
         owner = node.superName;
      }
      return false;
   }

   private static void checkInjector(ClassNode mixin, MethodNode handler, AnnotationNode injector, ClassNode target) {
      // Mixin refuses a selector owned by another class while parsing it, so this
      // crashes even with require = 0.
      for (Object reference : list(value(injector, "method"))) {
         String method = (String) reference;
         int end = method.indexOf(';');
         if (!Boolean.FALSE.equals(value(injector, "remap")) && method.startsWith("L") && end > 0
               && end < method.indexOf('(') && !method.substring(1, end).equals(target.name)) {
            errors.add(mixin.name.substring(mixin.name.lastIndexOf('/') + 1) + "." + handler.name
               + ": selector names " + method.substring(1, end) + " but the target is " + target.name);
            return;
         }
      }
      Integer require = (Integer) value(injector, "require");
      if (require != null && require == 0) {
         return;
      }
      // remap = false names runtime (intermediary) members, absent from the named jar.
      if (Boolean.FALSE.equals(value(injector, "remap"))) {
         return;
      }
      String kind = simpleName(injector);
      String where = mixin.name.substring(mixin.name.lastIndexOf('/') + 1) + "." + handler.name + " @" + kind;
      for (Object reference : list(value(injector, "method"))) {
         String method = (String) reference;
         if (method.contains("*")) {
            continue;
         }
         if (method.startsWith("L") && method.indexOf(';') >= 0 && method.indexOf(';') < method.indexOf('(')) {
            method = method.substring(method.indexOf(';') + 1);
         }
         int paren = method.indexOf('(');
         String name = paren < 0 ? method : method.substring(0, paren);
         String desc = paren < 0 ? null : method.substring(paren);
         List<MethodNode> matches = target.methods.stream()
            .filter(m -> m.name.equals(name) && (desc == null || m.desc.equals(desc))).toList();
         if (matches.isEmpty()) {
            errors.add(where + ": " + target.name + " has no method " + method);
            continue;
         }
         checked++;
         List<String> problems = new ArrayList<>();
         boolean fits = false;
         for (MethodNode match : matches) {
            String problem = checkTarget(handler, kind, injector, match);
            if (problem == null) {
               fits = true;
               break;
            }
            problems.add(problem);
         }
         if (!fits) {
            errors.add(where + " -> " + target.name + "." + method + ": " + problems.get(0));
         }
      }
   }

   private static String checkTarget(MethodNode handler, String kind, AnnotationNode injector, MethodNode target) {
      Type[] handlerArgs = handlerArgs(handler);
      Type[] targetArgs = Type.getArgumentTypes(target.desc);
      Type targetReturn = Type.getReturnType(target.desc);
      if ((target.access & 0x0008) != 0 && (handler.access & 0x0008) == 0) {
         return "handler must be static";
      }
      List<AbstractInsnNode> found = null;
      for (Object item : list(value(injector, "at"))) {
         AnnotationNode at = (AnnotationNode) item;
         String point = (String) value(at, "value");
         String reference = (String) value(at, "target");
         if (reference == null || !(point.startsWith("INVOKE") || point.equals("FIELD") || point.equals("NEW"))) {
            continue;
         }
         List<AbstractInsnNode> matches = find(target, point, reference);
         Integer ordinal = (Integer) value(at, "ordinal");
         if (matches.size() <= (ordinal == null ? 0 : Math.max(ordinal, 0))) {
            return "@At(" + point + ") target not found" + (ordinal == null ? "" : " at ordinal " + ordinal)
               + ": " + reference;
         }
         found = matches;
      }
      if (kind.equals("Inject")) {
         int callback = -1;
         for (int i = 0; i < handlerArgs.length; i++) {
            if (handlerArgs[i].getDescriptor().contains("/CallbackInfo")) {
               callback = i;
               break;
            }
         }
         if (callback < 0) {
            return "handler has no CallbackInfo";
         }
         boolean returnable = handlerArgs[callback].getInternalName().endsWith("Returnable");
         if (returnable == (targetReturn.getSort() == Type.VOID)) {
            return "wrong CallbackInfo type for return " + targetReturn.getClassName();
         }
         if (callback > 0 && !startsWith(handlerArgs, 0, targetArgs, callback == targetArgs.length)) {
            return "captured parameters do not match " + target.desc;
         }
         return null;
      }
      if (kind.equals("ModifyReturnValue")) {
         return handlerArgs.length > 0 && handlerArgs[0].equals(targetReturn) ? null
            : "first parameter must be " + targetReturn.getClassName();
      }
      if (found == null || !(found.get(0) instanceof MethodInsnNode call)) {
         return null;
      }
      List<Type> operands = new ArrayList<>();
      if (call.getOpcode() != 0xB8) { // not INVOKESTATIC: the receiver comes first
         operands.add(Type.getObjectType(call.owner));
      }
      operands.addAll(List.of(Type.getArgumentTypes(call.desc)));
      if (kind.equals("ModifyExpressionValue")) {
         Type result = Type.getReturnType(call.desc);
         return handlerArgs.length > 0 && compatible(handlerArgs[0], result) ? null
            : "first parameter must be " + result.getClassName();
      }
      if (kind.equals("Redirect") || kind.equals("WrapOperation") || kind.equals("WrapWithCondition")) {
         Type[] expected = operands.toArray(new Type[0]);
         if (call.name.equals("<init>")) {
            return null;
         }
         if (!startsWith(handlerArgs, 0, expected, handlerArgs.length >= expected.length)) {
            return "parameters do not match the invoked " + call.owner + "." + call.name + call.desc;
         }
      }
      return null;
   }

   /** Handler parameters without MixinExtras sugar (@Local, @Share, ...). */
   private static Type[] handlerArgs(MethodNode handler) {
      Type[] all = Type.getArgumentTypes(handler.desc);
      List<Type> kept = new ArrayList<>();
      for (int i = 0; i < all.length; i++) {
         if (!hasSugar(handler.invisibleParameterAnnotations, i) && !hasSugar(handler.visibleParameterAnnotations, i)) {
            kept.add(all[i]);
         }
      }
      return kept.toArray(new Type[0]);
   }

   private static boolean hasSugar(List<AnnotationNode>[] parameters, int index) {
      return parameters != null && index < parameters.length && parameters[index] != null
         && parameters[index].stream().anyMatch(a -> SUGAR.contains(simpleName(a)));
   }

   private static boolean startsWith(Type[] actual, int offset, Type[] expected, boolean complete) {
      if (!complete || actual.length < offset + expected.length) {
         return false;
      }
      for (int i = 0; i < expected.length; i++) {
         if (!compatible(actual[offset + i], expected[i])) {
            return false;
         }
      }
      return true;
   }

   /** Reference types may be widened by the handler (@Coerce, generics); primitives may not. */
   private static boolean compatible(Type handler, Type target) {
      if (target.getSort() < Type.ARRAY || handler.getSort() < Type.ARRAY) {
         return handler.equals(target);
      }
      return true;
   }

   private static List<AbstractInsnNode> find(MethodNode method, String point, String reference) {
      String owner = null;
      String rest = reference;
      if (point.equals("NEW")) {
         String type = reference.startsWith("(")
            ? Type.getReturnType(reference).getInternalName()
            : reference.replaceAll("^L|;$", "").replace('.', '/');
         List<AbstractInsnNode> news = new ArrayList<>();
         for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof TypeInsnNode node && node.getOpcode() == 0xBB && node.desc.equals(type)) {
               news.add(insn);
            }
         }
         return news;
      }
      if (rest.startsWith("L") && rest.indexOf(';') > 0
            && (rest.indexOf('(') < 0 || rest.indexOf(';') < rest.indexOf('('))) {
         owner = rest.substring(1, rest.indexOf(';'));
         rest = rest.substring(rest.indexOf(';') + 1);
      }
      int split = point.equals("FIELD") ? rest.indexOf(':') : rest.indexOf('(');
      String name = split < 0 ? rest : rest.substring(0, split);
      String desc = split < 0 ? null : rest.substring(point.equals("FIELD") ? split + 1 : split);
      List<AbstractInsnNode> matches = new ArrayList<>();
      for (AbstractInsnNode insn : method.instructions) {
         if (point.equals("FIELD") && insn instanceof FieldInsnNode field) {
            if ((owner == null || field.owner.equals(owner)) && field.name.equals(name)
                  && (desc == null || field.desc.equals(desc))) {
               matches.add(insn);
            }
         } else if (!point.equals("FIELD") && insn instanceof MethodInsnNode call) {
            if ((owner == null || call.owner.equals(owner)) && call.name.equals(name)
                  && (desc == null || call.desc.equals(desc))) {
               matches.add(insn);
            }
         }
      }
      return matches;
   }
}
