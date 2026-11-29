# A Lantern Beyond Worlds - Prologue: The Worst First Day

A playable libGDX (Java) JRPG prototype for Android, with a desktop launcher for quick testing.
About 5 minutes of play: wake in the Whispering Glade, reach Lantern Hollow, take a guild quest,
meet Nessa, fight slimes and thorn rabbits, return the shipment and finish the demo.

> **Honest status:** this code was written without access to libGDX or the Android SDK, so it has
> **not been compiled or run on a real device**. It was type-checked only against hand-written stubs of
> the libGDX API. The first real build (GitHub Actions) may surface small compile errors; see "If the build fails".

## Build the APK with GitHub Actions (recommended)
1. Push this folder to a GitHub repository (branch `main` or `master`).
2. Open the **Actions** tab -> **Build Android debug APK** (also runnable via *Run workflow*).
3. When it finishes, download the artifact **lantern-beyond-worlds-debug-apk** and install `app-debug.apk`
   on your phone (allow "install unknown apps").

The workflow (`.github/workflows/android.yml`) uses JDK 17 and Gradle 8.4 and runs `gradle :android:assembleDebug`.

## Build locally
Requirements: JDK 17, Android SDK (platform 34), Android Studio or `ANDROID_HOME` set.

    ./gradlew :android:assembleDebug        # -> android/build/outputs/apk/debug/app-debug.apk
    adb install -r android/build/outputs/apk/debug/app-debug.apk

Open the folder in Android Studio to run it from the IDE (Android run configuration, module `android`).

## Run on desktop (fastest way to test)
    ./gradlew :desktop:run                  # working dir is assets/ automatically
    ./gradlew :desktop:run --args="--touch" # also shows the on-screen touch controls
    ./gradlew :desktop:dist                 # fat jar: run with  cd assets && java -jar ../desktop/build/libs/LanternBeyondWorlds.jar

## Controls
| Action | Desktop | Android |
|---|---|---|
| Move | WASD / arrows | on-screen D-pad |
| Talk / confirm | Z / Enter / Space (or click) | A button (or tap) |
| Cancel | X / Esc / Backspace | B button |
| Menu (status, items, quest, save) | Tab / M | menu button (top right) |
| Combat | Attack, Defend, Skill, Item - arrows + confirm, or tap the entries | same |

## Project layout
    core/      game code (package com.lanternbeyond) - shared by both launchers
    android/   Android launcher, manifest, Gradle config (landscape only, 480x270 FitViewport)
    desktop/   LWJGL3 launcher
    assets/    maps/*.txt (tile maps), characters/ and enemies/ (optional replaceable PNGs)
    tools/     make_maps.py (optional helper that generates the map text files)

Key classes: `LanternGame` (entry) | `GameScreen` (mode switch) | `World` (maps, movement, collision) |
`Story` (all NPCs, dialogue, quest and scene scripting) | `DialogueSystem`/`Dialogue` | `Battle` |
`GameState`, `QuestLog`, `Inventory`, `Relationships`, `SaveManager` | `Assets`/`PixelArt` | `Controls`/`Ui`.

## Replacing artwork
All art is generated in code so the game always runs. To replace it, put PNGs in
`assets/characters/` (e.g. `protagonist.png`) and `assets/enemies/` - see the README.txt files there.
Missing or unreadable files silently fall back to the placeholders. Tile graphics are still generated
(`PixelArt.tile`); a tileset loader is a good next step.

## Saving
`Preferences` (one slot). Autosaves on map changes and key story moments; manual save in Menu -> System.
Title -> Continue loads it.

## Known limitations
- **Not compiled or device-tested** (see top). Expect to fix small issues on first build.
- Art is procedurally generated placeholder pixel art; there are no portraits or facial animations for Nessa yet.
- No sound or music. Default libGDX font (ASCII only), scaled down.
- Nessa temporarily joins during the quest and becomes permanent after completion (as designed), but the
  party is only two characters and there are no equipment or levelling choices beyond automatic level-ups.
- Combat is round-based without speed stats; no fleeing. Defeat restarts the same fight with full HP/MP.
- One save slot; no settings screen; screen rotation is locked to landscape.
- Android launcher icon is the system default.
- Relationship system stores affinity only; there are no romance scenes (by design, all future candidates are adults).

## If the build fails
Copy the first `error:` lines from the Actions log. Likely spots: version mismatches (AGP 8.1.4 / Gradle 8.4 /
libGDX 1.12.1 are set in `build.gradle`, `core/build.gradle` and the workflow), or a libGDX method name I
recalled wrongly.
