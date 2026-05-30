# AppVault — secure container with an app cloner

AppVault is a proof-of-concept Android app that creates an isolated **secure
container** and lets you run **clones** of your installed apps inside it. The
container is a standard Android **managed profile** — the very same OS mechanism
that powers Samsung Knox / Secure Folder and open-source apps such as Shelter
and Island.

No root, no APK virtualization hacks: everything is built on the official
`DevicePolicyManager` APIs, so the approach is stable and Play-policy friendly.

> Status: foundation / educational project. The end-to-end clone flow exercises
> real platform APIs but is best tested on a physical device or a Google APIs
> emulator image (managed-profile provisioning is not available on every image).

## How it works

```
Personal profile                         Secure container (managed profile)
─────────────────                        ──────────────────────────────────
MainActivity ── provisioning intent ───▶ system creates the managed profile
AppListActivity                          ContainerAdminReceiver
  pick an app                              .onProfileProvisioningComplete()
  CloneLauncher.requestClone() ──cross──▶ CloneTrampolineActivity
                                           AppCloner
CrossProfileCloneService ◀──bind across──   bindDeviceAdminServiceAsUser()
  exposes the source APK splits             pulls APK splits, then
                                            PackageInstaller installs the clone
```

Key pieces:

| File | Role |
|------|------|
| `ContainerManager` | Detects support, starts provisioning, finishes container setup, removes the container. |
| `admin/ContainerAdminReceiver` | `DeviceAdminReceiver`; becomes Profile Owner of the container. |
| `clone/ICrossProfileClone.aidl` | Cross-profile interface used to stream APK splits. |
| `clone/CrossProfileCloneService` | Runs in the personal profile; hands out source APKs. |
| `clone/AppCloner` | Runs in the container; binds across profiles and installs the clone. |
| `clone/CloneTrampolineActivity` | Container-side entry point reached via a cross-profile intent. |
| `clone/InstallResultReceiver` | Surfaces `PackageInstaller` results. |

## Build

Requirements: JDK 17 or 21 (AGP 8.5 does not yet support JDK 25), Android SDK 34.

```bash
# point the build at your SDK (or create local.properties with sdk.dir=...)
export ANDROID_HOME=/path/to/android-sdk

./gradlew :app:assembleDebug
# => app/build/outputs/apk/debug/app-debug.apk
```

Or just open the project in Android Studio and press Run.

## Run

1. Install and open AppVault, tap **Create secure container** and confirm the
   system's work-profile setup dialog.
2. Tap **Clone an app**, pick an app — a badged clone appears in the container.
3. **Remove container** wipes the profile and every clone in one step.

## Limitations & notes

- A clone is a *fresh* install in an isolated profile: it does **not** copy the
  original app's data/login. That is by design (isolation), same as Knox.
- Provisioning requires a device/image that supports managed profiles
  (`android.software.managed_users`).
- Some apps may need their splits/ABI to match the device; the installer copies
  every split reported by `PackageManager`.
- This project intentionally avoids in-process APK virtualization, which is
  fragile and against Google Play policy.

## License

Educational sample. Use responsibly and only clone apps you are licensed to use.
