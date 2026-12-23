---
name: deploy-device
description: Pull the latest jwplayer code, confirm exactly one Android device is connected and authorized over adb, then run the Android Gradle Plugin's own `installDebug` task to build and install the debug APK onto it. Use this whenever the user asks to pull and install, build and install, deploy to device, push the latest build, or get the newest code running on their phone/OnePlus/connected Android device for this project — whether they ask for it as one request or as separate steps ("pull the latest" then "install it").
---

# deploy-device

Gets the newest code for this repo built and running on whichever Android device is plugged in. This mirrors the exact manual sequence of `git pull` → `adb devices` → `./gradlew installDebug` — the point of the skill is to run that sequence reliably and stop cleanly at the first sign of something the user needs to weigh in on, rather than guessing.

Run every step from the repo root (`/Users/joshuawallis/Documents/making_stuff/jwplayer`, or wherever this repo is checked out — use the current working directory if it's already inside it).

## Step 1 — Pull the latest code

```
git status --short
```

If this prints anything (uncommitted changes, untracked files), **stop here**. Tell the user the working tree isn't clean and show them what's there — don't pull over local changes, and don't stash or discard anything on their behalf without asking.

If the tree is clean, run:

```
git pull
```

If it fails (diverged history, merge conflict, no upstream, network error), stop and show the user the actual error rather than guessing a fix — this repo's own convention is to re-read current state and retry deliberately, not to force past a conflict.

## Step 2 — Confirm the device

```
adb devices
```

Look at the device list (skip the "List of devices attached" header line):

- **No devices listed**: stop and tell the user nothing is plugged in / debugging isn't enabled.
- **A device shows `unauthorized`**: stop and tell the user to check the phone's screen for the "Allow USB debugging?" prompt and approve it, then retry.
- **More than one device listed**: stop and ask the user which one they mean — don't pick for them, since installing to the wrong device is easy to miss.
- **Exactly one device, status `device`**: good, continue.

If `adb` itself isn't found or the daemon fails to start, report that rather than retrying blindly.

## Step 3 — Build and install

```
./gradlew installDebug
```

Let this run to completion (a cold build can take a while — don't cut it short). If it fails, show the user the actual Gradle error output, not just "it failed" — these are usually a real compile error or a signing/device issue worth seeing directly.

On success, confirm briefly: which device it installed to (from Step 2's `adb devices` output) and that the build succeeded. No need to launch the app or take a screenshot unless the user asks for that separately.
