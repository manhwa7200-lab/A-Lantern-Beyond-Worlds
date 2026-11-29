#!/usr/bin/env python3
"""Generates placeholder pixel art for Desperate Cheats (no dependencies).

Run from the repo root:  python3 tools/art/generate_placeholder_art.py
Backgrounds are 320x180 native pixels, sprites are 48x96.
The game scales them up with nearest-neighbour filtering (see game/core/images.rpy),
so the files stay tiny and the pixels stay crisp.
"""
import math
import os
import struct
import zlib

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "game", "art")


class Canvas:
    def __init__(self, w, h, fill=(0, 0, 0, 0)):
        self.w, self.h = w, h
        self.p = [fill] * (w * h)

    def px(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y * self.w + x] = c if len(c) == 4 else (*c, 255)

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1):
            for x in range(x0, x1):
                self.px(x, y, c)

    def ell(self, cx, cy, rx, ry, c):
        for y in range(int(cy - ry), int(cy + ry) + 1):
            for x in range(int(cx - rx), int(cx + rx) + 1):
                if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1:
                    self.px(x, y, c)

    def vgrad(self, y0, y1, c0, c1):
        for y in range(y0, y1):
            t = (y - y0) / max(1, (y1 - y0 - 1))
            col = tuple(int(c0[i] + (c1[i] - c0[i]) * t) for i in range(3))
            self.rect(0, y, self.w, y + 1, col)

    def save(self, rel):
        path = os.path.join(ROOT, rel)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        raw = bytearray()
        for y in range(self.h):
            raw.append(0)
            for x in range(self.w):
                raw.extend(self.p[y * self.w + x])

        def chunk(tag, data):
            body = tag + data
            return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)

        png = b"\x89PNG\r\n\x1a\n"
        png += chunk(b"IHDR", struct.pack(">IIBBBBB", self.w, self.h, 8, 6, 0, 0, 0))
        png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
        png += chunk(b"IEND", b"")
        with open(path, "wb") as f:
            f.write(png)
        print("wrote", rel)


# ----------------------------------------------------------------- backgrounds
def bg_bedroom():
    c = Canvas(320, 180)
    c.rect(0, 0, 320, 180, (34, 36, 66))              # wall
    c.rect(0, 128, 320, 180, (76, 52, 44))            # floor
    c.rect(0, 124, 320, 128, (24, 24, 48))            # skirting
    # window with moon
    c.rect(212, 28, 280, 92, (60, 50, 40))
    c.rect(216, 32, 276, 88, (18, 24, 70))
    c.ell(250, 52, 9, 9, (240, 235, 200))
    c.ell(254, 50, 8, 8, (18, 24, 70))
    for sx, sy in [(224, 40), (236, 70), (264, 74), (228, 58)]:
        c.px(sx, sy, (255, 255, 220))
    c.rect(244, 32, 248, 88, (60, 50, 40))
    # bed
    c.rect(40, 96, 190, 132, (92, 60, 50))            # frame/headboard
    c.rect(36, 82, 46, 134, (80, 52, 44))
    c.rect(46, 104, 188, 130, (120, 70, 100))         # blanket
    c.rect(46, 104, 188, 110, (150, 90, 125))
    c.ell(70, 100, 14, 6, (230, 225, 235))            # pillow 1
    c.ell(112, 100, 14, 6, (222, 218, 230))           # pillow 2
    c.rect(48, 128, 52, 138, (60, 40, 34))
    c.rect(182, 128, 186, 138, (60, 40, 34))
    # husband lump (other side of the bed)
    c.ell(146, 108, 28, 7, (90, 55, 85))
    # nightstand + lamp glow
    c.rect(200, 112, 228, 140, (96, 64, 50))
    c.rect(204, 116, 224, 130, (80, 52, 42))
    c.rect(212, 100, 216, 112, (200, 180, 120))
    c.ell(214, 98, 9, 6, (255, 220, 140))
    for r, col in [(26, (66, 56, 74)), (18, (86, 72, 84))]:
        c.ell(214, 100, r, r - 6, col)
    c.ell(214, 98, 9, 6, (255, 225, 150))
    c.save("backgrounds/bedroom_night.png")


def bg_doorstep():
    c = Canvas(320, 180)
    c.vgrad(0, 110, (150, 200, 240), (230, 240, 250))
    c.ell(60, 30, 18, 6, (255, 255, 255))
    c.ell(250, 24, 22, 7, (255, 255, 255))
    c.rect(0, 40, 320, 130, (220, 190, 150))          # house wall
    c.rect(0, 36, 320, 44, (150, 70, 60))             # roof edge
    c.rect(120, 52, 200, 130, (96, 60, 44))           # door frame
    c.rect(126, 58, 194, 130, (130, 82, 56))
    c.rect(134, 66, 186, 100, (110, 68, 48))
    c.rect(134, 106, 186, 124, (110, 68, 48))
    c.ell(182, 96, 3, 3, (240, 200, 90))              # knob
    c.rect(30, 62, 90, 108, (80, 60, 50))             # window
    c.rect(34, 66, 86, 104, (170, 210, 235))
    c.rect(58, 66, 62, 104, (80, 60, 50))
    c.rect(214, 62, 274, 108, (80, 60, 50))
    c.rect(218, 66, 270, 104, (170, 210, 235))
    c.rect(242, 66, 246, 104, (80, 60, 50))
    c.rect(0, 130, 320, 140, (170, 160, 150))         # porch
    c.rect(100, 140, 220, 148, (150, 140, 130))       # step
    c.rect(0, 148, 320, 180, (96, 170, 90))           # lawn
    for x in range(0, 320, 12):
        c.rect(x, 150 + (x % 7), x + 2, 156 + (x % 7), (70, 140, 70))
    for fx in (20, 40, 262, 290):                      # flowers
        c.rect(fx, 134, fx + 2, 146, (60, 130, 60))
        c.ell(fx + 1, 133, 4, 4, (230, 100, 140))
    c.save("backgrounds/doorstep_day.png")


def bg_yard():
    c = Canvas(320, 180)
    c.vgrad(0, 100, (140, 195, 240), (225, 238, 250))
    c.ell(270, 28, 12, 12, (255, 240, 170))
    c.rect(0, 100, 320, 180, (104, 176, 92))          # grass
    c.rect(200, 50, 320, 112, (190, 120, 100))        # neighbour house
    c.rect(196, 44, 320, 54, (110, 60, 56))
    c.rect(230, 70, 262, 112, (120, 80, 60))          # door
    c.rect(272, 66, 306, 92, (170, 210, 235))         # window
    c.rect(286, 66, 289, 92, (90, 70, 60))
    for x in range(0, 200, 10):                        # picket fence
        c.rect(x, 96, x + 6, 130, (245, 240, 230))
        c.rect(x, 96, x + 6, 99, (220, 214, 204))
    c.rect(0, 108, 200, 112, (225, 220, 210))
    c.rect(0, 120, 200, 124, (225, 220, 210))
    # tree
    c.rect(36, 60, 46, 112, (110, 74, 50))
    c.ell(41, 50, 30, 26, (60, 130, 66))
    c.ell(28, 62, 16, 12, (74, 146, 78))
    # flowerbed + path
    for fx in range(210, 316, 9):
        c.rect(fx, 118, fx + 2, 128, (60, 130, 60))
        c.ell(fx + 1, 117, 3, 3, [(240, 120, 150), (250, 220, 90), (200, 140, 240)][fx % 3])
    c.rect(140, 130, 200, 180, (205, 190, 160))
    c.save("backgrounds/neighbor_yard.png")


def bg_cafe():
    c = Canvas(320, 180)
    c.rect(0, 0, 320, 180, (128, 82, 60))
    c.rect(0, 118, 320, 180, (92, 58, 44))
    for x in range(0, 320, 24):
        c.rect(x, 118, x + 1, 180, (78, 48, 36))
    c.rect(24, 28, 150, 96, (70, 46, 36))             # big window
    c.rect(28, 32, 146, 92, (170, 214, 240))
    c.rect(86, 32, 90, 92, (70, 46, 36))
    c.ell(60, 54, 14, 5, (255, 255, 255))
    c.rect(180, 36, 300, 44, (96, 60, 46))            # shelf
    for i, col in enumerate([(220, 120, 90), (240, 220, 160), (150, 190, 140), (220, 160, 200)]):
        c.rect(188 + i * 26, 24, 206 + i * 26, 36, col)
    c.rect(170, 96, 316, 112, (60, 40, 32))           # counter
    c.rect(170, 92, 316, 98, (150, 100, 70))
    for tx in (40, 112):                                # tables
        c.ell(tx, 128, 24, 8, (200, 150, 110))
        c.rect(tx - 2, 130, tx + 2, 160, (90, 60, 44))
        c.ell(tx - 8, 124, 5, 3, (250, 250, 250))
        c.rect(tx - 12, 122, tx - 4, 126, (250, 250, 250))
    c.ell(226, 78, 8, 8, (250, 230, 160))              # hanging lamp glow
    c.rect(225, 28, 227, 72, (40, 30, 26))
    c.ell(226, 76, 9, 6, (255, 225, 140))
    c.save("backgrounds/cafe_day.png")


# ----------------------------------------------------------------- sprites
SKIN = (240, 196, 160)
SKIN_SH = (214, 164, 130)


def person(top, bottom, hair, hair_style, expr, shoes=(60, 40, 40), skin=SKIN, extra=None):
    c = Canvas(48, 96)
    # legs + shoes
    c.rect(16, 66, 23, 90, skin if bottom is None else bottom)
    c.rect(25, 66, 32, 90, skin if bottom is None else bottom)
    c.rect(15, 90, 24, 95, shoes)
    c.rect(24, 90, 33, 95, shoes)
    # skirt / trousers body
    c.rect(12, 48, 36, 72, bottom or (90, 90, 140))
    # torso + arms
    c.rect(13, 30, 35, 52, top)
    c.rect(7, 32, 13, 62, top)
    c.rect(35, 32, 41, 62, top)
    c.rect(7, 62, 13, 68, skin)                         # hands
    c.rect(35, 62, 41, 68, skin)
    # neck + head
    c.rect(21, 24, 27, 31, SKIN_SH)
    c.ell(24, 16, 10, 11, skin)
    # hair
    if hair_style == "bun":
        c.ell(24, 8, 11, 6, hair)
        c.rect(13, 8, 16, 22, hair)
        c.rect(32, 8, 35, 22, hair)
        c.ell(24, 1, 5, 4, hair)
    elif hair_style == "short":
        c.ell(24, 8, 11, 6, hair)
        c.rect(13, 8, 15, 14, hair)
        c.rect(33, 8, 35, 14, hair)
    elif hair_style == "cap":
        c.ell(24, 8, 11, 5, hair)
        c.rect(12, 9, 36, 12, hair)
        c.rect(30, 10, 44, 13, hair)
    # eyes, mouth, cheeks
    ey = 15
    if expr == "sad":
        c.px(19, ey, (40, 30, 40)); c.px(29, ey, (40, 30, 40))
        c.rect(18, ey - 2, 21, ey - 1, hair); c.rect(28, ey - 2, 31, ey - 1, hair)
        c.rect(22, 22, 27, 23, (150, 80, 80))
    elif expr == "smile":
        c.rect(18, ey, 21, ey + 1, (40, 30, 40)); c.rect(28, ey, 31, ey + 1, (40, 30, 40))
        c.rect(21, 21, 28, 22, (180, 70, 80)); c.px(20, 20, (180, 70, 80)); c.px(28, 20, (180, 70, 80))
    elif expr == "blush":
        c.px(19, ey, (40, 30, 40)); c.px(29, ey, (40, 30, 40))
        c.rect(16, 19, 20, 21, (240, 130, 140)); c.rect(28, 19, 32, 21, (240, 130, 140))
        c.rect(22, 22, 26, 23, (180, 70, 80))
    elif expr == "worried":
        c.px(19, ey, (40, 30, 40)); c.px(29, ey, (40, 30, 40))
        c.rect(17, ey - 3, 21, ey - 2, hair); c.rect(27, ey - 3, 31, ey - 2, hair)
        c.rect(22, 22, 27, 23, (140, 80, 80)); c.px(33, 12, (140, 200, 240))
    else:
        c.px(19, ey, (40, 30, 40)); c.px(29, ey, (40, 30, 40))
        c.rect(22, 22, 27, 23, (170, 80, 80))
    if extra:
        extra(c)
    return c


def sprites():
    sara_top, sara_skirt, sara_hair = (206, 104, 134), (88, 86, 140), (84, 50, 40)
    for e in ("neutral", "smile", "blush", "sad"):
        person(sara_top, sara_skirt, sara_hair, "bun", e).save(f"characters/sara/sara_{e}.png")

    def bag(c):  # postman's satchel
        c.rect(14, 44, 34, 58, (150, 110, 70))
        c.rect(30, 30, 34, 52, (150, 110, 70))

    person((90, 130, 190), (70, 80, 110), (60, 44, 36), "short", "worried",
           skin=(232, 186, 150)).save("characters/npc/mark_worried.png")
    person((70, 110, 180), (60, 70, 100), (50, 40, 30), "cap", "worried",
           shoes=(40, 40, 40), extra=bag).save("characters/npc/leo_nervous.png")
    person((200, 190, 170), (60, 60, 70), (150, 120, 70), "short", "smile",
           skin=(236, 190, 154)).save("characters/npc/daniel_smile.png")


if __name__ == "__main__":
    bg_bedroom()
    bg_doorstep()
    bg_yard()
    bg_cafe()
    sprites()
