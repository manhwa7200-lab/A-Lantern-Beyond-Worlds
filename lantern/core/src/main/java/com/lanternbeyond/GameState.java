package com.lanternbeyond;

import java.util.ArrayList;
import java.util.HashSet;

/** All mutable progress. Everything here is what gets saved. */
public class GameState {
    public String map = "forest";
    public float px, py;
    public int facing;
    public int gold, exp, level = 1;
    public QuestState quest = QuestState.NOT_ACCEPTED;
    public final Inventory inv = new Inventory();
    public final Relationships rel = new Relationships();
    public final HashSet<String> flags = new HashSet<String>();
    public Fighter hero = Fighter.hero();
    public Fighter nessa = Fighter.nessa();
    public boolean nessaInParty;

    public static GameState fresh() {
        GameState s = new GameState();
        s.inv.add("herb", 2);
        s.inv.add("tonic", 1);
        s.rel.register("nessa", "Nessa");
        return s;
    }

    public boolean has(String flag) { return flags.contains(flag); }
    public void set(String flag) { flags.add(flag); }

    public ArrayList<Fighter> party() {
        ArrayList<Fighter> p = new ArrayList<Fighter>();
        p.add(hero);
        if (nessaInParty) p.add(nessa);
        return p;
    }

    public int expToNext() { return 25 * level; }

    /** Adds experience; returns one message per level gained. */
    public ArrayList<String> addExp(int n) {
        ArrayList<String> msgs = new ArrayList<String>();
        exp += n;
        while (exp >= expToNext()) {
            exp -= expToNext();
            level++;
            hero.maxHp += 7; hero.maxMp += 2; hero.atk += 2; hero.def += 1; hero.mag += 1; hero.hp += 7; hero.mp += 2;
            nessa.maxHp += 5; nessa.maxMp += 4; nessa.atk += 1; nessa.def += 1; nessa.mag += 3; nessa.hp += 5; nessa.mp += 4;
            msgs.add("Level up! The party is now level " + level + ".");
        }
        return msgs;
    }
}
