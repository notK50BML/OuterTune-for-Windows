# OuterTune for Windows vs Android

This document describes the current desktop build, not an ideal or a promised feature list. It was
last updated after the playlist, Local Files, Soulseek, and full-history work.

The desktop uses Android's information hierarchy and interaction ideas, but it is not a pixel-for-
pixel port. The navigation rail, global search, side queue, right-click menus, resizable window,
keyboard shortcuts, and system tray are deliberately desktop-specific.

Status meanings: **done** means the feature is usable; **partial** means useful functionality exists
but a notable Android capability or consistency pass remains; **planned** means no implementation
is currently offered.

## Player and audio

| Feature | Status | Notes |
|---|---|---|
| Full-window and mini players | done | Cover, controls, seek, volume, lyrics, queue, like, equaliser, and overflow actions |
| Transport and queue | done | Play/pause, next/previous, shuffle, repeat, reorder, saved queues, and queue duration |
| Previous-button behaviour | done | Restarts the current song after 3 seconds, or when there is no earlier song |
| Artist and album navigation | done | Credits with real channel/album links open the corresponding page |
| Sleep timer | done | Deadline or end-of-song, including fade-out |
| Lyrics | done | Multiple providers, word/line timing, translation, romanisation, offsets, editing, and click-to-seek |
| Equaliser and response graph | done | Per-band gain, frequency, Q and filter type, plus presets and saved custom profiles |
| AutoEQ | done | Uses the same profile format and matching approach as Android |
| Compressor, bass, treble, balance | done | Persisted independently of equaliser profiles |
| Tempo and pitch | done | Desktop time stretching, including tempo-correct crossfade timing |
| ReplayGain | done | Track/album gain and peak tags where available; cuts and boosts are applied |
| True PCM crossfade | done | Overlap with equal-power mixing, format handling, short-track limits, and preserved outgoing tails |
| Sample-accurate gapless playback | partial | Prefetch and crossfade hide most boundaries, but AAC encoder delay/padding are not trimmed |
| Visualisers | done | Spectrum bars, animated seek styles, and Ferrofluid; Battery Saver reduces this work |
| Local audio formats | done | MP3, FLAC, Ogg/Vorbis, AAC/M4A, WAV, AIFF and other registered Java Sound decoders |
| Windows media controls | done | Media keys and System Media Transport Controls with coalesced metadata updates |

## Library, playlists, and history

| Feature | Status | Notes |
|---|---|---|
| YouTube and library search | done | Global search with source selection, suggestions, and recent-query history |
| Full play history | done | Every individual play, including repeats, paged from `play_event` with dates and times |
| History entry points | done | Home → Keep listening → History, and Settings → Privacy and history → View saved history |
| Privacy controls | done | Listening/search history switches and clear actions |
| Playlist overview | done | List/grid, real covers, custom order, date/name/count sorting with direction, and drag reordering |
| Playlist detail header | done | Artwork, song count, total known duration, download count, cloud status, Play and Shuffle |
| Songs inside playlists | done | Title/artist search, custom/name/artist/date-added sorting with direction, and drag reordering |
| Playlist multi-select | done | Select all, Play, Shuffle, playlist menu actions, and confirmed removal |
| Automatic playlists | done | Liked and Downloaded use the same search, sort, selection, and song presentation as local playlists |
| Cloud playlists | done | Create, rename, add/remove, reorder, and account mirroring where credentials permit |
| Online playlists | done | Continuations are loaded and duplicate song entries are preserved |
| Local Files | done | A dedicated flat list containing only songs found in configured scan folders; no YTM downloads or source tabs |
| Local-file refresh | done | Scrolling upward while already at the top rescans configured folders; no manual Refresh button |
| Local-file ordering | done | Title/artist/default/custom ordering with lock and drag handles |
| Library-wide multi-select | partial | Playlist multi-select is done; a general selection mode across every library view is not |
| Stats | done | Listening time/play counts, top songs and artists, and supported history synchronisation |
| Backup import and restore | done | Phone backups can be merged into the desktop library |
| Downloads and stream cache | done | Separate persistent downloads and LRU stream caching, with local/offline playback |

## Online and integrations

| Feature | Status | Notes |
|---|---|---|
| Home feed and saved collections | done | Signed-in and signed-out loading, shelves, chips, and continuation loading |
| Artist pages | partial | Songs and remote information exist; the complete Android album/navigation presentation is not identical |
| Album pages | done | Tracks, playback, downloads, and context actions |
| YouTube account sync | done | Library content, likes, saved playlists, and read/write behaviour where enabled |
| Discord rich presence | done | Shared Kizzy gateway client, playback state, timestamps, and artwork URLs |
| Listen Together | done | The Android protocol over desktop networking |
| Soulseek | done | Login, search, downloads, sharing, queue persistence, resumable transfers, and UPnP |
| Soulseek filter layout | done | Search/Downloads, Songs/Albums/Artists, quality, and sort share one scrollable row with `|` separators |
| Song recognition | not planned | Requires a microphone and recognition-service pipeline that the desktop does not have |

## Settings and desktop behaviour

| Feature | Status | Notes |
|---|---|---|
| Appearance and theme | done | Light/dark/system, dynamic colour, pure black, background styles, and liquid-glass controls |
| Player customisation | done | Selectable buttons, mini-player behaviour, lyrics presentation, and layout editor |
| Lyrics settings | done | Providers, translation, romanisation, offsets, and cache actions |
| Library/content settings | done | History, song details, scan folders, local exclusions, and playlist options |
| Storage settings | done | Downloads, stream-cache size/count, and clearing actions |
| Search history | done | Recent queries under the search field, individual removal, and clear-all |
| Privacy and history settings | done | Includes the full-history viewer |
| Backup and restore | done | Available through the desktop backup settings |
| Tray and minimised playback | done | Playback continues, memory is trimmed, and optional tray popup/widget remains available |
| Rendering and resource controls | done | Hardware/software rendering choice, Battery Saver, and reduced background visual work |
| Installer and updates | done | Windows installer, update checks, and optional beta filtering |

## Remaining differences worth keeping visible

1. **Gapless is not sample-accurate.** Crossfade and prefetch are implemented, but continuous albums
   can still have a small codec seam.
2. **Playlist multi-select does not imply library-wide multi-select.** Those are separate features.
3. **Some Android pages are intentionally more compact or more consistent.** Desktop continues to
   converge on Android's hierarchy without giving up its rail, side queue, and mouse/keyboard model.
4. **Playback currently buffers complete streamed tracks.** This simplifies seeking and offline
   resilience but uses more memory than a fully ranged/streaming decoder would.
5. **Artist-page parity is less complete than playlist parity.** The remaining work is primarily
   presentation and navigation rather than basic playback capability.
