# ColorPour Project Notes

## Stack
- Native Android application using Kotlin, Jetpack Compose, and Material 3.
- Application ID: `com.materialmateapp.colorpour` (Kotlin namespace stays `com.colorpour.app`); minimum SDK 24; target SDK 36.
- Puzzle progress and preferences are stored locally with SharedPreferences. There is no account or developer backend.
- Ads use Google AdMob and Google UMP for consent. The game is intended for a general adult audience and is not child-directed.

## Verification commands
Run from the project root on Linux:

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Set `ANDROID_HOME` and `ANDROID_SDK_ROOT` if the Android SDK is not discovered automatically.

## Ads configuration
Development builds use Google's public AdMob test IDs. To configure a release, provide Gradle properties:

```sh
./gradlew assembleRelease \
  -PADS_ENABLED=true \
  -PADMOB_APP_ID=ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY \
  -PADMOB_BANNER_ID=ca-app-pub-XXXXXXXXXXXXXXXX/BBBBBBBBBB \
  -PADMOB_INTERSTITIAL_ID=ca-app-pub-XXXXXXXXXXXXXXXX/IIIIIIIIII \
  -PADMOB_REWARDED_ID=ca-app-pub-XXXXXXXXXXXXXXXX/RRRRRRRRRR \
  -PPRIVACY_POLICY_URL=https://your-site.example/privacy-policy.html
```

Keep `ADS_ENABLED` false until a public privacy policy URL and live AdMob units are configured. Do not target children.
