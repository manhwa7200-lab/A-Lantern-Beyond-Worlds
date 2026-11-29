package com.lanternbeyond;

import java.util.LinkedHashMap;

/**
 * Relationship data for the whole cast. The full game will have several adult romance
 * candidates; every Bond is an adult by design and affinity only changes through
 * the player's choices. The demo only uses the "nessa" entry.
 */
public class Relationships {
    public static class Bond {
        public final String id, name;
        public int affinity;
        Bond(String id, String name) { this.id = id; this.name = name; }
    }

    private final LinkedHashMap<String, Bond> bonds = new LinkedHashMap<String, Bond>();

    public void register(String id, String name) {
        if (!bonds.containsKey(id)) bonds.put(id, new Bond(id, name));
    }

    public Bond get(String id) { return bonds.get(id); }

    public int affinity(String id) {
        Bond b = bonds.get(id);
        return b == null ? 0 : b.affinity;
    }

    public void add(String id, int delta) {
        Bond b = bonds.get(id);
        if (b != null) b.affinity += delta;
    }

    public void set(String id, int value) {
        Bond b = bonds.get(id);
        if (b != null) b.affinity = value;
    }

    public java.util.Collection<Bond> all() { return bonds.values(); }

    public static String stage(int affinity) {
        if (affinity >= 4) return "Close friend";
        if (affinity >= 2) return "Friendly";
        return "Acquaintance";
    }
}
