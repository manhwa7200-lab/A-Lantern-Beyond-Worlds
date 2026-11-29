package com.lanternbeyond;

/** Anything placed on a map: NPCs, signs, the quest board, decorative monsters. Tile coordinates are y-down. */
public class Entity {
    public interface Cond { boolean ok(GameState s); }
    public interface Talk { Dialogue talk(); }

    public final String id, map;
    public final int tx, ty;
    public int tw = 1, th = 1;
    public String sprite;     // character sheet name, or null
    public String enemyArt;   // static enemy picture id, or null
    public int facing = 0;    // 0 down, 1 left, 2 right, 3 up
    public boolean solid;
    public Cond visible;
    public Talk talk;

    public Entity(String id, String map, int tx, int ty) { this.id = id; this.map = map; this.tx = tx; this.ty = ty; }

    public Entity size(int w, int h) { tw = w; th = h; return this; }
    public Entity npc(String sheet, int facing) { sprite = sheet; this.facing = facing; solid = true; return this; }
    public Entity art(String enemy) { enemyArt = enemy; return this; }
    public Entity when(Cond c) { visible = c; return this; }
    public Entity onTalk(Talk t) { talk = t; return this; }

    public boolean isVisible(GameState s) { return visible == null || visible.ok(s); }
    public float feetX() { return tx * 16 + 8; }
    public float feetY() { return ty * 16 + 14; }
}
