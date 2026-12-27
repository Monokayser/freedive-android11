<h1 align="center">
  <img src="docs/media/logo.png" width="112" height="112" alt="Pip and the pearl cursor"><br>
  Freedive for Android 11
</h1>

<p align="center">
  <strong>An open-source Android companion that works in your apps, now on Android 11.</strong><br>
  Ask Pip by voice or text. Watch each step, change your mind or tap Stop.
</p>

<h3 align="center"><a href="https://github.com/Monokayser/freedive-android11/releases/latest">Download the APK for Android 11+</a></h3>
<p align="center">
  <a href="#install">Install</a> ·
  <a href="#what-this-version-changes">What changed</a> ·
  <a href="#limits-on-android-11">Limits</a> ·
  <a href="docs/ANDROID.md">Build from source</a> ·
  <a href="README.zh-CN.md">简体中文</a>
</p>

<p align="center">
  <img src="docs/media/freedive.webp" width="100%" alt="Pip and a pearl cursor next to a Pixel 9 drawing a whale.">
</p>

This is an unofficial version of [Freedive by Larry Wang](https://github.com/LarryWg/freedive). The original needs Android 12. This one also runs on Android 11. Please report problems with this version [here](https://github.com/Monokayser/freedive-android11/issues), not to the original project.

## Install

1. Download the APK from [Releases](https://github.com/Monokayser/freedive-android11/releases/latest) on your phone.
2. If you have the original Freedive Control, uninstall it first. The two use the same app ID with different signing keys, so one cannot update the other. Uninstalling clears its settings.
3. Open the APK and allow installs from that source if Android asks.
4. In Freedive, choose a model. Chat works right away.
5. To let Pip work in other apps, turn on **Freedive Control** in Android's Accessibility settings, then turn on **Agent mode** in Freedive.

## What this version changes

| Area | On Android 11 |
| --- | --- |
| Pip's button and panel | Placed with the real screen size, without calls that only exist in Android 12 |
| Voice | Freedive asks first, then uses the speech service that came with the phone |
| Taps and swipes | Checked against Pip's true position, because Android 11 can report the old one after Pip moves |
| Status text | Stays visible when the microphone closes while Pip works, from a later fix in the original project |
| Live calls | Start without Android 12 notification options |
| Assistant | Other apps' voice input keeps working when Freedive is the assistant |

## Limits on Android 11

- The phone's speech service can send audio to its provider, such as Google. Decline and type if you prefer.
- Opening the full app list by gesture needs Android 12.
- Drag needs Android 12L and screenshots need Android 14.
- Android 11 can turn off Freedive Control in Accessibility after a crash or a force stop. If Pip disappears, turn it on again.

## Testing

The [Android 11 workflow](.github/workflows/android-11.yml) installs the app on an Android 11 emulator and runs the Assist, settings, voice, gesture and task tests. Android 11 makes the test tool and Freedive share a lock, so the workflow repeats a failed test alone and reports it. No one has reported results from a physical Android 11 phone yet.

Two tests fail here and in the original project on Android 12: a long search preview at the largest font size needs scrolling, and Pip's panel can cover a search result.

## Project layout

| Folder | Contents |
| --- | --- |
| [src/main](src/main) | Shared app code |
| [src/control](src/control) | Freedive Control: Pip, models and actions in other apps |
| [src/assistant](src/assistant) | Android assistant support |
| [docs](docs) | Setup, commands, models and troubleshooting |
| [website](website) | The original project's site and media |

## Watch Pip work

<p align="center">
  <a href="https://larrywg.github.io/freedive/#demo-drawing"><img width="31%" src="website/assets/beta/drawing.gif" alt="Pip draws a sleepy kitten with a pink heart"></a>
  <a href="https://larrywg.github.io/freedive/#demo-command"><img width="31%" src="website/assets/beta/command.gif" alt="Pip opens Clock and selects Stopwatch"></a>
  <a href="https://larrywg.github.io/freedive/#demo-virtual"><img width="31%" src="website/assets/beta/virtual.gif" alt="Pip opens Files on a second display before the user brings it to the main screen"></a>
</p>

- [**Draw a kitten**](https://larrywg.github.io/freedive/#demo-drawing). Pip draws 24 strokes from a recorded model response. You can edit the sketch or save it.
- [**Open Clock and go to Stopwatch**](https://larrywg.github.io/freedive/#demo-command). Watch one request from typing to the selected tab, with every wait included.
- [**Open Files on a second display**](https://larrywg.github.io/freedive/#demo-virtual). Chat stays on the main screen until you tap **Open here**. You can also [start a stopwatch in the background](https://larrywg.github.io/freedive/#demo-stopwatch). Background needs an unlocked Android 16+ phone and a compatible display. [Set up or close the preview](https://github.com/LarryWg/freedive/blob/v0.7.0-beta.1/docs/pip-workspace.md#try-a-second-display).

These clips from the original project show its signed beta on an Android 16 emulator. The Clock, Files and question demos use Qwen3.5-4B running on a Mac. The Files demo uses Android’s simulated secondary display and trims a pause before takeover.

[![Pip between the new light and dark Android themes](website/assets/beta/themes.webp)](https://larrywg.github.io/freedive/#setup)

> Popups, keyboards and changing layouts can interrupt Pip. The beta can also report success too early. Check the result in the app before repeating a request. Android can still finish actions it already accepted.

[Beta guide](https://github.com/LarryWg/freedive/blob/v0.7.0-beta.1/docs/pip-workspace.md) · [Live voice and screen sharing](https://github.com/LarryWg/freedive/blob/v0.7.0-beta.1/docs/custom-models.md#live-sessions) · [Beta source](https://github.com/LarryWg/freedive/tree/v0.7.0-beta.1) · [Stable download](https://github.com/LarryWg/freedive/releases/latest)

[Website](https://larrywg.github.io/freedive/) · [Earlier recordings](https://larrywg.github.io/freedive/#how) · [Build for Android](docs/ANDROID.md) · [Troubleshooting](docs/troubleshooting.md) · [Device results](docs/device-testing.md) · [Pip in Blender](art/pip/) · [Contribute](.github/CONTRIBUTING.md) · [Security](.github/SECURITY.md) · [MIT](LICENSE)

## Credits and license

Freedive was created by [Larry Wang](https://github.com/LarryWg) and its [contributors](https://github.com/LarryWg/freedive/graphs/contributors). The Android 11 version is maintained by [Monokayser](https://github.com/Monokayser). Both are under the [MIT license](LICENSE).
