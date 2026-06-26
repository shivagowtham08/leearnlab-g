# Baseline Profile

A baseline profile lists the classes/methods to AOT-compile at install time, so
the first launch and first scroll are fast instead of being JIT-warmed over many
runs. On Android 9+ it typically improves startup and jank by 20–40%.

## What's already wired up

- `androidx.profileinstaller` is a dependency (applies the profile at install).
- A **starter** profile lives at `app/src/main/baseline-prof.txt`. AGP packages it
  into the release APK automatically (`assets/dexopt/baseline.prof`).

The starter uses broad wildcards. It helps, but a profile **measured on a real
device** while using the app is far more effective. Generate one as below and
replace the starter file.

## Generating the real profile (needs a device/emulator)

The modern way uses the Baseline Profile Gradle plugin + a Macrobenchmark module:

1. Add the plugin to the version catalog and apply it via a new
   `:baselineprofile` module (Android Studio: **New > Module > Baseline Profile
   Generator** does this for you).
2. In that module, write a generator that drives the critical journeys —
   Home → pick class → Chapters → open a Lesson → swipe a few slides → open an
   Activity. These are exactly the paths that were janky.
3. Run it on a device/emulator:
   ```
   ./gradlew :app:generateReleaseBaselineProfile
   ```
4. The generated profile lands at
   `app/src/release/generated/baselineProfiles/baseline-prof.txt`. Either let the
   plugin manage it, or copy its contents over `app/src/main/baseline-prof.txt`.

## Verifying it works

Build the **release** variant and compare cold-start with the macrobenchmark
`StartupTimingMetric` (CompilationMode.None vs. .Partial(baseline)). You should
see a measurable startup drop on the smart board.
