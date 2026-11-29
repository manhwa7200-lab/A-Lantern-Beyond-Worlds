package com.lanternbeyond;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

/**
 * Tile maps, the player, entities, collision, exits and triggers.
 * Game logic uses y-DOWN pixel coordinates; only render() flips them for libGDX.
 */
public class World {
    public static class Exit {
        public final String map, toMap;
        public final int tx, ty, tw, th, toX, toY, facing;
        public Exit(String map, int tx, int ty, int tw, int th, String toMap, int toX, int toY, int facing) {
            this.map = map; this.tx = tx; this.ty = ty; this.tw = tw; this.th = th;
            this.toMap = toMap; this.toX = toX; this.toY = toY; this.facing = facing;
        }
    }

    public static class Trigger {
        public final String map;
        public final int tx, ty, tw, th;
        public final Entity.Cond cond;
        public final Runnable action;
        public Trigger(String map, int tx, int ty, int tw, int th, Entity.Cond cond, Runnable action) {
            this.map = map; this.tx = tx; this.ty = ty; this.tw = tw; this.th = th; this.cond = cond; this.action = action;
        }
    }

    private static class Drawable {
        float y, yDraw, x, w, h;   // y = sort key (feet, y-down); yDraw = bottom edge in render space
        TextureRegion r;
    }

    private static final int TRAIL = 14;
    private static final float[] DX = { 0, -1, 1, 0 };
    private static final float[] DY = { 1, 0, 0, -1 };

    public final GameState s;
    public final Assets a;
    public final HashMap<String, GameMap> maps = new HashMap<String, GameMap>();
    public final ArrayList<Entity> entities = new ArrayList<Entity>();
    public final ArrayList<Exit> exits = new ArrayList<Exit>();
    public final ArrayList<Trigger> triggers = new ArrayList<Trigger>();
    public GameMap cur;

    private boolean moving;
    private float walkT, animT;
    private final float[] trailX = new float[TRAIL], trailY = new float[TRAIL];
    private final int[] trailD = new int[TRAIL];
    private int trailHead;
    private final ArrayList<Drawable> draws = new ArrayList<Drawable>();
    private final Comparator<Drawable> byY = new Comparator<Drawable>() {
        public int compare(Drawable p, Drawable q) { return Float.compare(p.y, q.y); }
    };

    public World(GameState s, Assets a) {
        this.s = s; this.a = a;
        maps.put("forest", GameMap.load("forest", "Whispering Glade", true));
        maps.put("village", GameMap.load("village", "Lantern Hollow", true));
        maps.put("guild", GameMap.load("guild", "Adventurers' Guild", false));
        cur = maps.get("forest");
    }

    // ------------------------------------------------------------ placement
    public void setMap(String id) {
        cur = maps.get(id);
        s.map = id;
        resetTrail();
    }

    public void placePlayer(int tx, int ty, int facing) {
        s.px = tx * 16 + 8;
        s.py = ty * 16 + 12;
        s.facing = facing;
        resetTrail();
    }

    private void resetTrail() {
        for (int i = 0; i < TRAIL; i++) { trailX[i] = s.px; trailY[i] = s.py; trailD[i] = s.facing; }
        trailHead = 0;
    }

    public char tile(int tx, int ty) {
        char c = cur.at(tx, ty);
        if (c == 'N' && s.has("barrierDown")) return ',';
        return c;
    }

    // ------------------------------------------------------------ movement
    public void move(float dt, int dx, int dy) {
        moving = dx != 0 || dy != 0;
        if (!moving) return;
        if (dy < 0) s.facing = 3; else if (dy > 0) s.facing = 0; else if (dx < 0) s.facing = 1; else s.facing = 2;
        float sp = 72f * dt;
        float nx = s.px + dx * sp;
        if (!blocked(nx, s.py)) s.px = nx;
        float ny = s.py + dy * sp;
        if (!blocked(s.px, ny)) s.py = ny;
        walkT += dt;
        trailHead = (trailHead + 1) % TRAIL;
        trailX[trailHead] = s.px; trailY[trailHead] = s.py; trailD[trailHead] = s.facing;
    }

    private boolean blocked(float x, float y) {
        float[] xs = { x - 5, x + 5 };
        float[] ys = { y - 4, y };
        for (float cx : xs)
            for (float cy : ys)
                if (GameMap.isSolid(tile((int) Math.floor(cx / 16), (int) Math.floor(cy / 16)))) return true;
        for (Entity e : entities) {
            if (!e.solid || !e.map.equals(cur.id) || !e.isVisible(s)) continue;
            float ex = e.tx * 16 + 3, ey = e.ty * 16 + 8;
            if (x + 5 > ex && x - 5 < ex + 10 && y > ey && y - 4 < ey + 7) return true;
        }
        return false;
    }

    // ------------------------------------------------------------ queries
    public Entity findInteractable() {
        Entity best = null;
        float bestD = 1e9f;
        float[] reach = { 8f, 18f, 26f };
        for (float r : reach) {
            float fx = s.px + DX[s.facing] * r, fy = s.py - 4 + DY[s.facing] * r;
            for (Entity e : entities) {
                if (!e.map.equals(cur.id) || !e.isVisible(s) || e.talk == null) continue;
                float x0 = e.tx * 16 - 3, y0 = e.ty * 16 - 3, x1 = (e.tx + e.tw) * 16 + 3, y1 = (e.ty + e.th) * 16 + 3;
                if (fx >= x0 && fx <= x1 && fy >= y0 && fy <= y1) {
                    float d = Math.abs(fx - (x0 + x1) / 2) + Math.abs(fy - (y0 + y1) / 2);
                    if (d < bestD) { bestD = d; best = e; }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    private boolean inTiles(int tx, int ty, int tw, int th) {
        float x = s.px, y = s.py - 2;
        return x >= tx * 16 && x < (tx + tw) * 16 && y >= ty * 16 && y < (ty + th) * 16;
    }

    public Exit checkExit() {
        for (Exit e : exits) if (e.map.equals(cur.id) && inTiles(e.tx, e.ty, e.tw, e.th)) return e;
        return null;
    }

    public Trigger checkTrigger() {
        for (Trigger t : triggers)
            if (t.map.equals(cur.id) && inTiles(t.tx, t.ty, t.tw, t.th) && (t.cond == null || t.cond.ok(s))) return t;
        return null;
    }

    // ------------------------------------------------------------ rendering (batch already begun, world camera set)
    public void render(SpriteBatch b, OrthographicCamera cam, float dt) {
        animT += dt;
        int mw = cur.pixelW(), mh = cur.pixelH();
        float cx = mw <= Const.W ? mw / 2f : MathUtils.clamp(s.px, Const.W / 2f, mw - Const.W / 2f);
        float cyDown = mh <= Const.H ? mh / 2f : MathUtils.clamp(s.py, Const.H / 2f, mh - Const.H / 2f);
        cam.position.set(Math.round(cx), Math.round(mh - cyDown), 0);
        cam.update();
        b.setProjectionMatrix(cam.combined);

        // backdrop for maps smaller than the screen
        b.setColor(0.03f, 0.03f, 0.06f, 1f);
        b.draw(a.white, cam.position.x - Const.W / 2f - 2, cam.position.y - Const.H / 2f - 2, Const.W + 4, Const.H + 4);
        b.setColor(1f, 1f, 1f, 1f);

        int x0 = Math.max(0, (int) ((cam.position.x - Const.W / 2f) / 16)), x1 = Math.min(cur.w - 1, (int) ((cam.position.x + Const.W / 2f) / 16));
        float topDown = mh - (cam.position.y + Const.H / 2f);
        int y0 = Math.max(0, (int) (topDown / 16)), y1 = Math.min(cur.h - 1, (int) ((topDown + Const.H) / 16));
        boolean alt = ((int) (animT * 1.5f)) % 2 == 1;
        for (int ty = y0; ty <= y1; ty++)
            for (int tx = x0; tx <= x1; tx++) {
                char c = tile(tx, ty);
                float dx = tx * 16, dy = mh - (ty + 1) * 16;
                b.draw(a.tile(c, tx, ty, alt), dx, dy, 16, 16);
                if (c == 'N') {
                    b.setColor(0.7f, 0.45f, 1f, 0.18f + 0.14f * MathUtils.sin(animT * 4f + tx));
                    b.draw(a.white, dx, dy, 16, 16);
                    b.setColor(1f, 1f, 1f, 1f);
                }
            }

        // sprites sorted by feet position
        draws.clear();
        for (Entity e : entities) {
            if (!e.map.equals(cur.id) || !e.isVisible(s)) continue;
            if (e.sprite != null) {
                Assets.CharSheet sh = a.sheet(e.sprite);
                add(sh.f[e.facing][0], e.feetX(), e.feetY(), sh.fw, sh.fh);
            } else if (e.enemyArt != null) {
                float bob = MathUtils.sin(animT * 3f + e.tx) * 1.2f;
                add(a.enemy(e.enemyArt), e.feetX(), e.feetY() + bob, 20, 20);
            }
        }
        Assets.CharSheet hero = a.sheet("protagonist");
        int hf = moving ? ((int) (walkT * 8f)) % 4 : 0;
        add(hero.f[s.facing][hf], s.px, s.py, hero.fw, hero.fh);
        if (s.nessaInParty) {
            Assets.CharSheet ns = a.sheet("nessa");
            int ti = (trailHead + 1) % TRAIL;
            int nf = moving ? ((int) (walkT * 8f)) % 4 : 0;
            add(ns.f[trailD[ti]][nf], trailX[ti], trailY[ti], ns.fw, ns.fh);
        }
        Collections.sort(draws, byY);
        for (Drawable d : draws) b.draw(d.r, d.x, d.yDraw, d.w, d.h);

        // lantern glow around the hero (the game's symbol)
        float flick = 0.34f + 0.06f * MathUtils.sin(animT * 9f) + 0.03f * MathUtils.sin(animT * 23f);
        float gx = s.px + (s.facing == 1 ? -4 : 4), gy = mh - s.py + 8;
        b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        b.setColor(1f, 0.8f, 0.45f, flick);
        b.draw(a.glow, gx - 40, gy - 40, 80, 80);
        if (cur.outdoor) {
            for (int i = 0; i < 22; i++) {
                float fx = (i * 97.3f) % mw, fy = (i * 61.7f) % mh;
                fx += MathUtils.sin(animT * 0.6f + i) * 14f;
                fy += MathUtils.cos(animT * 0.5f + i * 1.7f) * 10f;
                float al = 0.35f + 0.35f * MathUtils.sin(animT * 2f + i * 2.1f);
                b.setColor(1f, 0.95f, 0.5f, al);
                b.draw(a.white, fx, fy, 2, 2);
            }
        }
        b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // ambient tint
        if (cur.id.equals("forest")) b.setColor(0.04f, 0.1f, 0.22f, 0.20f);
        else if (cur.id.equals("village")) b.setColor(0.12f, 0.08f, 0.25f, 0.10f);
        else b.setColor(0.25f, 0.12f, 0.02f, 0.10f);
        b.draw(a.white, cam.position.x - Const.W / 2f, cam.position.y - Const.H / 2f, Const.W, Const.H);
        b.setColor(1f, 1f, 1f, 1f);
    }

    private void add(TextureRegion r, float feetX, float feetY, float w, float h) {
        Drawable d = new Drawable();
        d.r = r; d.w = w; d.h = h;
        d.x = feetX - w / 2f;
        d.y = feetY;
        d.yDraw = cur.pixelH() - feetY - 2;
        draws.add(d);
    }
}
