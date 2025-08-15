package com.example.dnd;

import java.util.*;

public class AbilityScores {
    public int STR=10, DEX=10, CON=10, INT=10, WIS=10, CHA=10;

    public int mod(int score) {
        return (int) Math.floor((score - 10) / 2.0);
    }

    public AbilityScores withBonuses(Map<String, Integer> bonuses) {
        AbilityScores a = new AbilityScores();
        a.STR = STR + bonuses.getOrDefault("STR", 0);
        a.DEX = DEX + bonuses.getOrDefault("DEX", 0);
        a.CON = CON + bonuses.getOrDefault("CON", 0);
        a.INT = INT + bonuses.getOrDefault("INT", 0);
        a.WIS = WIS + bonuses.getOrDefault("WIS", 0);
        a.CHA = CHA + bonuses.getOrDefault("CHA", 0);
        return a;
    }
    // Convert scores to a map (STR/DEX/CON/INT/WIS/CHA)
    public Map<String,Integer> toMap() {
        Map<String,Integer> m = new LinkedHashMap<>();
        m.put("STR", STR);
        m.put("DEX", DEX);
        m.put("CON", CON);
        m.put("INT", INT);
        m.put("WIS", WIS);
        m.put("CHA", CHA);
        return m;
    }

    // Build scores from a map (missing keys default to 10)
    public static AbilityScores fromMap(Map<String,Integer> m) {
        AbilityScores a = new AbilityScores();
        a.STR = m.getOrDefault("STR", 10);
        a.DEX = m.getOrDefault("DEX", 10);
        a.CON = m.getOrDefault("CON", 10);
        a.INT = m.getOrDefault("INT", 10);
        a.WIS = m.getOrDefault("WIS", 10);
        a.CHA = m.getOrDefault("CHA", 10);
        return a;
    }
}
