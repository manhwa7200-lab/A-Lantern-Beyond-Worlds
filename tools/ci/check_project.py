#!/usr/bin/env python3
"""Pre-build checks for Desperate Cheats. Exit code 1 = do not build.

Run from anywhere:  python3 tools/ci/check_project.py [--android]

Checks
  1. required files exist
  2. folder organisation rules (the project must stay tidy)
  3. every art/... file referenced in scripts exists and is a real PNG
  4. every label used by jump/call exists
  5. every speaker used in dialogue is defined as a Character
  6. every image shown (show/scene) is defined with an `image` statement
  7. (--android) tools/ci/android.json is valid
"""
import glob
import json
import os
import re
import struct
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
GAME = os.path.join(ROOT, "game")

errors, warnings = [], []


def ok(msg):
    print("  [ OK ]", msg)


def fail(msg):
    errors.append(msg)
    print("  [FAIL]", msg)


def warn(msg):
    warnings.append(msg)
    print("  [WARN]", msg)


def rel(p):
    return os.path.relpath(p, ROOT).replace(os.sep, "/")


def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def rpy_files():
    return sorted(glob.glob(os.path.join(GAME, "**", "*.rpy"), recursive=True))


# ------------------------------------------------------------------ 1. required files
def check_required():
    print("1. Required files")
    required = [
        "game/options.rpy",
        "game/script.rpy",
        "game/core/images.rpy",
        "game/core/flags.rpy",
        "game/characters/characters.rpy",
        "tools/ci/assemble_project.sh",
        "tools/ci/android.json",
    ]
    for r in required:
        if os.path.isfile(os.path.join(ROOT, r)):
            ok(r)
        else:
            fail("missing required file: " + r)
    chapters = glob.glob(os.path.join(GAME, "chapters", "**", "*.rpy"), recursive=True)
    if chapters:
        ok("%d chapter script(s)" % len(chapters))
    else:
        fail("no chapter scripts found in game/chapters/")
    if os.path.isfile(os.path.join(GAME, "script.rpy")):
        if re.search(r"^label\s+start\s*:", read(os.path.join(GAME, "script.rpy")), re.M):
            ok("label start found in script.rpy")
        else:
            fail("game/script.rpy has no 'label start:'")


# ------------------------------------------------------------------ 2. organisation
def check_organisation():
    print("2. Folder organisation")
    allowed_root = {"options.rpy", "script.rpy"}
    bad = 0
    for name in sorted(os.listdir(GAME)):
        p = os.path.join(GAME, name)
        if os.path.isfile(p) and name not in allowed_root:
            fail("stray file in game/ root (move it into a folder): game/" + name)
            bad += 1
    for p in rpy_files():
        parts = rel(p).split("/")
        if len(parts) > 2 and parts[1] not in ("core", "characters", "chapters"):
            fail("script outside core/characters/chapters: " + rel(p))
            bad += 1
    for p in glob.glob(os.path.join(GAME, "**", "*.png"), recursive=True):
        if not rel(p).startswith("game/art/"):
            fail("image outside game/art/: " + rel(p))
            bad += 1
    for p in glob.glob(os.path.join(GAME, "**", "*"), recursive=True):
        if os.path.isfile(p) and p.lower().endswith((".ogg", ".mp3", ".wav", ".opus")):
            if not rel(p).startswith("game/audio/"):
                fail("audio outside game/audio/: " + rel(p))
                bad += 1
    for p in glob.glob(os.path.join(GAME, "chapters", "**", "*.rpy"), recursive=True):
        if not re.match(r"game/chapters/ch\d\d/", rel(p)):
            fail("chapter script must live in game/chapters/chNN/: " + rel(p))
            bad += 1
    if not bad:
        ok("everything is in its proper folder")


# ------------------------------------------------------------------ 3. art files
def png_info(path):
    with open(path, "rb") as f:
        head = f.read(24)
    if head[:8] != b"\x89PNG\r\n\x1a\n" or head[12:16] != b"IHDR":
        return None
    return struct.unpack(">II", head[16:24])


def check_art():
    print("3. Art files")
    referenced = set()
    for p in rpy_files():
        for m in re.finditer(r"[\"'](art/[^\"']+)[\"']", read(p)):
            referenced.add(m.group(1))
    bad = 0
    for r in sorted(referenced):
        full = os.path.join(GAME, r)
        if not os.path.isfile(full):
            fail("script references a missing file: game/" + r)
            bad += 1
            continue
        if r.lower().endswith(".png"):
            info = png_info(full)
            if info is None:
                fail("not a valid PNG: game/" + r)
                bad += 1
            elif r.startswith("art/backgrounds/") and info != (320, 180):
                warn("background is %dx%d, expected 320x180: game/%s" % (info[0], info[1], r))
            elif r.startswith("art/characters/") and info != (48, 96):
                warn("sprite is %dx%d, expected 48x96: game/%s" % (info[0], info[1], r))
    for p in glob.glob(os.path.join(GAME, "art", "**", "*.png"), recursive=True):
        r = os.path.relpath(p, GAME).replace(os.sep, "/")
        if r not in referenced:
            warn("art file never used by a script: game/" + r)
    if not bad:
        ok("%d referenced art file(s) all exist and are valid" % len(referenced))


# ------------------------------------------------------------------ 4-6. story logic
KEYWORDS = {
    "show", "hide", "scene", "with", "play", "stop", "queue", "jump", "call", "return",
    "pause", "window", "voice", "define", "default", "image", "transform", "label",
    "menu", "if", "elif", "else", "while", "python", "init", "screen", "style", "pass",
    "nvl", "extend", "translate", "camera", "rpy", "for",
}
STOP_TOKENS = {"at", "with", "behind", "onlayer", "as", "zorder"}


def story_files():
    files = glob.glob(os.path.join(GAME, "chapters", "**", "*.rpy"), recursive=True)
    files.append(os.path.join(GAME, "script.rpy"))
    return sorted(f for f in files if os.path.isfile(f))


def check_story():
    # labels
    labels = set()
    for p in rpy_files():
        for m in re.finditer(r"^\s*label\s+([A-Za-z_][\w.]*)\s*(?:\(.*\))?\s*:", read(p), re.M):
            labels.add(m.group(1))
    # characters
    chars = set()
    for p in rpy_files():
        for m in re.finditer(r"^(?:define|default)\s+([A-Za-z_]\w*)\s*=\s*Character\(", read(p), re.M):
            chars.add(m.group(1))
    # images
    images = set()
    for p in rpy_files():
        for m in re.finditer(r"^image\s+([A-Za-z_][\w ]*?)\s*(?:=|:)", read(p), re.M):
            images.add(tuple(m.group(1).split()))
    tags = {i[0] for i in images}

    bad_label = bad_char = bad_img = 0
    print("4. Labels (jump / call targets)")
    for p in story_files():
        for n, line in enumerate(read(p).splitlines(), 1):
            m = re.match(r"^\s*(jump|call)\s+([A-Za-z_]\w*)\s*(?:#.*)?$", line)
            if m and m.group(2) not in ("expression", "screen") and m.group(2) not in labels:
                fail("%s:%d  %s to unknown label '%s'" % (rel(p), n, m.group(1), m.group(2)))
                bad_label += 1
    if not bad_label:
        ok("%d labels defined, every jump/call has a target" % len(labels))

    print("5. Characters (dialogue speakers)")
    for p in story_files():
        for n, line in enumerate(read(p).splitlines(), 1):
            m = re.match(r"^\s+([A-Za-z_]\w*)\s+[\"']", line)
            if m and m.group(1) not in KEYWORDS and m.group(1) not in chars:
                fail("%s:%d  speaker '%s' is not defined as a Character" % (rel(p), n, m.group(1)))
                bad_char += 1
    if not bad_char:
        ok("%d characters defined, every speaker is known" % len(chars))

    print("6. Images (show / scene / hide)")
    for p in story_files():
        for n, line in enumerate(read(p).splitlines(), 1):
            m = re.match(r"^\s*(show|scene)\s+(.+?)\s*:?\s*$", line)
            if m:
                toks = []
                for t in m.group(2).split():
                    if t in STOP_TOKENS or t.endswith(":"):
                        break
                    toks.append(t)
                if not toks or toks[0] == "expression" or toks == ["black"]:
                    continue
                t = tuple(toks)
                if t not in images and not (len(t) == 1 and t[0] in tags):
                    fail("%s:%d  image '%s' is not defined (check core/images.rpy)" % (rel(p), n, " ".join(t)))
                    bad_img += 1
            m = re.match(r"^\s*hide\s+([A-Za-z_]\w*)", line)
            if m and m.group(1) not in tags and m.group(1) != "screen":
                fail("%s:%d  hide of unknown image tag '%s'" % (rel(p), n, m.group(1)))
                bad_img += 1
    if not bad_img:
        ok("%d images defined, every show/scene/hide is valid" % len(images))


# ------------------------------------------------------------------ 7. android
def check_android():
    print("7. Android config")
    p = os.path.join(ROOT, "tools", "ci", "android.json")
    try:
        data = json.loads(read(p))
    except Exception as e:  # noqa
        fail("tools/ci/android.json is not valid JSON: %s" % e)
        return
    for key in ("name", "package", "version", "numeric_version", "orientation"):
        if not data.get(key):
            fail("android.json is missing '%s'" % key)
    pkg = data.get("package", "")
    if not re.match(r"^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$", pkg):
        fail("android package name looks invalid: %r" % pkg)
    if not errors:
        ok("android.json is valid (package %s)" % pkg)


def main():
    print("Desperate Cheats - pre-build checks\n")
    check_required()
    check_organisation()
    check_art()
    check_story()
    if "--android" in sys.argv:
        check_android()
    print("\n%d error(s), %d warning(s)" % (len(errors), len(warnings)))
    if errors:
        print("CHECKS FAILED - build will not start.")
        sys.exit(1)
    print("ALL CHECKS PASSED.")


if __name__ == "__main__":
    main()
