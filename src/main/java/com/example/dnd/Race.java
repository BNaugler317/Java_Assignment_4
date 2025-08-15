package com.example.dnd;

import java.util.Map;
import java.util.LinkedHashMap;

public class Race {
    public final String name;
    public final Map<String, Integer> abilityBonuses;

    public Race(String name, Map<String,Integer> abilityBonuses) {
        this.name = name;
        this.abilityBonuses = abilityBonuses;
    }

    public static Race simple(String name, String a1, int v1, String a2, int v2) {
        Map<String,Integer> m = new LinkedHashMap<>();
        if (a1 != null) m.put(a1, v1);
        if (a2 != null) m.put(a2, v2);
        return new Race(name, m);
    }

    @Override public String toString() {
        return name;
    }
}
