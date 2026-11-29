package com.lanternbeyond;

import java.util.HashMap;

/** Static item definitions. */
public final class Items {
    public static final int HEAL_HP = 0, HEAL_MP = 1, KEY = 2;

    public static final class Def {
        public final String id, name, desc;
        public final int kind, amount;
        Def(String id, String name, String desc, int kind, int amount) {
            this.id = id; this.name = name; this.desc = desc; this.kind = kind; this.amount = amount;
        }
    }

    private static final HashMap<String, Def> DEFS = new HashMap<String, Def>();
    static {
        add("herb", "Herb", "Restores 30 HP.", HEAL_HP, 30);
        add("tonic", "Mana Tonic", "Restores 15 MP.", HEAL_MP, 15);
        add("lotion", "Soothing Lotion", "Smells of lavender. Restores 20 HP.", HEAL_HP, 20);
        add("shipment", "Supply Shipment", "Crate of magical ingredients. Quest item.", KEY, 0);
    }

    private static void add(String id, String name, String desc, int kind, int amount) {
        DEFS.put(id, new Def(id, name, desc, kind, amount));
    }

    public static Def get(String id) { return DEFS.get(id); }

    private Items() {}
}
