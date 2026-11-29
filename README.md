# Desperate Cheats

Small pixel-art story game (Ren'Py). Prototype of chapter 1.

## Build
Upload `site.zip` (or run **Actions > Unpack site.zip and build > Run workflow**).
Download the result from the run's **Artifacts**:
- `DesperateCheats-windows`  test build for PC
- `DesperateCheats-android`  APK (experimental job)

## Layout
See `docs/route-map.md`.

## Regenerate placeholder art
`python3 tools/art/generate_placeholder_art.py`

## Update by zip
Upload `site.zip` (containing `game/`, `tools/`, `docs/`...) to the repo root.
The `Unpack site.zip and build` workflow unpacks it, commits, and builds.
The workflow file itself (`.github/workflows/build.yml`) is created by hand once.
