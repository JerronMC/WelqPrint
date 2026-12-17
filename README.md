<div align="center">

<img src="logo.png" width="220" alt="WelqPrint logo" />

# Welcome to WelqPrint

### Make your lock screen fingerprint ring yours.

![Latest](https://img.shields.io/badge/Latest!-v1.0-0A6CFF?style=for-the-badge)
![Released](https://img.shields.io/badge/Released!-yes-2ea44f?style=for-the-badge)
![HyperOS](https://img.shields.io/badge/HyperOS-1%20%7C%202%20%7C%203-black?style=for-the-badge)
![Root](https://img.shields.io/badge/Root-not%20needed-success?style=for-the-badge)
![PC](https://img.shields.io/badge/PC-not%20needed-success?style=for-the-badge)

**No root. No PC. No LSPosed. Everything happens on your phone.**

Owner: **Ron**

</div>

---

## Contents

- [What is WelqPrint?](#what-is-welqprint)
- [Features](#features)
- [Supported devices](#supported-devices)
- [Quick start](#quick-start)
- [Hold to unlock with Shizuku](#hold-to-unlock-with-shizuku-optional)
- [Using your own icon](#using-your-own-icon)
- [Privacy and safety](#privacy-and-safety)
- [Troubleshooting](#troubleshooting)
- [FAQ](#faq)
- [Build it yourself](#build-it-yourself)
- [Credits](#credits)

---

## What is WelqPrint?

WelqPrint puts a clean, minimal fingerprint ring on your lock screen. You choose the size, thickness and exact position, or import your own PNG icon.

It works as an **accessibility overlay**, so it needs no root, no computer and no Xposed or LSPosed. By default the overlay ignores touches, which means your real fingerprint sensor keeps working exactly like before.

## Features

| | |
|---|---|
| Minimal ring | Clean ring with adjustable size and thickness |
| Pixel-perfect placement | Move it left, right and up until it sits on your sensor |
| Live test | **Test on screen** shows the ring instantly, no need to lock the phone |
| Your own icon | Import any PNG with a transparent background |
| Touch-through | The overlay never blocks your real fingerprint sensor |
| Hold to unlock | Optional: hold the ring and Shizuku dismisses the lock screen |
| 100% on-device | No root, no PC, no internet, no account |
| Tiny and open | A handful of Java files, easy to read and build |

## Supported devices

| | Status |
|---|---|
| HyperOS 1, 2, 3 | Supported |
| HyperOS 4 | Beta, not yet tested |
| Xiaomi, Redmi, POCO | Phones with an in-display fingerprint sensor |
| Android | 8.0 (API 26) and up |

> Heads up: WelqPrint has not been tested on every phone yet. Some builds may not show accessibility overlays over the lock screen. See [Troubleshooting](#troubleshooting).

## Quick start

All steps happen on your phone.

1. **Install** the WelqPrint APK.
2. Open WelqPrint and tap **Open accessibility settings**.
3. Find **WelqPrint** in the list and turn it on.
4. Come back to the app and tap **Test on screen**.
5. Use the sliders until the ring sits right on top of your sensor:
   - **Size** and **Thickness** change the look
   - **Move left / right** and **Move up from bottom** change the position
6. Tap **Test on screen** again to stop, then lock your phone and enjoy.

## Hold to unlock with Shizuku (optional)

If you turn this on, holding the ring for about 1 second asks Shizuku to dismiss the lock screen.

1. In WelqPrint, turn on **Hold the ring to dismiss the lock screen**.
2. Install and start [Shizuku](https://shizuku.rikka.app/). You can start it with **Wireless debugging** directly on your phone, no PC.
3. Tap **Allow WelqPrint in Shizuku** and accept the prompt.
4. Lock your phone, then hold the ring.

Important:

- With a **PIN, pattern or password**, it only opens the PIN screen. WelqPrint **cannot bypass your security**.
- With **no lock** or a swipe-only lock, it unlocks the phone.
- While this switch is on, the ring catches touches so it can detect the hold.

## Using your own icon

1. Prepare a **PNG with a transparent background**. White icons look best on a dark lock screen.
2. Tap **Import PNG** and pick the file. It is resized automatically (max 256 px).
3. Adjust size and position. Tap **Remove custom icon** to go back to the ring.

Tip: if you want to hide Xiaomi's own icon underneath, use a ring or PNG that is a little bigger than it.

## Privacy and safety

- WelqPrint **does not read your screen**, your messages or your passwords. The accessibility service only draws an overlay and listens for window changes to know when the lock screen is showing.
- It has **no internet access** and collects nothing.
- Shizuku is only used for the optional hold-to-unlock action and only runs `wm dismiss-keyguard`.
- It does not touch your fingerprint data and does not replace your real fingerprint unlock.

## Troubleshooting

| Problem | Fix |
|---|---|
| WelqPrint is greyed out in Accessibility | Open **Settings > Apps > WelqPrint > three dots > Allow restricted settings**, then try again |
| Ring does not show on the lock screen | Turn the service off and on, then lock again. Some builds may block overlays on the lock screen |
| Ring is in the wrong place | Use the position sliders while **Test on screen** is on |
| The original Xiaomi icon still shows | WelqPrint draws on top of it. Make the ring or PNG bigger to cover it |
| Hold to unlock does nothing | Make sure Shizuku is running and shows **ready** in the app. Use Wireless debugging to start it again after a reboot |
| Service stops after a while | Set WelqPrint to **No restrictions** in battery settings and lock it in the recent apps |

## FAQ

**Do I need root?** No.

**Do I need a computer?** No. Installing, setup and Shizuku with Wireless debugging all work on the phone.

**Is this safe for my fingerprint?** Yes. WelqPrint is only a picture on top of the screen. Your real fingerprint unlock is untouched.

**Does it replace the original icon?** No. It draws on top of it. Android does not let an app swap system graphics without root.

**Can it unlock my phone with a PIN set?** No. It can only open the PIN screen.

**Why is it an accessibility service?** It is the only no-root way to draw above the lock screen.

## Build it yourself

1. Create a GitHub repository and upload every file from this project.
2. Open the **Actions** tab and run **Build Android APK**.
3. When it finishes, open the run and download **WelqPrint-debug-apk** from **Artifacts**.

The project is flat on purpose: the only folder is `.github/workflows`. The `res` folder is generated by the workflow during the build.

Needs JDK 17 and Gradle 8.9 if you build locally.

## Credits

- Owner: **Ron**
- Started from the open-source RingPrint project by @s20fhype (ELPEDR)
- Hold to unlock uses [Shizuku](https://shizuku.rikka.app/) by RikkaApps

WelqPrint is not affiliated with Xiaomi. Use at your own risk.

<div align="center">

**If WelqPrint helps you, share it with a friend.**

</div>
