# Demo app performance

Profile generation and Macrobenchmark are opt-in local tasks. CI builds package
the profile if one is present, without connecting to a device or regenerating it.

All use of the THEOplayer SDK requires a valid license, including every
Macrobenchmark and Baseline Profile journey. Before running either, configure
the demo with a license that covers its app ID and the stream domains used by
the journeys. In a local scratch worktree, add a `<meta-data>` entry named
`THEOPLAYER_LICENSE` under `<application>` in `app/src/main/AndroidManifest.xml`,
as described in the [THEOplayer Android setup guide](https://optiview.dolby.com/docs/theoplayer/getting-started/sdks/android/getting-started/).
Do not commit the license.

## Regenerate the Baseline Profile

Connect an unlocked Android 13+ device or emulator with `adb`, and run:

```sh
./gradlew :app:generateLatestPlayerReleaseBaselineProfile
```

The plugin uses a locally signed, non-minified app build for collection.
Review and commit the generated files in
`app/src/latestPlayerRelease/generated/baselineProfiles/`.
The profile targets the demo app, not the published UI libraries.

## Run Macrobenchmark

Use a physical phone or Android TV device for trustworthy timings. The emulator
is suitable for checking that journeys run, not for performance comparisons.
Use English UI locale and a stable connection to the demo's Big Buck Bunny HLS
stream. TV journeys also require D-pad navigation.

```sh
./gradlew :benchmark:connectedLatestPlayerBenchmarkReleaseAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark
```

Generate a Baseline Profile first if none is checked in; the timing runs require
the packaged profile. The plugin tests a minified, shell-profileable app. The
startup cases compare no compilation with compilation using the packaged profile.
Find the timing reports and Perfetto traces under `benchmark/build/outputs/`.
To smoke-test on an emulator, add
`-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR`
and `-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.dryRunMode.enable=true`
to exercise each journey once without compiling or recording timing results.
