<p align="center">
  <img src="art/hero.svg" alt="NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS" width="100%">
</p>

<h3 align="center">One tap. Light. That's it.</h3>

<p align="center">
  A flashlight should switch on a light. Not show you an ad, not follow you around,<br>
  not make you watch a video first. So we made one that doesn't.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=io.github.pacifaist.noadsflashlight&hl=en"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="86"></a>
  &nbsp;&nbsp;
  <a href="https://github.com/PacifAIst/noadsflashlight/releases/latest"><img src="art/download.svg" alt="Download the APK" height="66"></a>
  &nbsp;&nbsp;
  <a href="https://whydonate.com/fundraising/support-100-free-open-source-github-repositories"><img src="art/button.png" alt="Donate" height="60"></a>
</p>

<p align="center">
  <b>English</b> · <a href="README.es.md">Español</a>
  <br><br>
  <a href="https://github.com/PacifAIst/noadsflashlight/actions/workflows/build.yml"><img src="https://github.com/PacifAIst/noadsflashlight/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <img src="https://img.shields.io/badge/Android-2.3_and_newer-F3CD6B" alt="Android 2.3 and newer">
  <img src="https://img.shields.io/badge/size-91_KB-F3CD6B" alt="91 KB">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-F2A7BF" alt="AGPL-3.0"></a>
</p>

<br>

<table>
<tr>
<td width="37%" valign="top"><img src="art/demo-en.gif" alt="A finger switches on the light, SOS, the strobe, the screen lamp and the white theme" width="100%"></td>
<td valign="top">

### Ingredients

**Contains:** light.

**Does not contain:** ads, trackers, accounts, purchases, internet permission, libraries.

**Net weight:** 91 KB, less than one photo.

### What you get

- **One huge button.** The light stays on with the screen off.
- **SOS** in proper Morse code.
- **Strobe**, from 1 to 15 flashes per second.
- **Screen lamp** in white, warm, pink and red. Red keeps your eyes used to the dark.
- **Brightness**, if your LED can be dimmed (Android 13 and newer).
- **Timer** for 5, 15, 30 or 60 minutes.
- **Widgets**: one button, or stretch it into a full panel.
- **SOS in quick settings**, and shortcuts when you hold the icon.
- **Dark and white**, one tap apart. No settings screen, because there is nothing to set.
- **No flash?** The screen does the job.

</td>
</tr>
</table>

<p align="center"><img src="art/screens-en.png" alt="The light on, the screen lamp, the white theme, the widgets and the protest" width="100%"></p>

## One file, from Android 4.1 to 16

Every change is installed, tapped, turned and shaken in emulators running nine versions of Android. These pictures come straight from the last round:

<table>
<tr>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/19/1-off.png" alt="Android 4.4"><br><sub>4.4 · 2013</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/21/5-screen.png" alt="Android 5"><br><sub>5 · 2014</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/23/6-white.png" alt="Android 6"><br><sub>6 · 2015</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/26/7-protest.png" alt="Android 8"><br><sub>8 · 2017</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/29/1-off.png" alt="Android 10"><br><sub>10 · 2019</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/31/4-strobe.png" alt="Android 12"><br><sub>12 · 2021</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/34/6-white.png" alt="Android 14"><br><sub>14 · 2023</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/36/2-on.png" alt="Android 16"><br><sub>16 · 2025</sub></td>
</tr>
</table>

It is made for Android 2.3 (2010) and everything after it. On 2.3 to 4.0 the code is checked against the original SDKs, but nobody has tried it on a phone yet. Have one in a drawer? [Tell us how it goes](https://github.com/PacifAIst/noadsflashlight/issues).

## It couldn't show you an ad if it tried

The app has no internet permission, so Android itself won't let it connect. No ad could load and no data could leave, whatever the code said. And it never asks you for anything:

| Permission | Why it is there |
| --- | --- |
| Run in the foreground | Keeps the light on when you leave the app |
| Keep the phone awake | So that SOS and the timer don't fall asleep |
| Notifications (Android 13+) | Off, and it won't ask. Allow them yourself if you want a "Turn off" button up there |
| Camera and flashlight | Only on Android 5.1 and older, where the flash was part of the camera |

Don't take our word for it: the [manifest](app/src/main/AndroidManifest.xml) is one page long.

## Two editions

The app has a donation button in the top right corner. It is voluntary and unlocks nothing, because nothing is locked. For stores that don't accept links to donation pages there is an edition called `share`, with a "Pass it on" button in that corner instead. Everything else is the same.

The APK on this page and the app on Google Play are signed with different keys: uninstall one before you install the other.

## Build it in seconds

```sh
export ANDROID_HOME=~/Android/Sdk
./build.sh                     # SDK tools and nothing else
./gradlew assembleRelease      # or the usual way
```

Plain Java, one font and a pair of virtual scissors: there is not one picture in the interface, because [`Ink.java`](app/src/main/java/io/github/pacifaist/noadsflashlight/Ink.java) cuts every button out of paper while you watch. The rest is just as short, and worth a look if you have never read a whole app.

## Join the protest

- **[Donate](https://whydonate.com/fundraising/support-100-free-open-source-github-repositories)** and keep projects like this one free.
- **Pass it on** to somebody who is watching a video to switch on a light.
- **[Report a problem](https://github.com/PacifAIst/noadsflashlight/issues)** with your phone model and Android version.

## License

[AGPL-3.0](LICENSE). Use it, study it, change it, share it, and leave it as free as you found it. The lettering is [Protest Strike](https://github.com/octaviopardo/Protest) by Octavio Pardo, under the [SIL Open Font License](art/strike-OFL.txt). There is also a [privacy policy](PRIVACY.md), and it is very short.

<p align="center">
  Made with ❤️ by PacifAIst<br><br>
  <a href="https://whydonate.com/fundraising/support-100-free-open-source-github-repositories"><img src="art/button.png" alt="Donate" height="84"></a>
</p>

<sub>Google Play and the Google Play logo are trademarks of Google LLC.</sub>
