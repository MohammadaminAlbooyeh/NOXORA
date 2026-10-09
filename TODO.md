# PrivaPic — TODO

_Last updated: 2026-10-09_

Status legend: `[x]` done and verified · `[~]` done but not verified on a real device · `[ ]` not started

## 1. Project setup

- [x] Gradle project skeleton (modules, version catalog, build scripts)
- [x] Gradle wrapper generated (`gradlew`) — needed for CI to run
- [x] CI workflow (`.github/workflows/android-ci.yml`): lint + unit test + assembleDebug
- [x] `local.properties` created locally (gitignored, not committed)
- [x] Lint passes with zero errors (backup rules and `app_name` translation fixed)
- [ ] CD (automatic Play Store upload) — intentionally deferred until after first release

## 2. Core cleaning logic

- [x] Domain models: `MediaItem`, `Metadata`, `CleanOptions`, `CleanResult`, `Limits`
- [x] Streaming cleaners: JPEG, PNG, WebP, HEIC (re-encode to JPEG), MP4
- [x] Selective cleaning (keep date but drop GPS, etc.) via `ExifRewriter` two-pass rewrite
- [x] Orientation preserved after stripping EXIF (`CleanOptions.preserveOrientation`)
- [x] MP4 `udta`/`meta` stripping without corrupting `stco`/`co64` offsets
      (box replaced with zero-filled `free` when it sits before `mdat`, dropped when after)
- [x] `MetadataReader` reads every known EXIF tag (reflection over `ExifInterface.TAG_*`), not just a fixed list
- [x] Unit tests: `JpegCleanerTest`, `PngCleanerTest`, `MetadataReaderTest`, `Mp4CleanerTest`,
      `CleanOptionsTest`, `CleanMetadataUseCaseTest` — 19/19 passing
- [ ] **Real-device test**: shoot JPEG/HEIC/WebP photos on an actual phone, clean them, confirm
      the output opens correctly in Gallery and WhatsApp (not yet done — needs a device/emulator)
- [ ] Instrumented test `CleanFlowTest` is a skeleton only — needs Espresso-Intents stub for the
      PhotoPicker to actually exercise pick → clean → share end to end

## 3. UI

- [x] Home screen: PhotoPicker, free-tier item cap, Pro/Settings entry points
- [x] Inspect screen: before/after comparison per field (GPS, date, device, software, orientation)
      plus an expandable "all tags" list showing which raw EXIF tags will be kept or removed
- [x] Clean screen: progress + share/save
- [x] Settings screen: per-field clean toggles, save-to-gallery, theme (system/light/dark),
      in-app language picker (system/EN/IT/FA) via `AppCompatDelegate`
- [x] Free-tier limit (5 items) enforced on both PhotoPicker and share-target paths, with an
      upgrade-to-Pro dialog when a shared batch gets truncated
- [x] Real adaptive app icon (shield + camera lens + crossed-out pin), with a monochrome variant
      for Android 13+ themed icons
- [ ] Pro screen: UI exists, but price/entitlement flow is untested against a real Play Billing
      sandbox product

## 4. Monetization & compliance

- [ ] Create the `pro` one-time in-app product in Play Console and test a real purchase with a
      tester account
- [ ] Replace AdMob test unit IDs (`ca-app-pub-3940256099942544/...`) with real production IDs
- [ ] Test the UMP (GDPR) consent form end to end with an EU test device/VPN
- [ ] Generate a release keystore and configure signing (keep the keystore out of git — already
      covered by `.gitignore`)

## 5. Release

- [ ] Capture real screenshots for `docs/screenshots/` and the Play listing
- [ ] Host `PRIVACY_POLICY.md` at a public URL (e.g. GitHub Pages) and link it in Play Console
- [ ] Fill out the Play Console Data Safety form (no data collected except what AdMob processes)
- [ ] Publish to Internal Testing, then Closed Testing with ≥12 testers for 14 days
      (required for new Play Console developer accounts)
- [ ] Decide on CD: add a release workflow (e.g. `upload-google-play` action) only once manual
      releases become frequent enough to justify it

## Uncommitted work

As of this update, the Section 2 and 3 work above (selective cleaning, orientation, MP4 offset
fix, Inspect before/after, Settings theme/language, free-tier limit, real icon) is implemented,
tested, and builds clean, but **has not yet been committed**. Run `git status` before starting
new work to confirm what's still pending.
