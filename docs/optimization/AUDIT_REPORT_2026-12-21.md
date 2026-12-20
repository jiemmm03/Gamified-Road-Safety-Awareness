# RoadSafe AI – Technical Audit and Optimization Report (2026-12-21)

Branch `optimize/full-audit`. Recovery point: git tag `pre-optimization-2026-12-21` (main at 8c476f7)
and copies of the previous builds in `../RoadSafe-backup-2026-12-21/` (outside the repository).

## 1. Sizes (measured)

| Artifact | Before | After | Change |
|---|---|---|---|
| Release APK (`assembleRelease`, R8 + resource shrinking, **no videos**) | 12,486,764 B (12.49 MB) | 12,229,490 B (12.23 MB) | −257 KB (−2.1 %) |
| Release AAB (base + install-time video pack) | 205,702,979 B | 205,445,010 B | −258 KB (−0.13 %) |
| Debug APK (what CI currently publishes as "RoadSafe-AI.apk") | 224,441,217 B | 224,047,216 B | −394 KB |

The video pack (63 videos, 179 MB, 720p H.264) is ~87 % of the AAB and was not touched (see §5).
The release dex is unchanged in size (9.19 MB): R8 already removed unreferenced code, so the code
cleanup is for maintainability, not size. The earlier optimization pass (PR #1) took the large wins.

## 2. Changes

Removed (verified unreferenced by main code, tests and resources; compile + 242 tests confirm):
- 4 dead files `model/KnowledgeLevelStage2to6.kt` … `Stage5to6.kt` (1,809 lines): a self-contained
  chain never called; the live levels come from `KnowledgeLevelDatabase.all60Questions`.
- 33 unused functions (auth display helpers, unused Firestore writers, XP setters, unused
  formatters, `ResponsiveHorizontalScrollRow`), 1 unused data class, 2 orphaned formatters.
- Unused composable state: `AssessmentScreen` collected a settings flow it never read (needless
  recomposition); unused `remember` state in the drawer, module management and progress screens.
- Dependency `androidx.compose.ui:ui-tooling-preview` (no `@Preview` in the project).
- Repository junk: tracked Kotlin compiler error logs (`.kotlin/`, already git-ignored), a JVM crash
  dump, and `scratch/` (Dec 4 prototype render scripts and test frames for the old 20-scenario set,
  referenced nowhere). All remain in git history.

Optimized:
- `res/drawable/logo.webp`: lossless 336 KB → lossy q95 108 KB, alpha unchanged, visually identical.
- Duplicate round launcher icons removed (byte-identical); `roundIcon` points to `ic_launcher`.

Added:
- Optional release signing in `app/build.gradle.kts` from a git-ignored `keystore.properties` or
  `RS_KEYSTORE_*` environment variables. Without a key the build is unchanged (unsigned).
- `tools/release/build_release.sh`: builds the AAB and a universal APK (base + videos) with bundletool.
- CI (`build-and-release.yml`): publishes the signed release universal APK when the keystore secrets
  exist; otherwise keeps publishing the debug APK exactly as before.
- `.gitignore`: crash dumps, keystores, `/dist`.

Not changed: database schema and migrations, Firebase rules/functions, authentication logic,
security protections, videos and the release-gate manifest, required images.

## 3. Tests (actual results)

| Test | Result |
|---|---|
| Unit tests (`testDebugUnitTest`) | 242 / 242 passed, 0 skipped |
| Debug, androidTest, release APK and AAB builds | all succeeded |
| Instrumented playback of all 63 videos, debug build with these changes (emulator API 36, online) | 63 / 63 passed |
| Release build (R8) on emulator: install over the debug build (same key, data kept), launch, login and sign-up screens | starts (cold 1.7–4.0 s), renders correctly, no crash, no ANR |
| Login with the QA account | failed on the new release, the new debug **and the unchanged baseline** build: the account no longer accepts its password (deleted or changed); not a regression |

Not tested: logged-in user and admin modules on the release build (no test account), offline
synchronization, a real device. The release build tested was signed with the local debug key.

## 4. Findings that need a decision

1. **The public download is a debug build.** CI copies `app-debug.apk` (224 MB, not shrunk,
   `debuggable`) to the GitHub release as "RoadSafe-AI.apk". A debuggable app lets anyone with the
   phone read its private data (local database, preferences). CI also signs each run with a new
   throwaway debug key, so installed copies cannot be updated in place.
   *Fix:* create a release keystore (keep it safe; it cannot be replaced), add the four `RS_*`
   secrets in GitHub, and CI will publish the signed release universal APK. Users must uninstall the
   debug copy once (different key); unsynced local progress would be lost on that device.
2. **A plain release APK has no videos.** Videos live in the Play asset pack; `assembleRelease`
   output cannot carry it. For direct download use the universal APK from `build_release.sh`.
3. **Default accounts with fixed passwords.** Every install seeds `superadmin`/`admin123`,
   `admin`/`admin123`, `user`/`user123`, and the forced password change (flag S-03) is never enforced
   at login. Recommendation: remove local seeding of privileged accounts or enforce the change.
   Not changed here because it alters authentication.
4. **Backups:** `allowBackup="true"` with the sample rules backs up all local data, including the
   database. Consider excluding sensitive stores.
5. `SYSTEM_FEATURE_AUDIT.md` still states a 27.6 MB APK; current figures are in §1.

## 5. Options not taken (risk)

- Re-encoding the videos (H.264 at lower bitrate or HEVC) could save roughly 30–50 % of 179 MB, but
  changes every file's SHA-256 and voids all 63 release verifications (review + playback); HEVC is
  not guaranteed on minSdk 24 devices.
- Subsetting the Inter fonts saves only ~4 KB each (already Latin-only); kerning was kept.
