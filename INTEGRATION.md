# Virtualization engine integration (BlackBox) — status & how to finish it

This branch (`virtualization-blackbox`) reworks AppVault from the managed-profile
approach into an **APK virtualization** cloner: many clones of the same app,
**no work profile, no root**. Clones are isolated by `userId` (0, 1, 2, …).

## TL;DR honest status

| Part | State |
|------|-------|
| Host integration code (`AppVaultApp`, `virtual/VirtualAppConfig`, `virtual/CloneManager`, UI) | Written against the **real** BlackBox 2.1.0 API |
| Engine source | **Vendored** under `engine/blackbox-2.1.0/` (Apache-2.0) |
| Builds in this repo as-is | **No.** The engine is not wired in yet and needs a toolchain revival |
| Runs on modern Android (13/14/15) | **Unlikely without porting** — see below |

> Why vendored and not a Gradle dependency: the upstream repo `FBlackBox/BlackBox`
> was **deleted by its author** (only an Apache-2.0 snapshot at tag `2.1.0` remains).
> There is no Maven/JitPack artifact to depend on, so the source is included here.

## What the engine needs (the hard parts)

The engine is from ~2021 and was built with:

- **AGP 4.0.1**, Kotlin 1.4.31, `jcenter()` (now shut down)
- `compileSdk` 28–30, target **API 30** (Android 11)
- **Android NDK + CMake** native code (Pine ART inline hooking) — no prebuilt `.so`
- `me.weishu:free_reflection` to bypass the hidden-API blacklist

So getting it to build/run is a **porting project**, not a drop-in.

## Two ways to finish it

### Option A — pin the whole project to the engine's era (fastest to "it builds")
1. Use **JDK 11** and **Gradle 6.5** + **AGP 4.0.1** for the root project.
2. Replace dead `jcenter()` with `mavenCentral()` and resolve the few deps that
   only lived on jcenter (some are on `jitpack.io` already).
3. Install the **Android NDK** (r21-era) and ensure `cmake` is available.
4. Wire the modules in `settings.gradle(.kts)` (see commented lines there) and
   set each `projectDir` to the vendored folder.
5. Uncomment `implementation(project(":Bcore"))` in `app/build.gradle`.
6. Build and test on a device running **Android 8–11**.

### Option B — modernize the engine (more work, supports newer Android)
1. Migrate engine modules to AGP 8.x DSL (remove `dexOptions`, `jcenter`, etc.).
2. Rebuild the native libs with a current NDK.
3. Fix the framework hooks for Android 12+ (this is the real effort: hidden-API,
   process/seccomp, scoped storage, and changed system-service signatures all
   break virtualization across versions).

## How the host code plugs in (already done here)

- `AppVaultApp.attachBaseContext()` → `BlackBoxCore.get().doAttachBaseContext(base, VirtualAppConfig(pkg))`
- `AppVaultApp.onCreate()` → `BlackBoxCore.get().doCreate()`
- Cloning (the answer to "many clones"):
  ```kotlin
  // a clone is a userId; install the same package under 0,1,2,... for N copies
  CloneManager.createClone(packageName, userId)   // installPackageAsUser
  CloneManager.launchClone(packageName, userId)   // launchApk
  ```
- `CloneManager.nextCloneIndex(pkg)` picks the next free clone number, so tapping
  the same app repeatedly keeps adding instances.

## Reality check

- **Google Play**: virtualization apps violate Play policy → distribute via sideload.
- **Stability**: even when working, these engines break per Android release.
- **Legality/ethics**: only clone apps you are licensed to run. The upstream was
  pulled because the tech was widely abused — keep usage legitimate.

If modern-Android support with low maintenance matters more than "no work profile",
the managed-profile approach on the `appvault-secure-container` branch is the
robust, Play-friendly alternative (limited to 1 clone per app).
