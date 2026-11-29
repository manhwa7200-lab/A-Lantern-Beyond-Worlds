package com.lanternbeyond;

import com.badlogic.gdx.graphics.Pixmap;

import java.util.Random;

/**
 * Procedural pixel art used as built-in placeholder artwork. Everything here can be replaced by
 * dropping PNG files into assets/ (see README): tiles are the only exception and are generated.
 *
 * Character sheet layout (any frame size, 4 x 4 frames): rows = down, left, right, up; columns = walk frames.
 */
public final class PixelArt {
    private PixelArt() {}

    // ------------------------------------------------------------------ helpers
    static int rgb(int hex) { return (hex << 8) | 0xff; }

    static void r(Pixmap p, int hex, int x, int y, int w, int h) {
        p.setColor(rgb(hex));
        p.fillRectangle(x, y, w, h);
    }

    static void px(Pixmap p, int hex, int x, int y) {
        if (x < 0 || y < 0 || x >= p.getWidth() || y >= p.getHeight()) return;
        p.setColor(rgb(hex));
        p.drawPixel(x, y);
    }

    static void disc(Pixmap p, int hex, float cx, float cy, float rad) {
        for (int y = 0; y < p.getHeight(); y++)
            for (int x = 0; x < p.getWidth(); x++) {
                float dx = x + 0.5f - cx, dy = y + 0.5f - cy;
                if (dx * dx + dy * dy <= rad * rad) px(p, hex, x, y);
            }
    }

    // ------------------------------------------------------------------ tiles
    /** Returns a 16x16 tile for the map character, or null if the character has no tile. */
    public static Pixmap tile(char c) {
        Pixmap p = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        Random rnd = new Random(c * 131L + 7);
        switch (c) {
            case '.': case 4: case 5: case 6: grass(p, rnd); break;
            case ',':
                grass(p, rnd);
                for (int i = 0; i < 3; i++) {
                    int x = 2 + rnd.nextInt(12), y = 2 + rnd.nextInt(12);
                    int col = new int[] { 0xffffff, 0xff8ab0, 0xffd84a }[rnd.nextInt(3)];
                    px(p, col, x, y - 1); px(p, col, x - 1, y); px(p, col, x + 1, y); px(p, col, x, y + 1);
                    px(p, 0xf0b020, x, y);
                }
                break;
            case 'g':
                grass(p, rnd);
                for (int i = 0; i < 3; i++) {
                    int x = 3 + rnd.nextInt(10), y = 3 + rnd.nextInt(9);
                    r(p, 0xdde8f0, x, y + 2, 1, 2);
                    r(p, 0x38b8f0, x - 1, y, 3, 2);
                    px(p, 0xb0f4ff, x, y);
                }
                break;
            case 'T': case 1: case 2: case 3: tree(p, rnd); break;
            case 'B':
                grass(p, rnd);
                for (int y = 4; y < 15; y++)
                    for (int x = 1; x < 15; x++) {
                        float nx = (x - 7.5f) / 6.8f, ny = (y - 9.5f) / 5.5f;
                        float d = nx * nx + ny * ny;
                        if (d <= 1f) px(p, d > 0.75f ? 0x1f5a2a : (nx + ny < -0.3f ? 0x4fae48 : 0x2f8a38), x, y);
                    }
                px(p, 0xe04040, 5, 8); px(p, 0xe04040, 10, 10); px(p, 0xe04040, 8, 6);
                break;
            case 'P':
                r(p, 0xb48c58, 0, 0, 16, 16);
                for (int i = 0; i < 18; i++) px(p, rnd.nextBoolean() ? 0x9c7545 : 0xc9a26c, rnd.nextInt(16), rnd.nextInt(16));
                for (int i = 0; i < 3; i++) r(p, 0x8a6a42, rnd.nextInt(13), rnd.nextInt(15), 2, 1);
                break;
            case 'W': case 7:
                r(p, 0x2f6fb8, 0, 0, 16, 16);
                int sh = (c == 7) ? 4 : 0;
                for (int i = 0; i < 4; i++) r(p, 0x4f8fd8, (i * 5 + sh) % 13, 2 + i * 4, 4, 1);
                px(p, 0xc8e8ff, (3 + sh) % 16, 5); px(p, 0xc8e8ff, (11 + sh) % 16, 12);
                break;
            case 'X':
                r(p, 0x7d838d, 0, 0, 16, 16);
                for (int row = 0; row < 4; row++) {
                    r(p, 0x5f656e, 0, row * 4 + 3, 16, 1);
                    int off = (row % 2) * 5;
                    r(p, 0x5f656e, (4 + off) % 16, row * 4, 1, 3);
                    r(p, 0x5f656e, (12 + off) % 16, row * 4, 1, 3);
                }
                r(p, 0x9aa0aa, 0, 0, 16, 1);
                r(p, 0x4f8a45, 1, 5, 4, 2); r(p, 0x4f8a45, 10, 11, 5, 2); px(p, 0x6fb060, 2, 5);
                break;
            case 'r':
                r(p, 0x9a9fa6, 0, 0, 16, 16);
                r(p, 0x80868e, 0, 7, 16, 1); r(p, 0x80868e, 7, 0, 1, 16);
                for (int i = 0; i < 10; i++) px(p, rnd.nextBoolean() ? 0xaeb3ba : 0x8a9096, rnd.nextInt(16), rnd.nextInt(16));
                r(p, 0x4f8a45, rnd.nextInt(12), rnd.nextInt(12), 3, 1);
                break;
            case '#': wall(p, rnd); break;
            case 'w':
                wall(p, rnd);
                r(p, 0x5a3a1e, 3, 3, 10, 10); r(p, 0x8fd0f0, 4, 4, 8, 8);
                r(p, 0x5a3a1e, 7, 4, 2, 8); r(p, 0x5a3a1e, 4, 7, 8, 2);
                px(p, 0xffffff, 5, 5); px(p, 0xffffff, 10, 5);
                break;
            case 'R':
                r(p, 0xa84a32, 0, 0, 16, 16);
                for (int row = 0; row < 4; row++) {
                    r(p, 0x7e3322, 0, row * 4 + 3, 16, 1);
                    r(p, 0xc4604a, 0, row * 4, 16, 1);
                    int off = (row % 2) * 4;
                    for (int x = off; x < 16; x += 8) r(p, 0x7e3322, x, row * 4, 1, 3);
                }
                break;
            case 'D': case 'I':
                wall(p, rnd);
                r(p, 0x4f3019, 1, 0, 14, 16); r(p, 0x6b4426, 2, 1, 12, 15);
                r(p, 0x4f3019, 8, 1, 1, 15); r(p, 0x4f3019, 2, 8, 12, 1);
                px(p, 0xf0c040, 6, 10); px(p, 0xf0c040, 10, 10);
                break;
            case 'F':
                grass(p, rnd);
                r(p, 0x9a6c3c, 0, 6, 16, 2); r(p, 0x9a6c3c, 0, 10, 16, 2);
                r(p, 0x7a5230, 1, 4, 2, 10); r(p, 0x7a5230, 13, 4, 2, 10);
                break;
            case 'S':
                grass(p, rnd);
                r(p, 0x6a4a2a, 7, 6, 2, 10); r(p, 0x9a6c3c, 2, 2, 12, 7);
                r(p, 0x6a4a2a, 2, 2, 12, 1); r(p, 0xe8d8b0, 4, 4, 8, 1); r(p, 0xe8d8b0, 4, 6, 6, 1);
                break;
            case 'L':
                r(p, 0xb48c58, 0, 0, 16, 16);
                for (int i = 0; i < 10; i++) px(p, 0x9c7545, rnd.nextInt(16), rnd.nextInt(16));
                r(p, 0x2a2a30, 7, 6, 2, 10); r(p, 0x2a2a30, 4, 1, 8, 1); r(p, 0x2a2a30, 4, 7, 8, 1);
                r(p, 0xffd860, 5, 2, 6, 5); r(p, 0xfff4b0, 7, 3, 2, 3);
                break;
            case 'C':
                r(p, 0xb48c58, 0, 0, 16, 16);
                r(p, 0x5a3a1e, 1, 2, 14, 13); r(p, 0x9a6a3a, 2, 3, 12, 11);
                r(p, 0x7a4e28, 2, 8, 12, 1); r(p, 0x7a4e28, 7, 3, 2, 11);
                break;
            case 'f':
                r(p, 0xa06f3c, 0, 0, 16, 16);
                for (int row = 0; row < 4; row++) r(p, 0x85582d, 0, row * 4 + 3, 16, 1);
                r(p, 0x85582d, 5, 0, 1, 3); r(p, 0x85582d, 11, 4, 1, 3); r(p, 0x85582d, 3, 8, 1, 3); r(p, 0x85582d, 9, 12, 1, 3);
                break;
            case 'k':
                r(p, 0xa06f3c, 0, 0, 16, 16);
                r(p, 0x4a2c14, 0, 3, 16, 12); r(p, 0x6a4426, 0, 4, 16, 9); r(p, 0x9a6c3c, 0, 3, 16, 3);
                break;
            case 'b':
                r(p, 0xa06f3c, 0, 0, 16, 16);
                r(p, 0x4a2c14, 0, 0, 16, 15); r(p, 0xc08a50, 1, 1, 14, 12);
                r(p, 0xf0e8d0, 2, 2, 4, 5); r(p, 0xf0e8d0, 8, 2, 5, 4); r(p, 0xf0e8d0, 5, 8, 5, 3);
                px(p, 0xe03030, 3, 2); px(p, 0xe03030, 10, 2); px(p, 0xe03030, 7, 8);
                r(p, 0x9a8a6a, 3, 4, 2, 1); r(p, 0x9a8a6a, 9, 4, 3, 1);
                break;
            case 'v':
                r(p, 0x7a2434, 0, 0, 16, 16);
                r(p, 0xd8b45a, 0, 0, 16, 1); r(p, 0xd8b45a, 0, 15, 16, 1); r(p, 0xd8b45a, 0, 0, 1, 16); r(p, 0xd8b45a, 15, 0, 1, 16);
                r(p, 0xa83c4c, 4, 4, 8, 8); r(p, 0xd8b45a, 7, 4, 2, 8); r(p, 0xd8b45a, 4, 7, 8, 2);
                break;
            case 'N':
                grass(p, rnd);
                p.setColor(0.45f, 0.2f, 0.9f, 0.6f);
                p.fillRectangle(0, 0, 16, 16);
                r(p, 0xc8a0ff, 3, 0, 1, 16); r(p, 0xc8a0ff, 8, 0, 1, 16); r(p, 0xc8a0ff, 13, 0, 1, 16);
                px(p, 0xffffff, 3, 4); px(p, 0xffffff, 8, 10); px(p, 0xffffff, 13, 6);
                break;
            case 'c':
                r(p, 0x8f8f96, 0, 0, 16, 16);
                for (int row = 0; row < 4; row++) {
                    r(p, 0x6e6e76, 0, row * 4 + 3, 16, 1);
                    int off = (row % 2) * 4;
                    for (int x = off; x < 16; x += 8) r(p, 0x6e6e76, x, row * 4, 1, 3);
                }
                for (int i = 0; i < 6; i++) px(p, 0xa4a4ac, rnd.nextInt(16), rnd.nextInt(16));
                break;
            default:
                p.dispose();
                return null;
        }
        return p;
    }

    private static void grass(Pixmap p, Random rnd) {
        r(p, 0x3f8f3c, 0, 0, 16, 16);
        for (int i = 0; i < 22; i++) px(p, rnd.nextBoolean() ? 0x358434 : 0x4c9f48, rnd.nextInt(16), rnd.nextInt(16));
        for (int i = 0; i < 4; i++) {
            int x = 1 + rnd.nextInt(14), y = 2 + rnd.nextInt(13);
            px(p, 0x5cb356, x, y); px(p, 0x5cb356, x, y - 1);
        }
    }

    private static void tree(Pixmap p, Random rnd) {
        r(p, 0x1e5428, 0, 0, 16, 16);
        for (int i = 0; i < 5; i++) {
            int cx = rnd.nextInt(16), cy = rnd.nextInt(16), rad = 5 + rnd.nextInt(3);
            for (int y = 0; y < 16; y++)
                for (int x = 0; x < 16; x++) {
                    int dx = x - cx, dy = y - cy;
                    int d2 = dx * dx + dy * dy;
                    if (d2 > rad * rad) continue;
                    float d = (float) Math.sqrt(d2) / rad;
                    boolean lit = dx + dy < 0;
                    int col = d > 0.82f ? 0x1f5a2a : (lit && d < 0.6f ? 0x56b04c : (lit ? 0x3f9440 : 0x2f7a36));
                    px(p, col, x, y);
                }
        }
        for (int i = 0; i < 8; i++) px(p, 0x7ad060, rnd.nextInt(16), rnd.nextInt(16));
    }

    private static void wall(Pixmap p, Random rnd) {
        r(p, 0xe0d2aa, 0, 0, 16, 16);
        for (int i = 0; i < 10; i++) px(p, rnd.nextBoolean() ? 0xd2c398 : 0xeadfbe, rnd.nextInt(16), rnd.nextInt(16));
        r(p, 0x6b4426, 0, 0, 2, 16);
        r(p, 0xc8b88c, 0, 15, 16, 1);
    }

    // ------------------------------------------------------------------ characters
    public static class Look {
        int hair = 0x4a2f1e, skin = 0xf0c8a0, shirt = 0xf2e6c8, vest = -1, cloak = -1, pants = 0x6a5a48,
            boots = 0x4a3020, belt = 0x2e1d12, accent = 0xd8b45a, eye = 0x1a1a2a, hat = -1;
        boolean lantern, sword, satchel, robe, twinTails, longHair, book, messy, beard;
    }

    public static Look look(String name) {
        Look l = new Look();
        if (name.equals("protagonist")) {
            l.hair = 0x4a2f1e; l.shirt = 0xf2e6c8; l.vest = 0x5a3a22; l.cloak = 0x2a8a78; l.pants = 0x5e5040;
            l.lantern = true; l.sword = true; l.satchel = true; l.messy = true;
        } else if (name.equals("nessa")) {
            l.hair = 0x2ecfc0; l.skin = 0xf6d4b4; l.robe = true; l.shirt = 0x3a3f8f; l.accent = 0x7af0e0; l.hat = 0x2b2f6e;
            l.twinTails = true; l.book = true; l.eye = 0x6a2a9a; l.boots = 0x3a2a2a; l.belt = 0xf0d060;
        } else if (name.equals("lyra")) {
            l.hair = 0x5a3a5a; l.longHair = true; l.shirt = 0x9a3a3a; l.vest = 0xe8e0d0; l.eye = 0x2a4a6a; l.pants = 0x3a3a48;
        } else if (name.equals("guard")) {
            l.hair = 0x3a3a3a; l.shirt = 0x7a8088; l.vest = 0x4a5058; l.cloak = 0x8a2a2a; l.sword = true; l.pants = 0x3a3f46; l.boots = 0x2a2a2a;
        } else if (name.equals("oldwoman")) {
            l.hair = 0xdddddd; l.longHair = true; l.robe = true; l.shirt = 0x7a5a8a; l.accent = 0xc8b0d8; l.skin = 0xe8c0a0;
        } else if (name.equals("child")) {
            l.hair = 0xd8a030; l.shirt = 0x6aaa4a; l.vest = 0x8a5a2a; l.pants = 0x5a4a3a; l.messy = true;
        } else if (name.equals("innkeeper")) {
            l.hair = 0xa0522d; l.longHair = true; l.shirt = 0xf0e0d0; l.vest = 0xb04a3a; l.pants = 0x5a4a3a;
        } else if (name.equals("merchant")) {
            l.hair = 0x222222; l.shirt = 0x6a8a2a; l.cloak = 0xa07030; l.beard = true; l.pants = 0x4a3a2a;
        } else if (name.equals("adventurer")) {
            l.hair = 0x9a3020; l.shirt = 0x5a6aa0; l.vest = 0x404040; l.cloak = 0x303030; l.sword = true; l.messy = true;
        } else {
            l.shirt = 0xa0a0a0;
        }
        return l;
    }

    /** Builds a 64x96 sheet: 4 walk frames x 4 directions (down, left, right, up). */
    public static Pixmap characterSheet(Look l) {
        Pixmap sheet = new Pixmap(64, 96, Pixmap.Format.RGBA8888);
        Pixmap tmp = new Pixmap(16, 24, Pixmap.Format.RGBA8888);
        for (int f = 0; f < 4; f++) {
            drawFrame(sheet, f * 16, 0, 0, f, l);
            drawFrame(sheet, f * 16, 24, 1, f, l);
            drawFrame(sheet, f * 16, 72, 3, f, l);
            tmp.setColor(0f, 0f, 0f, 0f);
            tmp.fill();
            drawFrame(tmp, 0, 0, 1, f, l);
            for (int y = 0; y < 24; y++)
                for (int x = 0; x < 16; x++) {
                    int c = tmp.getPixel(x, y);
                    if ((c & 0xff) != 0) sheet.drawPixel(f * 16 + (15 - x), 48 + y, c);
                }
        }
        tmp.dispose();
        return sheet;
    }

    /** dir: 0 down, 1 left, 3 up. */
    private static void drawFrame(Pixmap p, int ox, int oy, int dir, int f, Look L) {
        boolean down = dir == 0, up = dir == 3, left = dir == 1;
        int l1 = (f == 1) ? 1 : 0, l2 = (f == 3) ? 1 : 0;
        p.setColor(0f, 0f, 0f, 0.28f);
        p.fillRectangle(ox + 3, oy + 21, 10, 2);

        // hair / cloak behind the body
        if (L.longHair) {
            if (up) r(p, L.hair, ox + 3, oy + 3, 10, 10);
            else if (left) r(p, L.hair, ox + 8, oy + 4, 4, 9);
            else { r(p, L.hair, ox + 3, oy + 5, 2, 8); r(p, L.hair, ox + 11, oy + 5, 2, 8); }
        }
        if (L.cloak >= 0) {
            if (up) r(p, L.cloak, ox + 3, oy + 9, 10, 10);
            else if (left) r(p, L.cloak, ox + 8, oy + 9, 4, 10);
            else { r(p, L.cloak, ox + 3, oy + 10, 1, 8); r(p, L.cloak, ox + 12, oy + 10, 1, 8); }
        }

        // legs / skirt
        if (L.robe) {
            r(p, L.shirt, ox + 3, oy + 14, 10, 7);
            r(p, L.accent, ox + 3, oy + 19, 10, 2);
            r(p, L.boots, ox + 5, oy + 21 - l1, 2, 1);
            r(p, L.boots, ox + 9, oy + 21 - l2, 2, 1);
        } else {
            int w1 = left ? 4 : 3;
            r(p, L.pants, ox + (left ? 6 : 5), oy + 17, w1, 4 - l1);
            if (!left) r(p, L.pants, ox + 8, oy + 17, 3, 4 - l2);
            r(p, L.boots, ox + (left ? 6 : 5), oy + 20 - l1, w1, 2);
            if (!left) r(p, L.boots, ox + 8, oy + 20 - l2, 3, 2);
        }

        // torso
        if (L.robe) {
            r(p, L.shirt, ox + 4, oy + 10, 8, 5);
            r(p, L.belt, ox + 4, oy + 13, 8, 1);
            if (down) r(p, L.accent, ox + 5, oy + 10, 6, 1);
            if (!left) { r(p, L.shirt, ox + 3, oy + 11, 1, 5); r(p, L.shirt, ox + 12, oy + 11, 1, 5); }
        } else {
            r(p, L.shirt, ox + 4, oy + 10, 8, 6);
            r(p, L.belt, ox + 4, oy + 16, 8, 1);
            if (L.vest >= 0) {
                if (down) { r(p, L.vest, ox + 4, oy + 10, 2, 6); r(p, L.vest, ox + 10, oy + 10, 2, 6); }
                else if (up) r(p, L.vest, ox + 4, oy + 10, 8, 6);
                else r(p, L.vest, ox + 5, oy + 10, 5, 6);
            }
            if (down) px(p, L.accent, ox + 7, oy + 16);
            if (L.cloak < 0 && !left) { r(p, L.shirt, ox + 3, oy + 11, 1, 4); r(p, L.shirt, ox + 12, oy + 11, 1, 4); }
        }
        if (down) { px(p, L.skin, ox + 3, oy + 15); px(p, L.skin, ox + 12, oy + 15); }
        if (L.cloak >= 0 && down) r(p, L.cloak, ox + 4, oy + 9, 8, 1);

        // accessories
        if (L.satchel) {
            if (up) r(p, 0x7a5230, ox + 5, oy + 13, 6, 5);
            else if (down) for (int i = 0; i < 6; i++) px(p, 0x7a5230, ox + 5 + i, oy + 10 + i);
        }
        if (L.sword) {
            int sx = left ? 10 : 2;
            r(p, 0x4a3a2a, ox + sx, oy + 15, 2, 6);
            r(p, 0xd8b030, ox + sx, oy + 13, 2, 2);
        }
        if (L.lantern) {
            int lx = left ? 5 : 12;
            r(p, 0x7a5a20, ox + lx, oy + 13, 3, 1);
            r(p, 0xe8b840, ox + lx, oy + 14, 3, 3);
            px(p, 0xfff4b0, ox + lx + 1, oy + 15);
            r(p, 0x7a5a20, ox + lx, oy + 17, 3, 1);
        }
        if (L.book) {
            int bx = left ? 5 : 11;
            r(p, 0x5a2a7a, ox + bx, oy + 13, 4, 5);
            r(p, 0xf0d060, ox + bx, oy + 13, 4, 1);
            px(p, 0xf0d060, ox + bx + 1, oy + 15);
        }

        // head
        if (up) {
            r(p, L.hair, ox + 4, oy + 2, 8, 7);
        } else if (down) {
            r(p, L.skin, ox + 5, oy + 4, 6, 5);
            r(p, L.hair, ox + 4, oy + 2, 8, 3);
            r(p, L.hair, ox + 4, oy + 4, 1, 4); r(p, L.hair, ox + 11, oy + 4, 1, 4);
            px(p, L.eye, ox + 6, oy + 6); px(p, L.eye, ox + 9, oy + 6);
            px(p, 0xc47a6a, ox + 7, oy + 8);
            if (L.beard) r(p, L.hair, ox + 5, oy + 7, 6, 2);
        } else {
            r(p, L.skin, ox + 4, oy + 5, 5, 4);
            r(p, L.hair, ox + 4, oy + 2, 8, 3);
            r(p, L.hair, ox + 8, oy + 4, 4, 5);
            px(p, L.eye, ox + 5, oy + 6);
            if (L.beard) r(p, L.hair, ox + 4, oy + 8, 4, 1);
        }
        if (L.messy) {
            px(p, L.hair, ox + 4, oy + 1); px(p, L.hair, ox + 7, oy + 1); px(p, L.hair, ox + 9, oy + 1);
            px(p, L.hair, ox + 11, oy + 1); px(p, L.hair, ox + 3, oy + 2); px(p, L.hair, ox + 12, oy + 2);
        }
        if (L.twinTails) {
            if (left) r(p, L.hair, ox + 10, oy + 6, 3, 6);
            else { r(p, L.hair, ox + 2, oy + 6, 2, 6); r(p, L.hair, ox + 12, oy + 6, 2, 6); px(p, L.accent, ox + 3, oy + 6); px(p, L.accent, ox + 12, oy + 6); }
        }
        if (L.hat >= 0) {
            r(p, L.hat, ox + 2, oy + 3, 12, 2);
            r(p, L.hat, ox + 5, oy + 0, 6, 3);
            r(p, L.accent, ox + 5, oy + 2, 6, 1);
        }
    }

    // ------------------------------------------------------------------ enemies (32x32, facing right)
    public static Pixmap enemy(String id) {
        Pixmap p = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        if (id.equals("rabbit")) rabbit(p); else slime(p, id.equals("lotion"));
        outline(p, id.equals("rabbit") ? 0x2b2118 : 0x1f4a26);
        return p;
    }

    private static void slime(Pixmap p, boolean lotion) {
        for (int y = 0; y < 32; y++)
            for (int x = 0; x < 32; x++) {
                float nx = (x + 0.5f - 16f) / 13.5f, ny = (y + 0.5f - 19.5f) / 10.5f;
                if (nx * nx + ny * ny > 1f || y > 29) continue;
                int col = lotion ? 0xf6d8ec : 0x6fd45c;
                if (ny > 0.35f) col = lotion ? 0xd9a8cc : 0x4fb046;
                if (nx < -0.25f && ny < -0.35f) col = lotion ? 0xffffff : 0x9aee86;
                px(p, col, x, y);
            }
        r(p, 0x1a2a1a, 11, 17, 3, 4); r(p, 0x1a2a1a, 18, 17, 3, 4);
        px(p, 0xffffff, 11, 17); px(p, 0xffffff, 18, 17);
        r(p, 0x1a2a1a, 14, 23, 4, 1); px(p, 0x1a2a1a, 13, 22); px(p, 0x1a2a1a, 18, 22);
        px(p, 0xffffff, 8, 13); px(p, 0xffffff, 9, 12);
    }

    private static void rabbit(Pixmap p) {
        for (int y = 0; y < 32; y++)
            for (int x = 0; x < 32; x++) {
                float nx = (x + 0.5f - 14f) / 10f, ny = (y + 0.5f - 22f) / 7f;
                if (nx * nx + ny * ny <= 1f) px(p, ny > 0.35f ? 0xc8a880 : 0x8a6a48, x, y);
            }
        disc(p, 0x9a7a54, 23f, 15f, 6f);
        r(p, 0x9a7a54, 20, 3, 3, 9); r(p, 0x9a7a54, 24, 4, 3, 8);
        r(p, 0xe8a0a0, 21, 4, 1, 6); r(p, 0xe8a0a0, 25, 5, 1, 5);
        r(p, 0xd02020, 25, 14, 2, 2); px(p, 0xffffff, 25, 14);
        px(p, 0xe08080, 29, 17);
        disc(p, 0xffffff, 4.5f, 22f, 3f);
        r(p, 0x6a4a30, 8, 28, 5, 2); r(p, 0x6a4a30, 18, 28, 6, 2);
        for (int x = 7; x <= 19; x += 3) {
            float nx = (x - 14f) / 10f;
            int ty = (int) (22 - 7 * Math.sqrt(Math.max(0, 1 - nx * nx)));
            px(p, 0x3b7a30, x, ty); px(p, 0x3b7a30, x, ty - 1); px(p, 0xcfe8a0, x, ty - 2);
        }
    }

    private static void outline(Pixmap p, int hex) {
        int w = p.getWidth(), h = p.getHeight();
        boolean[][] mark = new boolean[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                if ((p.getPixel(x, y) & 0xff) != 0) continue;
                boolean near = (x > 0 && (p.getPixel(x - 1, y) & 0xff) != 0) || (x < w - 1 && (p.getPixel(x + 1, y) & 0xff) != 0)
                    || (y > 0 && (p.getPixel(x, y - 1) & 0xff) != 0) || (y < h - 1 && (p.getPixel(x, y + 1) & 0xff) != 0);
                mark[y][x] = near;
            }
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) if (mark[y][x]) px(p, hex, x, y);
    }

    // ------------------------------------------------------------------ misc
    public static Pixmap lanternIcon() {
        Pixmap p = new Pixmap(16, 20, Pixmap.Format.RGBA8888);
        r(p, 0x5a4018, 6, 0, 4, 1); px(p, 0x5a4018, 5, 1); px(p, 0x5a4018, 10, 1);
        r(p, 0x6a4a1c, 5, 2, 6, 1); r(p, 0x8a6a28, 4, 3, 8, 2);
        r(p, 0xffd860, 4, 5, 8, 10);
        r(p, 0x8a6a28, 4, 5, 1, 10); r(p, 0x8a6a28, 11, 5, 1, 10);
        r(p, 0xffb030, 7, 8, 2, 5); r(p, 0xfff4b8, 7, 9, 2, 3);
        r(p, 0x8a6a28, 4, 15, 8, 2); r(p, 0x6a4a1c, 5, 17, 6, 1);
        return p;
    }

    public static Pixmap glow() {
        Pixmap p = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 64; y++)
            for (int x = 0; x < 64; x++) {
                float d = (float) Math.sqrt((x - 31.5) * (x - 31.5) + (y - 31.5) * (y - 31.5)) / 32f;
                float a = Math.max(0f, 1f - d);
                p.setColor(1f, 0.82f, 0.45f, a * a);
                p.drawPixel(x, y);
            }
        return p;
    }

    public static Pixmap disc64() {
        Pixmap p = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 64; y++)
            for (int x = 0; x < 64; x++) {
                float d = (float) Math.sqrt((x - 31.5) * (x - 31.5) + (y - 31.5) * (y - 31.5));
                float a = Math.max(0f, Math.min(1f, 32f - d));
                p.setColor(1f, 1f, 1f, a);
                p.drawPixel(x, y);
            }
        return p;
    }
}
