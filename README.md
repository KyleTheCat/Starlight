# Starlight!

A fast, clean music player for Android, built on YouTube Music.
Black, white and one star-gold accent. Made by **KyleTheCat**.

[![Discord](https://img.shields.io/badge/Discord-join%20the%20server-5865F2?logo=discord&logoColor=white)](https://discord.gg/PCwTspEJaX)
![License](https://img.shields.io/badge/license-GPL--3.0-blue)

> **Status: early development.** Starlight! is a fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist)
> with its own look and interactions. It is not affiliated with YouTube, Google, Discord or Last.fm.

## What makes it Starlight!

- **One look.** Pure black, one gold accent, one 16 dp corner radius, and the Manrope font.
- **Floating navigation.** A small pill with the icon on top and its name underneath.
- **Card-style browsing.** Quick-access cards in the Library, rounded cards in Settings.
- **Swipe cards.** Swipe a song right to play it next, further to like it, or left to add it to the queue.
  Removing a song from the queue or a playlist shows a clear "Remove" strip, and Undo is always offered.
- **Gold player.** The player's buttons use the accent, with a round cover and pill-shaped actions.
- **Widgets and a tile.** Music player, playlist and turntable widgets in the same black-and-gold style,
  plus a Quick Settings play/pause tile.
- **Discord.** Rich presence with your own Discord application, and an invite to the community server after login.

## Features

Inherited from the Metrolist 13.7.0 base:

- Browse, search and play music from YouTube Music, with optional account sign-in and library sync
- Synced lyrics from several providers, with romanization and translation
- Downloads for offline playback, plus backup and restore
- Equalizer, sleep timer, crossfade, tempo and pitch controls
- Discord rich presence and Last.fm scrobbling
- Android Auto and alarm support
- Yearly listening recap ("Wrapped")

Removed from the base: Listen Together, Google Cast, song recognition and the
alternative build flavors, because they depended on upstream servers or Google services.

The release build targets 64-bit ARM phones (`arm64-v8a`), which covers nearly every phone from about 2019 on.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.jpg" width="180" alt="Home"><br><sub>Home</sub></td>
    <td align="center"><img src="docs/screenshots/library.jpg" width="180" alt="Library"><br><sub>Library</sub></td>
    <td align="center"><img src="docs/screenshots/player.jpg" width="180" alt="Player"><br><sub>Player</sub></td>
    <td align="center"><img src="docs/screenshots/settings.jpg" width="180" alt="Settings"><br><sub>Settings</sub></td>
    <td align="center"><img src="docs/screenshots/about.jpg" width="180" alt="About"><br><sub>About</sub></td>
  </tr>
</table>

## Building

### GitHub Actions (recommended)

1. Push the repository to GitHub.
2. Open the **Actions** tab, choose **Build**, and press **Run workflow**.
3. Download the `starlight-debug` artifact and install the APK on your phone.

Optional settings, under **Settings → Secrets and variables → Actions**:

| Name | Kind | Purpose |
| --- | --- | --- |
| `LASTFM_API_KEY`, `LASTFM_SECRET` | secrets | Last.fm scrobbling. Without them the app builds, but Last.fm is unavailable. |
| `DISCORD_APP_ID` | variable | Your Discord application ID for rich presence. A built-in default is used when it is not set. |

### On a computer

Requirements: JDK 21 and the Android SDK (platform 37). Gradle is fetched by the wrapper.

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. To configure the optional values, add
`LASTFM_API_KEY`, `LASTFM_SECRET` and `DISCORD_APP_ID` to `local.properties`.

### Termux

The project cannot be built inside Termux. It needs Gradle 9, whose native library does not load there
(the error is `Service 'SystemInfo' is not available`). Build with GitHub Actions, then use Termux or any
file manager only to install and test.

### Releasing (signed APK)

1. **Create the signing key once.** On a computer or in Termux (`pkg install openjdk-21`), run
   `sh scripts/make-keystore.sh`. It asks for a password, creates `starlight-release.keystore`, and prints
   the four values below. **Back the keystore up outside the repository**: without it, installed copies
   cannot be updated.
2. **Add the secrets** under Settings → Secrets and variables → Actions:

   | Secret | Value |
   | --- | --- |
   | `KEYSTORE_BASE64` | the long text the script printed |
   | `STORE_PASSWORD` | the password you typed |
   | `KEY_PASSWORD` | the same password |
   | `KEY_ALIAS` | `starlight` |

3. **Tag a release.** Push a tag such as `v1.0.0`. The **Release** workflow builds the signed APK and
   publishes `starlight-1.0.0.apk` to GitHub Releases.

The debug build from the **Build** workflow is enough for trying the app and taking screenshots.

## Credits

Starlight! by KyleTheCat. The full list is also in the app under **Settings → About → Open source licenses**.

- [Metrolist](https://github.com/MetrolistGroup/Metrolist) 13.7.0, the codebase this app is forked from (GPL-3.0)
- [ArchiveTune](https://github.com/koiverse/ArchiveTune) 15.1.0, for ideas about navigation and card-based browsing (GPL-3.0). No code is copied; the look is Starlight's own
- InnerTube-X, the YouTube Music client library from the Metrolist group
- [Manrope](https://github.com/sharanda/manrope) by Mikhail Sharanda, the app font (SIL Open Font License 1.1, see `licenses/Manrope-OFL.txt`)
- OuterTune Project, credited in the headers of two source files, which those headers require to stay
- The open-source libraries listed in the in-app licenses screen

## License

Starlight! is free software under the **GNU General Public License v3.0**, the same license as its
upstream projects. See [LICENSE](LICENSE). Anyone who receives a build can get its source under the same terms.
