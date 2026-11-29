package com.lanternbeyond;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

import java.util.ArrayList;

/** Local save using libGDX Preferences (SharedPreferences on Android, a file on desktop). One slot. */
public final class SaveManager {
    private static final String PREFS = "lantern_beyond_worlds";
    private static final String KEY = "save";

    /** Plain data holder so libGDX Json can (de)serialise it. */
    public static class Data {
        public int version = 1;
        public String map, quest;
        public float px, py;
        public int facing, gold, exp, level;
        public boolean nessaInParty;
        public String[] flags;
        public String[] itemIds;
        public int[] itemCounts;
        public String[] bondIds;
        public int[] bondValues;
        public int[] hero, nessa; // maxHp, hp, maxMp, mp, atk, def, mag
    }

    private static int[] pack(Fighter f) {
        return new int[] { f.maxHp, f.hp, f.maxMp, f.mp, f.atk, f.def, f.mag };
    }

    private static void unpack(Fighter f, int[] a) {
        if (a == null || a.length < 7) return;
        f.maxHp = a[0]; f.hp = a[1]; f.maxMp = a[2]; f.mp = a[3]; f.atk = a[4]; f.def = a[5]; f.mag = a[6];
    }

    public static boolean exists() {
        try { return Gdx.app.getPreferences(PREFS).contains(KEY); } catch (Exception e) { return false; }
    }

    public static boolean save(GameState s) {
        try {
            Data d = new Data();
            d.map = s.map; d.px = s.px; d.py = s.py; d.facing = s.facing;
            d.gold = s.gold; d.exp = s.exp; d.level = s.level;
            d.quest = s.quest.name(); d.nessaInParty = s.nessaInParty;
            d.flags = s.flags.toArray(new String[0]);
            ArrayList<String> ids = s.inv.ids();
            d.itemIds = ids.toArray(new String[0]);
            d.itemCounts = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++) d.itemCounts[i] = s.inv.count(ids.get(i));
            ArrayList<String> bi = new ArrayList<String>();
            ArrayList<Integer> bv = new ArrayList<Integer>();
            for (Relationships.Bond b : s.rel.all()) { bi.add(b.id); bv.add(b.affinity); }
            d.bondIds = bi.toArray(new String[0]);
            d.bondValues = new int[bv.size()];
            for (int i = 0; i < bv.size(); i++) d.bondValues[i] = bv.get(i);
            d.hero = pack(s.hero); d.nessa = pack(s.nessa);
            Preferences p = Gdx.app.getPreferences(PREFS);
            p.putString(KEY, new Json().toJson(d));
            p.flush();
            return true;
        } catch (Exception e) {
            Gdx.app.error("Save", "Could not save", e);
            return false;
        }
    }

    /** Returns the loaded state, or null if there is no usable save. */
    public static GameState load() {
        try {
            Preferences p = Gdx.app.getPreferences(PREFS);
            if (!p.contains(KEY)) return null;
            Json json = new Json();
            json.setIgnoreUnknownFields(true);
            Data d = json.fromJson(Data.class, p.getString(KEY));
            if (d == null || d.map == null) return null;
            GameState s = GameState.fresh();
            s.inv.clear();
            s.map = d.map; s.px = d.px; s.py = d.py; s.facing = d.facing;
            s.gold = d.gold; s.exp = d.exp; s.level = Math.max(1, d.level);
            s.quest = QuestState.valueOf(d.quest);
            s.nessaInParty = d.nessaInParty;
            if (d.flags != null) for (String f : d.flags) s.flags.add(f);
            if (d.itemIds != null) for (int i = 0; i < d.itemIds.length; i++) s.inv.add(d.itemIds[i], d.itemCounts[i]);
            if (d.bondIds != null) for (int i = 0; i < d.bondIds.length; i++) s.rel.set(d.bondIds[i], d.bondValues[i]);
            unpack(s.hero, d.hero); unpack(s.nessa, d.nessa);
            return s;
        } catch (Exception e) {
            Gdx.app.error("Save", "Could not load", e);
            return null;
        }
    }

    private SaveManager() {}
}
