# Desperate Cheats

Small pixel-art story game (Ren'Py). Prototype of chapter 1.

## Build
Upload `site.zip`, or run **Actions > Build Windows / Build Android > Run workflow**.
Each build first runs `tools/ci/check_project.py` and Ren'Py lint; the build starts only if they pass.
Download the result from the run's **Artifacts**:
- `DesperateCheats-windows`  test build for PC
- `DesperateCheats-android`  APK (experimental job)

## Layout
See `docs/route-map.md`.

## Regenerate placeholder art
`python3 tools/art/generate_placeholder_art.py`

## Update by zip
Upload `site.zip` (containing `game/`, `tools/`, `docs/`...) to the repo root.
The `Unzip site.zip` workflow unpacks it, commits, and starts both builds.
The workflow files (`.github/workflows/*.yml`) are edited by hand; the zip can't change them.
