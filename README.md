# PrivaPic

Strip EXIF, GPS and other hidden metadata from photos before you share them. 100% on-device, no permissions, no network.

## Features
- Remove GPS, date/time, device and software tags from JPEG, PNG, WebP and HEIC
- Inspect metadata before and after cleaning
- Share-target: send photos to PrivaPic from any app
- Batch cleaning and MP4 `udta`/`meta` stripping (Pro)

## Tech
Kotlin, Jetpack Compose, Hilt, DataStore, ExifInterface, Play Billing, AdMob + UMP.

## Build
```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## License
See [LICENSE](LICENSE). Privacy policy: [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
