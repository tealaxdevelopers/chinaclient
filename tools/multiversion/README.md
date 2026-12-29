# Single-Source Multi-Version Build

[Türkçe](README-tr.md) · [Русский](README-ru.md) · [Polish](README-pl.md)

There is exactly one authoritative source tree: `src/`. Both Minecraft 26.1.2
and Minecraft 1.21.11 compile from it. No historical source tree is restored and
no module is duplicated per version.

## Usage

```bash
./tools/multiversion/build.sh all        # all six versions
./tools/multiversion/build.sh 26.1.2
./tools/multiversion/build.sh 26.1
./tools/multiversion/build.sh 26.2
./tools/multiversion/build.sh 1.21.11
./tools/multiversion/build.sh 1.21.8
./tools/multiversion/build.sh 1.21.5   # needs libs, see config/1.21.5/libs/README.txt
```

`all` builds several versions at once (about one per 4 GB of RAM). Set
`CN_JOBS=<n>` to choose; `CN_JOBS=1` builds one by one with live output.
Per-version logs are written to `work/logs/`.

On Windows use Git Bash (installed with Git for Windows): `bash tools/multiversion/build.sh all`. No Linux, WSL or second machine is needed.

Every build verifies the compiled mixins against the real Minecraft jar for
that version (`MultiversionTool.java verify-mixins`): each
`@Shadow`/`@Accessor`/`@Invoker` member and each injector `method = "..."`
reference must exist in the class the mixin is applied to, and an interface
mixin that targets a class may only declare `@Accessor`/`@Invoker` methods
(Mixin aborts the client otherwise). All of this is silent at compile time -
a missing shadow or a non-accessor interface mixin crashes the client at mixin
load, a missing injector target just disables the hook (`defaultRequire` is
0) - so they are checked at build time; missing shadows and invalid interface
mixins fail the build, missing injector targets are printed as warnings.

`MixinInjectorCheck.java` then checks the compiled injectors themselves: the target
method, the `@At` instruction and the handler parameters must match that version's
bytecode, otherwise the build fails (`require = 0` hooks are skipped).

Requires Git with worktree support and a JDK 25 toolchain (Gradle 9 and Loom run on it; the multiversion tool itself is plain Java, so Node.js is not needed). `unzip`
(to inspect the produced jars), and a JDK 25 toolchain (Gradle 9 and Loom run on
it). JDK 21 is used to launch the 1.21.11 build; its bytecode targets Java 21.
The Gradle wrapper fetches Gradle and dependencies, and the Foojay resolver in
`settings.gradle` fetches missing JDKs. `JAVA_21_HOME` / `JAVA_25_HOME` override
the JDK per build; `GRADLE_USER_HOME` selects a shared Gradle cache.

## How version differences are represented

`src/` contains line-level guards where a Minecraft API genuinely differs:

```java
//#if MC_1_21_11          // 1.21.11 + 1.21.8 + 1.21.5 (legacy 1.21.x family)
net.minecraft.client.GuiMessageTag tag = ...;
//#else
net.minecraft.client.multiplayer.chat.GuiMessageTag tag = ...;
//#endif
```

A difference that affects 1.21.8 and 1.21.5 is nested inside the legacy branch
(`MC_1_21_8`); one that affects 1.21.5 alone uses `MC_1_21_5`:

```java
//#if MC_1_21_8
legacy1218OnlyCall();
//#else
legacy111Call();
//#endif
```

The 26.x family works the same way. `MC_26_1_2` is the family guard the shared
source already uses: it covers 26.1, 26.1.2 and 26.2 (26.1.2 is a patch of
26.1, and 26.2 has no locally verified API delta yet). `MC_26_1` narrows to
26.1 only and `MC_26_2` to 26.2 only:

```java
//#if MC_26_2
release262OnlyCall();
//#else
sharedBy261And262();
//#endif
```

`MultiversionTool.java` materializes one variant into a temporary worktree. It never
writes to the repository source. Unchanged files are compiled from the same
bytes for both targets.

Only files that cannot be expressed as source guards live in
`config/1.21.11/`, `config/1.21.8/`, `config/1.21.5/`, `config/26.1/` and
`config/26.2/`:

- `build.gradle`, `gradle.properties`, `settings.gradle`, wrapper properties —
  different Minecraft/Fabric API versions, mappings, Loom plugin and toolchain
  release level.
- `libs/` — version-specific dependency jars.
- `resources/` — `fabric.mod.json`, `cnclient.mixins.json`, `cnclient.accesswidener`,
  language files and one shader. JSON cannot contain guards, so these are the
  minimal metadata/resources that genuinely differ.

`config/26.1.2/` is not needed: the repository root files are already the
26.1.2 configuration. `config/26.1/` and `config/26.2/` only carry the files
that genuinely differ from it (gradle metadata and `fabric.mod.json`); their
preprocessed source is identical to 26.1.2's, so no resources are overlaid.

## Adding a change

- **Common code:** edit `src/` once.
- **Version-specific API difference:** add a guard around only the affected
  lines in the shared file. Both branches live in the same file, so there is
  only one implementation of a module, system or utility.
- **Version-only feature:** guard the whole file and keep it in the same
  source tree.
- **Build metadata:** edit the matching `config/<version>/` file.

Guards may be nested; a nested block is emitted only when every enclosing
branch is active. Unbalanced or duplicated guard markers fail with a file:line
error rather than producing a silently broken source copy.

Both artifacts are written to `release/`:

- `cnclient-fabric-2.4.5.jar` (26.1.2)
- `cnclient-fabric-2.4.5-26.1.jar` (26.1)
- `cnclient-fabric-2.4.5-26.2.jar` (26.2)
- `cnclient-fabric-2.4.5-1.21.11.jar` (1.21.11)
- `cnclient-fabric-2.4.5-1.21.8.jar` (1.21.8)
- `cnclient-fabric-2.4.5-1.21.5.jar` (1.21.5)

## Parity report

Lists what works on some versions and is an empty stand-in on others (stub classes and methods, `null` constants, unregistered mixins). Some gaps are deliberate.

```bash
java tools/multiversion/MultiversionTool.java parity .
```
