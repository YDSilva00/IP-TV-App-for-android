<div align="center">

# 📺 Pulse TV

**Free live TV for Android: over 11,000 channels from 180+ countries, in a clean and modern app.**

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#-install)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Media3](https://img.shields.io/badge/Player-ExoPlayer%20%2F%20Media3-FF6F00)](https://developer.android.com/media/media3)
[![Download APK](https://img.shields.io/badge/Download-APK-7C5CFF?logo=android&logoColor=white)](https://github.com/YDSilva00/IP-TV-App-for-android/releases/latest/download/PulseTV.apk)

<img src="docs/screenshots/home.png" width="260" alt="Home screen"/>&nbsp;&nbsp;
<img src="docs/screenshots/browse.png" width="260" alt="Browse categories"/>&nbsp;&nbsp;
<img src="docs/screenshots/search.png" width="260" alt="Search"/>

</div>

---

## ✨ What's included

| | Feature | Details |
|---|---|---|
| 🏠 | **Home** | Resume your last channel, plus rows for favorites, channels from your country, News, Sports, Movies, Kids, Music and more |
| 🔍 | **Search** | Instant search across all channels. It matches every word you type, ignores accents, and puts names that start with your search first |
| 🎛️ | **Filters** | Filter by **category**, **country** or **HD only** |
| 🧭 | **Browse** | All 30 categories as colorful tiles and all 180+ countries with flags, with a country search box |
| ❤️ | **Favorites** | Tap the heart on any channel. Favorites are saved on your phone |
| 🕘 | **History** | Your recently watched channels, with "Continue watching" on Home |
| ▶️ | **Player** | Full-screen player that shows a **LIVE** badge, the channel logo and quality (HD/FHD) |
| ⏭️ | **Channel switching** | Previous and next buttons, plus a channel list that slides in from the side |
| 🖼️ | **Picture-in-Picture** | Keep watching in a small window while you use other apps |
| 📐 | **Video fit & rotation** | Fit, Stretch or Zoom the picture, and rotate between portrait and landscape |
| 🩹 | **Clear error messages** | When a stream fails, the app tells you why (offline, region-locked or unsupported) and gives you **Retry** and **Next channel** buttons |
| 🔌 | **Works with picky streams** | Sends each stream the browser details (User-Agent and Referer) that the playlist lists for it, so more channels play |
| 💾 | **Works offline** | The channel list is saved on your phone and refreshed every 6 hours |
| ⚙️ | **Custom playlists** | Use any M3U link, or one-tap presets (English, India, USA, UK, News, Sports) |
| 🌙 | **Dark design** | Material 3 dark theme with colorful category tiles |

## 📲 Install

1. Download **[PulseTV.apk](https://github.com/YDSilva00/IP-TV-App-for-android/releases/latest/download/PulseTV.apk)** on your Android phone (Android 8.0 or newer).
2. Open the file. If Android asks, allow **"Install unknown apps"** for your browser or file manager.
3. Tap **Install**, then open **Pulse TV**.

## 🕹️ How to use

| To... | Do this |
|---|---|
| **Watch a channel** | Tap any channel card or row |
| **Show or hide player controls** | Tap the video. Controls hide by themselves after 4 seconds |
| **Switch channels** | Tap ⏮ / ⏭, or tap ☰ (top right) to open the channel list |
| **Jump back to live** | Pause, then press Play. Playback goes back to the live point |
| **Change the picture fit** | Tap **Fit / Stretch / Zoom** at the bottom right |
| **Rotate the screen** | Tap the rotate icon |
| **Watch in a small window** | Tap the PiP icon, or just press Home while a channel is playing |
| **Add to favorites** | Tap ♡ on a channel, or in the player's top bar |
| **Find a channel** | **Search** tab → type a name → filter with the Category, Country or HD chips |
| **Explore** | **Browse** tab → Categories or Countries |
| **See favorites and history** | **Library** tab |
| **Refresh channels** | Pull down on Home, or go to Settings → *Refresh channels now* |
| **Use a smaller or different list** | Settings (⚙️ on Home) → choose a preset or paste any M3U link → *Use this playlist* |

> **Tip:** Some channels are geo-blocked or temporarily offline. That's normal for public streams. Just tap **Next channel**.

## 🛠️ Build from source

Requirements: **Android Studio** (Koala or newer) or **JDK 17+** with the Android SDK.

```bash
git clone https://github.com/YDSilva00/IP-TV-App-for-android.git
cd IP-TV-App-for-android
./gradlew assembleRelease
# APK → app/build/outputs/apk/release/app-release.apk
```

Or open the folder in Android Studio and press ▶ **Run**.

> The release build is signed with the debug key so it installs straight away. Use your own keystore before publishing to the Play Store.

### Project structure

```
app/src/main/java/com/pulsetv/app/
├── data/
│   ├── M3uParser.kt          # Reads the M3U playlist (logos, categories, country, quality, stream headers)
│   ├── Catalog.kt            # Groups channels by category and country
│   ├── ChannelRepository.kt  # Downloads the list, saves it on the phone, works offline
│   └── UserPrefs.kt          # Favorites, history and settings
├── player/
│   ├── PlayerActivity.kt     # Full screen, picture-in-picture, rotation
│   └── PlayerScreen.kt       # Player controls, channel list, error messages
├── ui/screens/               # Home, Browse, Search, Library, Channel list, Settings, Support
├── ui/components/            # Channel cards, rows, logos, badges
└── MainViewModel.kt          # Search, filters and app state
```

**Tech:** Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Media3 ExoPlayer (HLS/DASH) · Coil · Coroutines/Flow

## 💜 Support the project

Pulse TV is free and has no ads. If you enjoy it, you can support development with a USDT donation. You can also donate from inside the app (♥ icon on Home, or Settings → Donate).

<div align="center">
<img src="docs/donate-binance.png" width="300" alt="USDT donation QR code"/>

**USDT · Ethereum (ERC20)**<br/>
`0xe2fc94839f52c54021aebc3234c17cf6daa03bb0`
</div>

> ⚠️ Send **only USDT on the Ethereum (ERC20) network** to this address. Other coins or networks may be lost.

You can also help for free: ⭐ **star this repo** and share it!

## 📜 Credits & disclaimer

- The channel list comes from the community-maintained **[iptv-org/iptv](https://github.com/iptv-org/iptv)** project, and country data from the [iptv-org API](https://github.com/iptv-org/api).
- Pulse TV **doesn't host, store or own any streams**. It only plays links that are already publicly listed. Channels' availability and content are the responsibility of their broadcasters.
- If you are a rights holder and want a channel removed, please contact the [iptv-org](https://github.com/iptv-org/iptv) project.
