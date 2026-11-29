#!/usr/bin/env bash
# Downloads the Ren'Py SDK and assembles a full buildable project:
#   Ren'Py's bundled "the_question" project  (supplies the GUI, screens, menus)
#   + our game/ folder on top (our scripts, art, audio replace the demo ones).
# Usage: bash tools/ci/assemble_project.sh   (run from the repo root)
set -euo pipefail

RENPY_VERSION="${RENPY_VERSION:-8.3.4}"
WORK="${WORK:-$PWD/.work}"
SDK="$WORK/renpy-$RENPY_VERSION-sdk"
PROJ="$WORK/DesperateCheats"

mkdir -p "$WORK"
if [ ! -d "$SDK" ]; then
  echo "Downloading Ren'Py $RENPY_VERSION ..."
  curl -fL "https://www.renpy.org/dl/$RENPY_VERSION/renpy-$RENPY_VERSION-sdk.tar.bz2" -o "$WORK/sdk.tar.bz2"
  tar -xjf "$WORK/sdk.tar.bz2" -C "$WORK"
fi

rm -rf "$PROJ"
mkdir -p "$PROJ"
cp -r "$SDK/the_question/." "$PROJ/"

# remove the demo story, art and sound; keep gui/, screens, gui.rpy
rm -rf "$PROJ/game/images" "$PROJ/game/audio" "$PROJ/game/script.rpy" "$PROJ/game/options.rpy"
find "$PROJ" -name '*.rpyc' -delete
find "$PROJ" -name '*.rpymc' -delete

# our game on top
cp -r game/. "$PROJ/game/"

echo "SDK=$SDK"   >> "${GITHUB_ENV:-/dev/null}"
echo "PROJ=$PROJ" >> "${GITHUB_ENV:-/dev/null}"
echo "Project assembled at $PROJ"
