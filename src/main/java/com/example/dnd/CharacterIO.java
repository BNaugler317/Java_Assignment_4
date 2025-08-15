package com.example.dnd;

import java.util.*;
import java.util.stream.Collectors;

public class CharacterIO {
    public static String toJson(CharacterSheet c) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append(jsonPair("name", c.name)).append(",");
        sb.append(jsonPair("race", c.race.name)).append(",");
        sb.append(jsonPair("class", c.dndClass.name)).append(",");
        sb.append(jsonPair("hitDie", c.dndClass.hitDie)).append(",");
        sb.append("\"abilities\":{");
        sb.append(jsonPair("STR", c.abilities.STR)).append(",");
        sb.append(jsonPair("DEX", c.abilities.DEX)).append(",");
        sb.append(jsonPair("CON", c.abilities.CON)).append(",");
        sb.append(jsonPair("INT", c.abilities.INT)).append(",");
        sb.append(jsonPair("WIS", c.abilities.WIS)).append(",");
        sb.append(jsonPair("CHA", c.abilities.CHA));
        sb.append("},");
        sb.append(jsonPair("alignment", c.alignment)).append(",");
        sb.append(jsonPair("background", c.background)).append(",");
        sb.append("\"equipment\":[");
        for (int i=0;i<c.equipment.size();i++) {
            Equipment e = c.equipment.get(i);
            sb.append("{").append(jsonPair("name", e.name)).append(",").append(jsonPair("category", e.category)).append("}");
            if (i < c.equipment.size()-1) sb.append(",");
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    public static String toPrettyText(CharacterSheet c) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CHARACTER SHEET ===\n");
        sb.append("Name: ").append(c.name).append("\n");
        sb.append("Race: ").append(c.race.name).append("\n");
        sb.append("Class: ").append(c.dndClass.name).append(" (").append(c.dndClass.hitDie).append(")").append("\n");
        sb.append("Alignment: ").append(c.alignment).append("\n\n");
        sb.append("Abilities:\n");
        sb.append(fmt("STR", c.abilities.STR));
        sb.append(fmt("DEX", c.abilities.DEX));
        sb.append(fmt("CON", c.abilities.CON));
        sb.append(fmt("INT", c.abilities.INT));
        sb.append(fmt("WIS", c.abilities.WIS));
        sb.append(fmt("CHA", c.abilities.CHA));
        sb.append("\nEquipment:\n");
        if (c.equipment.isEmpty()) sb.append("  (none)\n");
        else for (Equipment e : c.equipment) {
            sb.append("  - ").append(e.name).append(" [").append(e.category).append("]\n");
        }
        sb.append("\nBackground / Notes:\n");
        if (c.background == null || c.background.isBlank()) sb.append("  (none)\n");
        else sb.append(indent(c.background.trim(), "  ")).append("\n");
        return sb.toString();
    }

    private static String fmt(String name, int score) {
        int mod = (int)Math.floor((score - 10) / 2.0);
        return String.format("  %s: %2d (%+d)\n", name, score, mod);
    }

    private static String indent(String s, String pad) {
        return Arrays.stream(s.split("\\R")).map(line -> pad + line).collect(Collectors.joining("\n"));
    }

    private static String jsonPair(String key, String value) {
        return "\"" + escape(key) + "\":\"" + escape(value) + "\"";
    }
    private static String jsonPair(String key, int value) {
        return "\"" + escape(key) + "\":" + value;
    }
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
