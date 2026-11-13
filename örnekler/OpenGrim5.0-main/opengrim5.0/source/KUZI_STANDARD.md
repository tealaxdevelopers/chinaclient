# Kuzi readability acceptance standard

A module, HUD widget, GUI class or hook only passes if:

- The file is valid, balanced Java syntax.
- The real module/class name is used and matches the file.
- Module name, ID, category and description match `mapping/modules.csv`.
- All settings are declared with readable field names and their recovered types,
  bounds and defaults.
- No decoder/crypto/reflection scaffolding remains:
  - no `a<"…">`, `Class.a("…")`, XOR key locals, `CallSite`, `MethodHandles`
  - no `ENCRYPTED`, `???`, `TODO`, `Decompilation failed`
  - no `blockN:` / `labelN:` / `** GOTO` / bytecode dumps
- Natural control flow; no decompiler labels or numbered temporaries.
- Native methods are kept as `native` and annotated with their exact
  native-core EA. They are not replaced with invented Java.
- Unrecovered bodies are explicitly marked; a file full of throwing stubs is
  not considered clean.
- GUI classes have legal sealed/non-sealed modifiers and no duplicate method
  signatures.
- Hooks keep real Minecraft package/class names and no broken braces.
- The build still produces the runnable jar and the jar still launches.
