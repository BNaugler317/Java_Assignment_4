package com.example.dnd;

import java.util.*;

/**
 * Central data source for races, classes, and quick reference tables.
 * - Keeps existing simple lists for your current UI.
 * - Adds richer maps for calculators (skills, AC/init, auto-assign array, etc.).
 */
public class Data {

    // =========================================================
    // =============== EXISTING SIMPLE LISTS ===================
    // =========================================================

    /** Simple race list (kept for compatibility with your UI). */
    public static List<Race> races() {
        return Arrays.asList(
            // PHB core
            Race.simple("Human", null, 0, null, 0),

            // Elves & Dwarves
            Race.simple("Elf", "DEX", 2, "INT", 1),            // use this as a generic Elf if you want
            Race.simple("Dwarf", "CON", 2, "WIS", 1),

            // Halflings
            Race.simple("Halfling", "DEX", 2, "CHA", 1),

            // Other PHB
            Race.simple("Half-Orc", "STR", 2, "CON", 1),
            Race.simple("Tiefling", "CHA", 2, "INT", 1),
            Race.simple("Gnome", "INT", 2, "DEX", 1),

            // ✅ New in this update
            Race.simple("Dragonborn", "STR", 2, "CHA", 1),

            // Half-Elf special: CHA +2 plus two flexible +1s (handled via raceBonuses())
            Race.simple("Half-Elf", "CHA", 2, null, 0)
        );
    }

    /** Simple class list (kept for compatibility with your UI). */
    public static List<DnDClass> classes() {
        return Arrays.asList(
            new DnDClass("Fighter",   "d10", Arrays.asList("Simple Weapons","Martial Weapons","Light Armor","Medium Armor","Shields")),
            new DnDClass("Wizard",    "d6",  Arrays.asList("Daggers","Darts","Slings","Quarterstaffs","Light Crossbows")),
            new DnDClass("Rogue",     "d8",  Arrays.asList("Simple Weapons","Light Armor","Hand Crossbows","Longswords","Rapiers","Shortswords")),
            new DnDClass("Cleric",    "d8",  Arrays.asList("Simple Weapons","Light Armor","Medium Armor","Shields")),
            new DnDClass("Barbarian", "d12", Arrays.asList("Simple Weapons","Martial Weapons","Light Armor","Medium Armor","Shields")),
            new DnDClass("Paladin",   "d10", Arrays.asList("Simple Weapons","Martial Weapons","All Armor","Shields")),

            // ✅ New in this update
            new DnDClass("Bard",      "d8",  Arrays.asList("Light Armor","Simple Weapons","Hand Crossbows","Longswords","Rapiers","Shortswords")),
            new DnDClass("Druid",     "d8",  Arrays.asList("Clubs","Daggers","Darts","Javelins","Maces","Quarterstaffs","Scimitars","Sickles","Slings","Spears",
                                                           "Light Armor (nonmetal)","Medium Armor (nonmetal)","Shields (nonmetal)")),
            new DnDClass("Monk",      "d8",  Arrays.asList("Simple Weapons","Shortswords")),
            new DnDClass("Ranger",    "d10", Arrays.asList("Simple Weapons","Martial Weapons","Light Armor","Medium Armor","Shields")),
            new DnDClass("Sorcerer",  "d6",  Arrays.asList("Daggers","Darts","Slings","Quarterstaffs","Light Crossbows")),
            new DnDClass("Warlock",   "d8",  Arrays.asList("Simple Weapons","Light Armor"))
        );
    }

    /** Simple equipment list (kept for compatibility). Expand later if you want. */
    public static List<Equipment> equipment() {
        return Arrays.asList(
            new Equipment("Longsword", "Martial Weapons"),
            new Equipment("Greatsword", "Martial Weapons"),
            new Equipment("Longbow", "Martial Weapons"),
            new Equipment("Dagger", "Daggers"),
            new Equipment("Quarterstaff", "Quarterstaffs"),
            new Equipment("Shortsword", "Shortswords"),
            new Equipment("Hand Crossbow", "Hand Crossbows"),
            new Equipment("Leather Armor", "Light Armor"),
            new Equipment("Studded Leather", "Light Armor"),
            new Equipment("Chain Shirt", "Medium Armor"),
            new Equipment("Scale Mail", "Medium Armor"),
            new Equipment("Shield", "Shields"),
            new Equipment("Explorer's Pack", "Packs"),
            new Equipment("Priest's Pack", "Packs")
        );
    }

    // =========================================================
    // ============ RICH LOOKUPS FOR CALCULATIONS ==============
    // =========================================================

    /** Ability score bonuses by *specific race/subrace* key. */
    public static Map<String, Map<String, Integer>> raceBonuses() {
        Map<String, Map<String, Integer>> m = new LinkedHashMap<>();

        // Dwarves
        m.put("Dwarf (Hill)",     mapOf(entry("CON", 2), entry("WIS", 1)));
        m.put("Dwarf (Mountain)", mapOf(entry("CON", 2), entry("STR", 2)));

        // Elves
        m.put("Elf (High)", mapOf(entry("DEX", 2), entry("INT", 1)));
        m.put("Elf (Wood)", mapOf(entry("DEX", 2), entry("WIS", 1)));
        m.put("Elf (Drow)", mapOf(entry("DEX", 2), entry("CHA", 1)));

        // Halflings
        m.put("Halfling (Lightfoot)", mapOf(entry("DEX", 2), entry("CHA", 1)));
        m.put("Halfling (Stout)",     mapOf(entry("DEX", 2), entry("CON", 1)));

        // Others
        m.put("Human",      mapOf(entry("STR",1), entry("DEX",1), entry("CON",1), entry("INT",1), entry("WIS",1), entry("CHA",1)));
        m.put("Dragonborn", mapOf(entry("STR",2), entry("CHA",1)));
        m.put("Gnome (Forest)", mapOf(entry("INT",2), entry("DEX",1)));
        m.put("Gnome (Rock)",   mapOf(entry("INT",2), entry("CON",1)));
        m.put("Half-Orc",   mapOf(entry("STR",2), entry("CON",1)));
        m.put("Tiefling",   mapOf(entry("INT",1), entry("CHA",2)));

        // Half-Elf: CHA +2 + two flexible +1s (UI should ask where to put FLEX_A / FLEX_B).
        m.put("Half-Elf",   mapOf(entry("CHA",2), entry("FLEX_A",1), entry("FLEX_B",1)));

        return m;
    }

    /** Base speed (ft) by race/subrace key. */
    public static Map<String, Integer> raceSpeed() {
        Map<String, Integer> s = new LinkedHashMap<>();
        s.put("Dwarf (Hill)", 25);
        s.put("Dwarf (Mountain)", 25);

        s.put("Elf (High)", 30);
        s.put("Elf (Wood)", 35); // Fleet of Foot
        s.put("Elf (Drow)", 30);

        s.put("Halfling (Lightfoot)", 25);
        s.put("Halfling (Stout)", 25);

        s.put("Human", 30);
        s.put("Dragonborn", 30);
        s.put("Gnome (Forest)", 25);
        s.put("Gnome (Rock)", 25);
        s.put("Half-Orc", 30);
        s.put("Tiefling", 30);
        s.put("Half-Elf", 30);
        return s;
    }

    /** Short feature blurbs for sheet output (level‑1 relevant). */
    public static Map<String, List<String>> raceFeatures() {
        Map<String, List<String>> f = new LinkedHashMap<>();

        f.put("Dwarf (Hill)", Arrays.asList(
            "Darkvision 60 ft",
            "Dwarven Combat Training",
            "Tool Proficiency (artisan's tools)",
            "Stonecunning (History x2 on stonework)",
            "Dwarven Toughness (+1 HP/level)"
        ));
        f.put("Dwarf (Mountain)", Arrays.asList(
            "Darkvision 60 ft",
            "Dwarven Combat Training",
            "Tool Proficiency (artisan's tools)",
            "Stonecunning",
            "Dwarven Armor Training (light + medium)"
        ));

        f.put("Elf (High)", Arrays.asList(
            "Darkvision 60 ft, Keen Senses (Perception)",
            "Fey Ancestry; Trance",
            "Elf Weapon Training",
            "Wizard cantrip; +1 language"
        ));
        f.put("Elf (Wood)", Arrays.asList(
            "Darkvision 60 ft, Keen Senses; Fey Ancestry; Trance",
            "Fleet of Foot (35 ft)",
            "Mask of the Wild"
        ));
        f.put("Elf (Drow)", Arrays.asList(
            "Superior Darkvision 120 ft; Sunlight Sensitivity",
            "Fey Ancestry; Trance",
            "Drow Magic (dancing lights; 3rd faerie fire; 5th darkness)"
        ));

        f.put("Halfling (Lightfoot)", Arrays.asList(
            "Brave (adv vs frightened)",
            "Halfling Nimbleness",
            "Naturally Stealthy"
        ));
        f.put("Halfling (Stout)", Arrays.asList(
            "Brave; Halfling Nimbleness",
            "Stout Resilience (adv vs poison; resist poison)"
        ));

        f.put("Human", Arrays.asList("Extra Language (+1)"));

        f.put("Dragonborn", Arrays.asList(
            "Draconic Ancestry (choose type)",
            "Breath Weapon (DC 8+CON+prof)",
            "Damage Resistance (ancestry type)"
        ));

        f.put("Gnome (Forest)", Arrays.asList(
            "Darkvision 60 ft; Gnome Cunning (adv on Int/Wis/Cha saves vs magic)",
            "Minor Illusion cantrip; Speak with Small Beasts"
        ));
        f.put("Gnome (Rock)", Arrays.asList(
            "Darkvision 60 ft; Gnome Cunning",
            "Artificer's Lore; Tinker"
        ));

        f.put("Half-Orc", Arrays.asList(
            "Darkvision 60 ft; Menacing (Intimidation prof)",
            "Relentless Endurance (to 1 HP 1/long rest)",
            "Savage Attacks (+1 die on melee crit)"
        ));

        f.put("Tiefling", Arrays.asList(
            "Darkvision 60 ft",
            "Hellish Resistance (fire)",
            "Infernal Legacy (thaumaturgy; 3rd hellish rebuke; 5th darkness)"
        ));

        f.put("Half-Elf", Arrays.asList(
            "Darkvision 60 ft; Fey Ancestry",
            "Skill Versatility (+2 skills of choice)",
            "Languages: Common, Elvish, +1 choice"
        ));

        return f;
    }

    // ===================== Classes: detailed ==================

    /** "Choose N from list" helper for skills. */
    public static final class SkillChoice {
        public final int choose;
        public final List<String> from;
        public SkillChoice(int choose, List<String> from) { this.choose = choose; this.from = from; }
    }

    /** Level‑1 class info used by calculators and UI. */
    public static final class ClassInfo {
        public final String hitDie;                 // e.g., "d10"
        public final List<String> savingThrows;     // ["STR","CON"]
        public final List<String> armorProfs;       // human‑readable
        public final List<String> weaponProfs;      // human‑readable
        public final List<String> toolProfs;        // may be empty
        public final SkillChoice skillChoices;      // choose N from [...]
        public final List<String> startingEquipment;// bullet strings

        public ClassInfo(String hitDie, List<String> savingThrows,
                         List<String> armorProfs, List<String> weaponProfs,
                         List<String> toolProfs, SkillChoice skillChoices,
                         List<String> startingEquipment) {
            this.hitDie = hitDie;
            this.savingThrows = savingThrows;
            this.armorProfs = armorProfs;
            this.weaponProfs = weaponProfs;
            this.toolProfs = toolProfs;
            this.skillChoices = skillChoices;
            this.startingEquipment = startingEquipment;
        }
    }

    /** PHB classes (level‑1 essentials). */
    public static Map<String, ClassInfo> classesInfo() {
        Map<String, ClassInfo> c = new LinkedHashMap<>();

        c.put("Barbarian", new ClassInfo(
            "d12",
            Arrays.asList("STR","CON"),
            Arrays.asList("Light Armor","Medium Armor","Shields"),
            Arrays.asList("Simple Weapons","Martial Weapons"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("Animal Handling","Athletics","Intimidation","Nature","Perception","Survival")),
            Arrays.asList(
                "(a) a greataxe or (b) any martial melee weapon",
                "(a) two handaxes or (b) any simple weapon",
                "(a) an explorer’s pack or (b) a dungeoneer’s pack",
                "Four javelins"
            )
        ));

        c.put("Bard", new ClassInfo(
            "d8",
            Arrays.asList("DEX","CHA"),
            Arrays.asList("Light Armor"),
            Arrays.asList("Simple Weapons","Hand Crossbows","Longswords","Rapiers","Shortswords"),
            Arrays.asList("Three musical instruments (choice)"),
            new SkillChoice(3, Arrays.asList(
                "Acrobatics","Animal Handling","Arcana","Athletics","Deception","History","Insight","Intimidation",
                "Investigation","Medicine","Nature","Perception","Performance","Persuasion","Religion","Sleight of Hand","Stealth","Survival"
            )),
            Arrays.asList(
                "(a) a rapier or (b) a longsword or (c) any simple weapon",
                "(a) a diplomat’s pack or (b) an entertainer’s pack",
                "(a) a lute or (b) any other musical instrument",
                "Leather armor and a dagger"
            )
        ));

        c.put("Cleric", new ClassInfo(
            "d8",
            Arrays.asList("WIS","CHA"),
            Arrays.asList("Light Armor","Medium Armor","Shields"),
            Arrays.asList("Simple Weapons"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("History","Insight","Medicine","Persuasion","Religion")),
            Arrays.asList(
                "(a) a mace or (b) a warhammer (if proficient)",
                "(a) scale mail or (b) leather armor or (c) chain mail (if proficient)",
                "(a) a light crossbow and 20 bolts or (b) any simple weapon",
                "(a) a priest’s pack or (b) an explorer’s pack",
                "A shield and a holy symbol"
            )
        ));

        c.put("Druid", new ClassInfo(
            "d8",
            Arrays.asList("INT","WIS"),
            Arrays.asList("Light Armor (nonmetal)","Medium Armor (nonmetal)","Shields (nonmetal)"),
            Arrays.asList("Clubs","Daggers","Darts","Javelins","Maces","Quarterstaffs","Scimitars","Sickles","Slings","Spears"),
            Arrays.asList("Herbalism kit"),
            new SkillChoice(2, Arrays.asList("Arcana","Animal Handling","Insight","Medicine","Nature","Perception","Religion","Survival")),
            Arrays.asList(
                "(a) a wooden shield or (b) any simple weapon",
                "(a) a scimitar or (b) any simple melee weapon",
                "Leather armor, an explorer’s pack, and a druidic focus"
            )
        ));

        c.put("Fighter", new ClassInfo(
            "d10",
            Arrays.asList("STR","CON"),
            Arrays.asList("All Armor","Shields"),
            Arrays.asList("Simple Weapons","Martial Weapons"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("Acrobatics","Animal Handling","Athletics","History","Insight","Intimidation","Perception","Survival")),
            Arrays.asList(
                "(a) chain mail or (b) leather armor, longbow, and 20 arrows",
                "(a) a martial weapon and a shield or (b) two martial weapons",
                "(a) a light crossbow and 20 bolts or (b) two handaxes",
                "(a) a dungeoneer’s pack or (b) an explorer’s pack"
            )
        ));

        c.put("Monk", new ClassInfo(
            "d8",
            Arrays.asList("STR","DEX"),
            Collections.emptyList(),
            Arrays.asList("Simple Weapons","Shortswords"),
            Arrays.asList("One artisan’s tools or one musical instrument (choice)"),
            new SkillChoice(2, Arrays.asList("Acrobatics","Athletics","History","Insight","Religion","Stealth")),
            Arrays.asList(
                "(a) a shortsword or (b) any simple weapon",
                "(a) a dungeoneer’s pack or (b) an explorer’s pack",
                "10 darts"
            )
        ));

        c.put("Paladin", new ClassInfo(
            "d10",
            Arrays.asList("WIS","CHA"),
            Arrays.asList("All Armor","Shields"),
            Arrays.asList("Simple Weapons","Martial Weapons"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("Athletics","Insight","Intimidation","Medicine","Persuasion","Religion")),
            Arrays.asList(
                "(a) a martial weapon and a shield or (b) two martial weapons",
                "(a) five javelins or (b) any simple melee weapon",
                "(a) a priest’s pack or (b) an explorer’s pack",
                "Chain mail and a holy symbol"
            )
        ));

        c.put("Ranger", new ClassInfo(
            "d10",
            Arrays.asList("STR","DEX"),
            Arrays.asList("Light Armor","Medium Armor","Shields"),
            Arrays.asList("Simple Weapons","Martial Weapons"),
            Collections.emptyList(),
            new SkillChoice(3, Arrays.asList("Animal Handling","Athletics","Insight","Investigation","Nature","Perception","Stealth","Survival")),
            Arrays.asList(
                "(a) scale mail or (b) leather armor",
                "(a) two shortswords or (b) two simple melee weapons",
                "(a) a dungeoneer’s pack or (b) an explorer’s pack",
                "A longbow and a quiver of 20 arrows"
            )
        ));

        c.put("Rogue", new ClassInfo(
            "d8",
            Arrays.asList("DEX","INT"),
            Arrays.asList("Light Armor"),
            Arrays.asList("Simple Weapons","Hand Crossbows","Longswords","Rapiers","Shortswords"),
            Arrays.asList("Thieves' tools"),
            new SkillChoice(4, Arrays.asList("Acrobatics","Athletics","Deception","Insight","Intimidation","Investigation","Perception","Performance","Persuasion","Sleight of Hand","Stealth")),
            Arrays.asList(
                "(a) a rapier or (b) a shortsword",
                "(a) a shortbow & 20 arrows or (b) a shortsword",
                "(a) a burglar’s pack or (b) a dungeoneer’s pack or (c) an explorer’s pack",
                "Leather armor, two daggers, and thieves’ tools"
            )
        ));

        c.put("Sorcerer", new ClassInfo(
            "d6",
            Arrays.asList("CON","CHA"),
            Collections.emptyList(),
            Arrays.asList("Daggers","Darts","Slings","Quarterstaffs","Light Crossbows"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("Arcana","Deception","Insight","Intimidation","Persuasion","Religion")),
            Arrays.asList(
                "(a) a light crossbow & 20 bolts or (b) any simple weapon",
                "(a) a component pouch or (b) an arcane focus",
                "(a) a dungeoneer’s pack or (b) an explorer’s pack",
                "Two daggers"
            )
        ));

        c.put("Warlock", new ClassInfo(
            "d8",
            Arrays.asList("WIS","CHA"),
            Arrays.asList("Light Armor"),
            Arrays.asList("Simple Weapons"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("Arcana","Deception","History","Intimidation","Investigation","Nature","Religion")),
            Arrays.asList(
                "(a) a light crossbow & 20 bolts or (b) any simple weapon",
                "(a) a component pouch or (b) an arcane focus",
                "(a) a scholar’s pack or (b) a dungeoneer’s pack",
                "Leather armor, any simple weapon, and two daggers"
            )
        ));

        c.put("Wizard", new ClassInfo(
            "d6",
            Arrays.asList("INT","WIS"),
            Collections.emptyList(),
            Arrays.asList("Daggers","Darts","Slings","Quarterstaffs","Light Crossbows"),
            Collections.emptyList(),
            new SkillChoice(2, Arrays.asList("Arcana","History","Insight","Investigation","Medicine","Religion")),
            Arrays.asList(
                "(a) a quarterstaff or (b) a dagger",
                "(a) a component pouch or (b) an arcane focus",
                "(a) a scholar’s pack or (b) an explorer’s pack",
                "A spellbook"
            )
        ));

        return c;
    }

    /** Priority order to lay the Standard Array 15,14,13,12,10,8 for each class. */
    public static Map<String, List<String>> abilityPriorityByClass() {
        Map<String, List<String>> p = new LinkedHashMap<>();
        p.put("Barbarian", Arrays.asList("STR","CON","DEX","WIS","CHA","INT"));
        p.put("Bard",      Arrays.asList("CHA","DEX","CON","WIS","INT","STR"));
        p.put("Cleric",    Arrays.asList("WIS","CON","STR","DEX","CHA","INT"));
        p.put("Druid",     Arrays.asList("WIS","CON","DEX","INT","STR","CHA"));
        p.put("Fighter",   Arrays.asList("STR","CON","DEX","WIS","CHA","INT")); // swap STR/DEX for Dex build
        p.put("Monk",      Arrays.asList("DEX","WIS","CON","STR","CHA","INT"));
        p.put("Paladin",   Arrays.asList("STR","CHA","CON","WIS","DEX","INT"));
        p.put("Ranger",    Arrays.asList("DEX","WIS","CON","STR","INT","CHA"));
        p.put("Rogue",     Arrays.asList("DEX","INT","CHA","CON","WIS","STR"));
        p.put("Sorcerer",  Arrays.asList("CHA","CON","DEX","WIS","INT","STR"));
        p.put("Warlock",   Arrays.asList("CHA","CON","DEX","WIS","STR","INT"));
        p.put("Wizard",    Arrays.asList("INT","CON","DEX","WIS","CHA","STR"));
        return p;
    }

    // =========================================================
    // ===================== Small helpers =====================
    // =========================================================
    private static <K,V> Map<K,V> mapOf(Map.Entry<K,V>... entries) {
        Map<K,V> m = new LinkedHashMap<>();
        for (Map.Entry<K,V> e : entries) m.put(e.getKey(), e.getValue());
        return m;
    }
    private static <K,V> Map.Entry<K,V> entry(K k, V v) {
        return new AbstractMap.SimpleEntry<>(k, v);
    }
}

         
