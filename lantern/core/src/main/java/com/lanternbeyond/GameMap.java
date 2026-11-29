package com.lanternbeyond;

import com.badlogic.gdx.Gdx;

import java.util.ArrayList;

/** A tile map loaded from assets/maps/<id>.txt (one character per tile, first line = top row). */
public class GameMap {
    public final String id, name;
    public final int w, h;
    public final boolean outdoor;
    private final char[][] t; // [y][x]

    private static final String SOLID = "TBWX#wRIFSLCkbN";

    private GameMap(String id, String name, boolean outdoor, ArrayList<String> rows) {
        this.id = id; this.name = name; this.outdoor = outdoor;
        h = rows.size();
        int mw = 0;
        for (String r : rows) mw = Math.max(mw, r.length());
        w = mw;
        t = new char[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                t[y][x] = x < rows.get(y).length() ? rows.get(y).charAt(x) : 'T';
    }

    public static GameMap load(String id, String name, boolean outdoor) {
        String text = Gdx.files.internal("maps/" + id + ".txt").readString("UTF-8");
        ArrayList<String> rows = new ArrayList<String>();
        for (String line : text.split("\r?\n")) if (line.length() > 0) rows.add(line);
        return new GameMap(id, name, outdoor, rows);
    }

    public char at(int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) return 'T';
        return t[y][x];
    }

    public static boolean isSolid(char c) { return SOLID.indexOf(c) >= 0; }

    public int pixelW() { return w * Const.TILE; }
    public int pixelH() { return h * Const.TILE; }
}
