# OuterTune for Windows

[![OuterTune app icon](https://github.com/OuterTune/OuterTune/raw/dev/assets/outertune.webp)](https://github.com/OuterTune/OuterTune/blob/dev/assets/outertune.webp)

> [!CAUTION]
> Keep Android Open! Please sign this petition: https://c.org/4ZMvPdZjpp

[![Latest release](https://img.shields.io/github/v/release/notk50bml/outertune-for-windows?label=Latest%20Release)](https://github.com/notk50bml/outertune-for-windows/releases/latest) [![License](https://img.shields.io/github/license/notK50BML/OuterTune?label=License)](https://www.gnu.org/licenses/gpl-3.0)


A YouTube Music player for Windows, built to look and work like my fork of the
[OuterTune Android app](https://github.com/notK50BML/OuterTune). The original repository is forked from the [AsterTune](https://github.com/yuuichi-s/AsterTune) repository and is not affiliated or endorsed by the original [OuterTune](github.com/OuterTune/OuterTune) repository. This project under the same GPL-3.0 licence as its forks.

### Note: The README's feature page is still being edited, features may be missing or mislabelled.

### YouTube Music playback

- Search and play YouTube Music, with albums, artists, playlists and a signed-in home feed
- Streamed Opus 140kbps streams
- Full access to the YouTube Music song library
- Song artist and album linking to YouTube Music artist pages
- All songs from the YouTube Music library are downloadable for offline playback
- Personalised home feed, similar to the actual YouTube Music app
- Cloud playlists

### Appearance
- Fully user-definable layout editor with individual X/Y free placement of all player UI elements
- Automatic dynamic theming
- Ability to select font from any of the pre-installed Windows fonts
- Optional liquid glass toggleable on individual surfaces
- Customisable tabs and song chip buttons
- Five different player styles, including frosted glass and liquid ferrofluid
- Multiple progress bar styles, including a One UI-inspired wave style

### Local music playback

- Ability to play most music file formats (MP3, FLAC, OGG and more)
- Smart linking of artists to their YouTube Music pages
- Lyrics from multiple providers (more on that in the Lyrics section)

### Lyrics

- Word-synced lyrics from multiple providers, such as BetterLyrics, YouLy+, LRCLIB word-sync and QQMusic
- Word-synced lyrics interpolation to quickly give quality word-synced lyrics from line synced sources
- Choice of word-synced lyrics rendering effects
- Self-scrolling lyrics
- Lyrics editor
- Offset timer, with steps in 10ms or 50ms
- Reorderable lyrics provider priority
- Ability to select a specific provider
- Automatic caching of lyrics
- Lyrics translation and romanisation
- Optional tag showing lyrics type

### Equaliser
- 12-band parametric equaliser
- Adjustable frequency, Q factor, filter type and decibel value
- Bass and treble shelving
- Extensive clipping and distortion protection
- Equaliser frequency graph
- Frequency spectrum visualiser
- Ability to fine-tune audio L/R balance
- Compressor with attack, release, compression ratio, gain and limiter settings
- Colour-by-value dials and graphs
- Easy and intuitive gestures (such as double-tap dials to reset them)
- AutoEQ support

### Discord Rich Presence
- Discord rich presence showing song title, artist and album
- Song cover art and artist picture shown
- Conventional sign-in and token sign in supported
- Rich presence covers for local music from fetched YouTube Music songs (title- and artist-matched)

### Listen Together
- LAN-only sync capable of playing a song concurrently on two devices
- Automatic and manual drift calibration
- Simple pairing by selecting devices found on network
- Stereo L/R mode using two devices

### Local Music
- Local music player integrated, capable of playing most file formats, including MP3, FLAC, OGG, and more.
- Word-synced lyrics and full lyrics support
- Capable of showing cover art and all required metadata
- Artists linked with their YouTube Music pages
- Automatic and manual rescanning of folders

### Soulseek Integration
- Ability to search the Soulseek database
- UPnP port forwarding for router connections
- Results filtering and sorting, such as size, queue, download speed, etc.
- Optional sharing of folders
- Simple 1-click downloads
- Shows search result information, such as queue, download speed, etc. 

See [desktop/PARITY.md](desktop/PARITY.md) for a feature-by-feature comparison with the Android app.

## Install

Download `OuterTune-setup-<version>.exe` from [Releases](../../releases) and run it. It can be installed only for the current user, or for all users if the UAC prompt is approved. You can also download `OuterTune-windows.zip`, unzip it anywhere and run `OuterTune.exe` to start the app.

Needs Windows 10 or 11 (64-bit).

## Build

Needs JDK 21.

```
gradlew :desktop:run          # run from source
gradlew :desktop:packageApp   # portable app: desktop/build/dist/OuterTune-windows.zip
gradlew :desktop:installer    # installer; needs Inno Setup 6
```

Signing in is explained in [desktop/SIGN-IN.md](desktop/SIGN-IN.md), and
[desktop/HANDOVER.md](desktop/HANDOVER.md) covers how the app is put together.

## Shared code

`innertube`, `lrclib`, `kugou`, `betterlyrics`, `qqmusic` and `kizzy` are copied from the Android
app's repo, where they are shared with the phone. Fixes to them should be copied across both ways.

Listen together uses the same wire format as the phone app (`Protocol.kt` in each repo). Add new
frame types rather than changing existing ones, so phones and PCs on different versions still
work together.

## Licence

GPL-3.0, see [LICENSE](LICENSE).
