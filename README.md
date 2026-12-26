# ExoPlayer DRM

[![CI](https://github.com/halilozel1903/ExoPlayerDrm/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/ExoPlayerDrm/actions/workflows/ci.yml)
![Kotlin 2.5](https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white)
![Media3 1.11](https://img.shields.io/badge/Media3-1.11-34A853)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

Plays DASH videos protected with Widevine or ClearKey, using ExoPlayer from [Jetpack Media3](https://developer.android.com/media/media3/exoplayer/drm). The app shows what happens on the way: which license server is asked, when the keys arrive, and what went wrong when they don't.

| A Widevine stream | DRM events and device | No license server yet |
| :---: | :---: | :---: |
| <img src="docs/screenshots/widevine.png" width="220" alt="A Widevine stream"> | <img src="docs/screenshots/events.png" width="220" alt="DRM events and device"> | <img src="docs/screenshots/missing.png" width="220" alt="No license server yet"> |

The video is [Tears of Steel](https://mango.blender.org/), an open movie by the Blender Foundation (CC BY 3.0).

## What you can play

| Stream | Works right away? |
| --- | --- |
| Widevine, with `DrmConfiguration` | Yes, with Google's test stream and test license server |
| Widevine, with `DefaultDrmSessionManager` | Yes, the same stream |
| No DRM | Yes, the same movie without protection |
| Your own Widevine stream | After you add your license server |
| Your own ClearKey stream | After you add your license server or your keys |

Google's test server is made for trying things out. Don't build a real app on it.

A device needs a Widevine module of its own to play the Widevine streams. Phones have one, and so do the emulator images with Google Play. The app tells you when it is missing.

## How it works

For most apps, a protected video is a normal `MediaItem` with a license server:

```kotlin
val item = MediaItem.Builder()
    .setUri("https://…/manifest.mpd")
    .setDrmConfiguration(
        MediaItem.DrmConfiguration.Builder(C.WIDEVINE_UUID)
            .setLicenseUri("https://…/license")
            .setLicenseRequestHeaders(mapOf("Authorization" to "Bearer …"))
            .build()
    )
    .build()
```

ExoPlayer then asks the server for a license and passes it to the DRM module of the device. The app never sees the keys.

| File | What to look at |
| --- | --- |
| [`DrmMediaItems`](app/src/main/java/com/halil/ozel/exoplayerdrm/DrmMediaItems.kt) | The usual way, with `MediaItem.DrmConfiguration` |
| [`DrmSessionManagers`](app/src/main/java/com/halil/ozel/exoplayerdrm/DrmSessionManagers.kt) | Your own `DefaultDrmSessionManager`, for full control over the license request |
| [`LicenseHttpRetryPolicy`](app/src/main/java/com/halil/ozel/exoplayerdrm/LicenseHttpRetryPolicy.kt) | Asks the license server again before giving up. Needs your own session manager |
| [`DrmPlaybackErrors`](app/src/main/java/com/halil/ozel/exoplayerdrm/DrmPlaybackErrors.kt) | What each `ERROR_CODE_DRM_*` means in words |
| [`DrmSessionLifecycleLogger`](app/src/main/java/com/halil/ozel/exoplayerdrm/DrmSessionLifecycleLogger.kt) | The list of DRM events on the screen |
| [`DrmDeviceCryptoInfo`](app/src/main/java/com/halil/ozel/exoplayerdrm/DrmDeviceCryptoInfo.kt) | The security level and other properties of the device |

## Play your own streams

Add your addresses to `gradle.properties` and build the app again:

```properties
drm.widevine.manifestUri=https://your-cdn.example/stream.mpd
drm.widevine.licenseUri=https://your-license-server.example/license
drm.widevine.licenseRequestHeaders=Authorization=Bearer your-token
```

The headers are sent to your license server only, never to Google's test server.

ClearKey works the same way with `drm.clearkey.manifestUri` and `drm.clearkey.licenseUri`. It can also do without a server: save the keys as `local-clearkey.json`, a file that git ignores, and point to it.

```properties
drm.clearkey.manifestUri=https://your-cdn.example/clearkey.mpd
drm.clearkey.keysFile=local-clearkey.json
```

```json
{"keys":[{"kty":"oct","k":"<base64url key>","kid":"<base64url key id>"}]}
```

These values end up inside the app, where others can read them. That is fine for a test on your own phone. A real app should get its tokens from your server.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/ExoPlayerDrm.git
cd ExoPlayerDrm
./gradlew installDebug
```

The tests run with `./gradlew testDebugUnitTest`.

A player without DRM and with more controls: [ExoPlayerDemo](https://github.com/halilozel1903/ExoPlayerDemo).

## License

MIT, see [LICENSE](LICENSE).
