pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AppVault"
include(":app")

// ---------------------------------------------------------------------------
// BlackBox virtualization engine modules, vendored under /engine/blackbox-2.1.0.
// They are NOT included yet because they target the 2021 toolchain (AGP 4.0.1)
// and need porting/wiring first — see INTEGRATION.md. To enable virtualization,
// point these includes at the vendored modules and reconcile the build setup:
//
// include(":Bcore", ":android-mirror",
//         ":Bcore:black-fake", ":Bcore:black-hook",
//         ":Bcore:pine-core", ":Bcore:pine-xposed", ":Bcore:pine-xposed-res")
// project(":Bcore").projectDir = file("engine/blackbox-2.1.0/Bcore")
// ... (set projectDir for each module accordingly)
// ---------------------------------------------------------------------------
