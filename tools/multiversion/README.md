# Single-Source Multi-Version Build

One canonical `src/` tree (Minecraft 26.1.2). Each build materializes a version into a temporary git worktree, runs `./gradlew` there, copies the JAR to `release/` and removes the worktree. The repository working tree is never modified.

## Usage

```bash
./tools/multiversion/build.sh all        # both versions
./tools/multiversion/build.sh 26.1.2     # one version
./tools/multiversion/build.sh 1.21.11
```

On Windows use Git Bash: `bash tools/multiversion/build.sh all`.

Requires Git, Java 21 and Java 25. The Gradle wrapper fetches Gradle and dependencies. When `JAVA_21_HOME` / `JAVA_25_HOME` are set, the script selects the matching JDK per build.

## How version differences are resolved

The repository has one `src/`. The verified 1.21.11 file set lives in git history at `ceaa66d4d49d2ddd2f13124829aabb2c748a9308:tools/multiversion/versions/1.21.11` — the tree that was previously used for the 1.21.11 build, including the Vulkan priority fix.

- **26.1.2 build:** plain `HEAD` checkout in a temp worktree, `./gradlew build`.
- **1.21.11 build:** 26.1.2-only files are removed and the version-specific files from that ref are overlaid onto the temp worktree. The VulkanMod guards in `legacy-fixes/` are applied on top, then `./gradlew build`. Shared classes come from `HEAD`.

Nothing is written back to the repository. `gradle/wrapper/gradle-wrapper.jar` is reused from `HEAD`; the wrapper properties select Gradle 9.7.1 for 1.21.11 and 9.9.0 for 26.1.2.

## Adding a change

- **Common code:** edit `src/` once.
- **1.21.11-only code:** keep it reachable in the pinned legacy ref. If a new file is needed, add it there in a commit and update `LEGACY_STORE` in `build.sh`.
- **26.1.2-only code:** add it to `src/`; the 1.21.11 build replaces the whole source tree, so it cannot leak into that build.

Keep the pinned commit reachable — CI checks out with full history (`fetch-depth: 0`).

`release/` holds both artifacts:

- `cnclient-fabric-2.4.5.jar` (26.1.2)
- `cnclient-fabric-2.4.5-1.21.11.jar` (1.21.11)
