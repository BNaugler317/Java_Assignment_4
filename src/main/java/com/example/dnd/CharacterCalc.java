package com.example.dnd;

import java.util.*;

/**
 * CharacterCalc: glue code that turns selections (race, class, gear)
 * into filled-in numbers (abilities, skills, AC, initiative, speed).
 *
 * Minimal integration:
 *  - Call autoAssignStandardArray(className) to get 15/14/13/12/10/8 placed well
 *  - Call applyRaceBonuses(...) to add racial bonuses (Half-Elf supported)
 *  - Call computeInitiative(...), computeSpeed(...), computeAC(...)
 *  - Call computeSkillBonuses(...) with user's chosen proficient skills
 */
public final class CharacterCalc {

    private CharacterCalc() {}

    // === ABILITIES ===========================================================

    /** Returns a fresh ability map with all six ability names set (uppercased). */
    public static Map<String,Integer> emptyAbilities() {
        Map<String,Integer> m = new LinkedHashMap<>();
        m.put("STR", 0); m.put("DEX", 0); m.put("CON", 0);
        m.put("INT", 0); m.put("WIS", 0); m.put("CHA", 0);
        return m;
    }

    /** Standard array in descending order. */
    private static final List<Integer> STANDARD_ARRAY = Arrays.asList(15,14,13,12,10,8);

    /**
     * Assigns the standard array to abilities based on class priority
     * (from Data.abilityPriorityByClass()) and returns a new map.
     */
    public static Map<String,Integer> autoAssignStandardArray(String className) {
        Map<String, List<String>> pref = Data.abilityPriorityByClass();
        List<String> order = pref.getOrDefault(className, Arrays.asList("STR","DEX","CON","INT","WIS","CHA"));
        Map<String,Integer> out = emptyAbilities();
        for (int i = 0; i < order.size() && i < STANDARD_ARRAY.size(); i++) {
            out.put(order.get(i), STANDARD_ARRAY.get(i));
        }
        return out;
    }

    /** Apply race bonuses from Data.raceBonuses(). Supports Half-Elf FLEX_A / FLEX_B. */
    public static Map<String,Integer> applyRaceBonuses(Map<String,Integer> base,
                                                       String raceName,
                                                       String flexAAbility, // used if race has FLEX_A
                                                       String flexBAbility) { // used if race has FLEX_B
        Map<String,Integer> result = new LinkedHashMap<>(normalizeAbilities(base));
        Map<String, Map<String,Integer>> rb = Data.raceBonuses();
        Map<String,Integer> bonuses = rb.get(raceName);
        if (bonuses == null) {
            // Try to fall back to generic race names if the app uses "Elf" etc.
            bonuses = rb.getOrDefault(toSubraceKey(raceName), null);
        }
        if (bonuses == null) return result;

        for (Map.Entry<String,Integer> e : bonuses.entrySet()) {
            String key = e.getKey();
            int val = e.getValue();
            if ("FLEX_A".equals(key)) {
                if (isAbility(flexAAbility)) inc(result, flexAAbility, val);
            } else if ("FLEX_B".equals(key)) {
                if (isAbility(flexBAbility)) inc(result, flexBAbility, val);
            } else {
                inc(result, key, val);
            }
        }
        return result;
    }

    private static Map<String,Integer> normalizeAbilities(Map<String,Integer> in) {
        Map<String,Integer> m = emptyAbilities();
        for (String a : m.keySet()) {
            Integer v = in.get(a);
            if (v != null) m.put(a, v);
        }
        return m;
    }
    private static boolean isAbility(String a) {
        return a != null && Arrays.asList("STR","DEX","CON","INT","WIS","CHA").contains(a);
    }
    private static void inc(Map<String,Integer> m, String key, int by) {
        m.put(key, m.getOrDefault(key, 0) + by);
    }
    private static String toSubraceKey(String raceName) {
        // convenience: if user picks "Elf", prefer High Elf baseline
        if ("Elf".equalsIgnoreCase(raceName)) return "Elf (High)";
        if ("Dwarf".equalsIgnoreCase(raceName)) return "Dwarf (Hill)";
        if ("Halfling".equalsIgnoreCase(raceName)) return "Halfling (Lightfoot)";
        if ("Gnome".equalsIgnoreCase(raceName)) return "Gnome (Forest)";
        return raceName;
    }

    // === MODIFIERS / DERIVED =================================================

    public static int mod(int score) {
        // floor((score - 10)/2)
        int diff = score - 10;
        // integer division in Java truncates toward 0, so adjust negatives
        return diff >= 0 ? diff / 2 : (diff - 1) / 2;
    }

    public static int proficiencyBonusAtLevel(int level) {
        // PHB progression: 2,2,2,2,3,3,3,3,4...
        if (level <= 4) return 2;
        if (level <= 8) return 3;
        if (level <= 12) return 4;
        if (level <= 16) return 5;
        return 6;
    }

    public static int computeInitiative(Map<String,Integer> abilities) {
        return mod(abilities.getOrDefault("DEX", 10));
    }

    public static int computeSpeed(String raceName) {
        Integer sp = Data.raceSpeed().get(raceName);
        if (sp == null) sp = Data.raceSpeed().get(toSubraceKey(raceName));
        return sp != null ? sp : 30;
    }

    /**
     * Compute AC from armor + shield.
     * Supported common level-1 armors (+ Unarmored fallback).
     * Armor names should match your equipment list (case-insensitive).
     */
    public static int computeAC(String armorName, boolean hasShield, Map<String,Integer> abilities,
                                String className) {
        int dexMod = mod(abilities.getOrDefault("DEX", 10));
        int ac;
        String a = armorName == null ? "" : armorName.trim().toLowerCase(Locale.ROOT);

        if (a.isEmpty() || "none".equals(a)) {
            // Unarmored: 10 + DEX; special cases for Monk/Barbarian at level 1
            if ("Monk".equalsIgnoreCase(className)) {
                ac = 10 + dexMod + mod(abilities.getOrDefault("WIS", 10));
            } else if ("Barbarian".equalsIgnoreCase(className)) {
                ac = 10 + dexMod + mod(abilities.getOrDefault("CON", 10));
            } else {
                ac = 10 + dexMod;
            }
        } else if (a.equals("padded") || a.equals("leather armor") || a.equals("leather")) {
            ac = 11 + dexMod;
        } else if (a.equals("studded leather")) {
            ac = 12 + dexMod;
        } else if (a.equals("hide")) {
            ac = 12 + Math.min(dexMod, 2);
        } else if (a.equals("chain shirt")) {
            ac = 13 + Math.min(dexMod, 2);
        } else if (a.equals("scale mail")) {
            ac = 14 + Math.min(dexMod, 2);
        } else if (a.equals("breastplate")) {
            ac = 14 + Math.min(dexMod, 2);
        } else if (a.equals("half plate")) {
            ac = 15 + Math.min(dexMod, 2);
        } else if (a.equals("ring mail")) {
            ac = 14;
        } else if (a.equals("chain mail") || a.equals("chainmail")) {
            ac = 16;
        } else if (a.equals("splint")) {
            ac = 17;
        } else if (a.equals("plate")) {
            ac = 18;
        } else {
            // Fallback to unarmored if name not recognized
            ac = 10 + dexMod;
        }

        if (hasShield) ac += 2;
        return ac;
    }

    // === SKILLS ==============================================================

    /** Ability used by each skill (PHB). */
    public static Map<String,String> skillAbilities() {
        Map<String,String> m = new LinkedHashMap<>();
        m.put("Acrobatics","DEX");
        m.put("Animal Handling","WIS");
        m.put("Arcana","INT");
        m.put("Athletics","STR");
        m.put("Deception","CHA");
        m.put("History","INT");
        m.put("Insight","WIS");
        m.put("Intimidation","CHA");
        m.put("Investigation","INT");
        m.put("Medicine","WIS");
        m.put("Nature","INT");
        m.put("Perception","WIS");
        m.put("Performance","CHA");
        m.put("Persuasion","CHA");
        m.put("Religion","INT");
        m.put("Sleight of Hand","DEX");
        m.put("Stealth","DEX");
        m.put("Survival","WIS");
        return m;
    }

    /**
     * Compute all skill bonuses. Supply which skills are proficient.
     * proficiencyBonus should be 2 at level 1.
     */
    public static Map<String,Integer> computeSkillBonuses(Map<String,Integer> abilities,
                                                          Set<String> proficientSkills,
                                                          int proficiencyBonus) {
        Map<String,Integer> out = new LinkedHashMap<>();
        Map<String,String> map = skillAbilities();
        for (Map.Entry<String,String> e : map.entrySet()) {
            String skill = e.getKey();
            String ability = e.getValue();
            int base = mod(abilities.getOrDefault(ability, 10));
            if (proficientSkills != null && proficientSkills.contains(skill)) {
                base += proficiencyBonus;
            }
            out.put(skill, base);
        }
        return out;
    }

    // === CLASS & STARTING INFO ==============================================

    /** Convenience getter for a class’s level-1 info from Data.classesInfo(). */
    public static Data.ClassInfo classInfo(String className) {
        Map<String, Data.ClassInfo> map = Data.classesInfo();
        return map.get(className);
    }

    /** Return the list of skills a class can choose from, and how many to pick. */
    public static Data.SkillChoice classSkillChoice(String className) {
        Data.ClassInfo ci = classInfo(className);
        return ci != null ? ci.skillChoices : new Data.SkillChoice(0, Collections.emptyList());
    }
}
