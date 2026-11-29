# Desperate Cheats

Small pixel-art story game (Ren'Py). Prototype of chapter 1.

## Build
Push to `main` (or run **Actions > Build game > Run workflow**).
Download the result from the run's **Artifacts**:
- `DesperateCheats-windows`  test build for PC
- `DesperateCheats-android`  APK (experimental job)

## Layout
See `docs/route-map.md`.

## Regenerate placeholder art
`python3 tools/art/generate_placeholder_art.py`

## Update by zip
Put a file named `update.zip` (containing a `game/` folder) in the repo root.
The `Unpack update.zip` workflow unpacks it and starts a build.
