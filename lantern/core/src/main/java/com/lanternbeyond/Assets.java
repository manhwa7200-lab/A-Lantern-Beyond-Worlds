package com.lanternbeyond;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Loads and owns all textures and fonts. Character sheets and enemy pictures are looked up in
 * assets/characters/<name>.png and assets/enemies/<id>.png first; if the file is missing (or broken)
 * a generated placeholder is used, so the game always runs.
 */
public class Assets implements Disposable {
    public static class CharSheet {
        public final TextureRegion[][] f = new TextureRegion[4][4]; // [dir][frame]; dir: 0 down, 1 left, 2 right, 3 up
        public int fw, fh;
    }

    public final BitmapFont font, big;
    public final Texture white, glow, disc, lantern;
    private final Texture tileTex;
    private final TextureRegion[] tiles = new TextureRegion[128];
    private final HashMap<String, CharSheet> sheets = new HashMap<String, CharSheet>();
    private final HashMap<String, TextureRegion> enemies = new HashMap<String, TextureRegion>();
    private final ArrayList<Texture> owned = new ArrayList<Texture>();

    public Assets() {
        font = new BitmapFont();
        font.getData().setScale(0.62f);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        big = new BitmapFont();
        big.getData().setScale(1.5f);
        big.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        Pixmap wp = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        wp.setColor(Color.WHITE);
        wp.fill();
        white = new Texture(wp);
        wp.dispose();

        glow = fromPixmap(PixelArt.glow(), true);
        disc = fromPixmap(PixelArt.disc64(), true);
        lantern = fromPixmap(PixelArt.lanternIcon(), false);

        Pixmap atlas = new Pixmap(256, 128, Pixmap.Format.RGBA8888);
        boolean[] has = new boolean[128];
        for (int c = 1; c < 128; c++) {
            Pixmap t = PixelArt.tile((char) c);
            if (t == null) continue;
            atlas.drawPixmap(t, (c % 16) * 16, (c / 16) * 16);
            t.dispose();
            has[c] = true;
        }
        tileTex = new Texture(atlas);
        tileTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        atlas.dispose();
        for (int c = 1; c < 128; c++)
            if (has[c]) tiles[c] = new TextureRegion(tileTex, (c % 16) * 16, (c / 16) * 16, 16, 16);
    }

    private Texture fromPixmap(Pixmap pm, boolean linear) {
        Texture t = new Texture(pm);
        pm.dispose();
        Texture.TextureFilter f = linear ? Texture.TextureFilter.Linear : Texture.TextureFilter.Nearest;
        t.setFilter(f, f);
        owned.add(t);
        return t;
    }

    /** Tile region for a map character; tx/ty select a stable visual variant for trees and grass. */
    public TextureRegion tile(char c, int tx, int ty, boolean altWater) {
        int h = (tx * 31 + ty * 17) & 0x7fffffff;
        if (c == 'T') c = (char) (1 + h % 3);
        else if (c == '.') c = (char) (4 + h % 3);
        else if (c == 'W' && altWater) c = 7;
        TextureRegion r = c < 128 ? tiles[c] : null;
        return r != null ? r : tiles['.'];
    }

    public CharSheet sheet(String name) {
        CharSheet s = sheets.get(name);
        if (s != null) return s;
        Pixmap pm = null;
        String path = "characters/" + name + ".png";
        try {
            if (Gdx.files.internal(path).exists()) pm = new Pixmap(Gdx.files.internal(path));
        } catch (Exception e) {
            Gdx.app.error("Assets", "Could not load " + path + ", using placeholder", e);
            pm = null;
        }
        if (pm == null) pm = PixelArt.characterSheet(PixelArt.look(name));
        s = new CharSheet();
        s.fw = pm.getWidth() / 4;
        s.fh = pm.getHeight() / 4;
        Texture t = fromPixmap(pm, false);
        for (int d = 0; d < 4; d++)
            for (int f = 0; f < 4; f++) s.f[d][f] = new TextureRegion(t, f * s.fw, d * s.fh, s.fw, s.fh);
        sheets.put(name, s);
        return s;
    }

    public TextureRegion enemy(String id) {
        TextureRegion r = enemies.get(id);
        if (r != null) return r;
        Pixmap pm = null;
        String path = "enemies/" + id + ".png";
        try {
            if (Gdx.files.internal(path).exists()) pm = new Pixmap(Gdx.files.internal(path));
        } catch (Exception e) {
            Gdx.app.error("Assets", "Could not load " + path + ", using placeholder", e);
            pm = null;
        }
        if (pm == null) pm = PixelArt.enemy(id);
        r = new TextureRegion(fromPixmap(pm, false));
        enemies.put(id, r);
        return r;
    }

    @Override
    public void dispose() {
        font.dispose();
        big.dispose();
        white.dispose();
        tileTex.dispose();
        for (Texture t : owned) t.dispose();
    }
}
