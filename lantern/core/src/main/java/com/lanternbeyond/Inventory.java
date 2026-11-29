package com.lanternbeyond;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class Inventory {
    private final LinkedHashMap<String, Integer> items = new LinkedHashMap<String, Integer>();

    public void add(String id, int n) {
        Integer c = items.get(id);
        items.put(id, (c == null ? 0 : c) + n);
    }

    public boolean remove(String id, int n) {
        Integer c = items.get(id);
        if (c == null || c < n) return false;
        if (c == n) items.remove(id); else items.put(id, c - n);
        return true;
    }

    public int count(String id) {
        Integer c = items.get(id);
        return c == null ? 0 : c;
    }

    public boolean has(String id) { return count(id) > 0; }

    public ArrayList<String> ids() { return new ArrayList<String>(items.keySet()); }

    public void clear() { items.clear(); }
}
