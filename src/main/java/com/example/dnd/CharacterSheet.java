package com.example.dnd;

import java.util.*;

public class CharacterSheet {
    public String name = "Unnamed Adventurer";
    public Race race = Data.races().get(0);
    public DnDClass dndClass = Data.classes().get(0);
    public AbilityScores abilities = new AbilityScores();
    public String alignment = "True Neutral";
    public String background = "";
    public List<Equipment> equipment = new ArrayList<>();

    public void reset() {
        name = "Unnamed Adventurer";
        race = Data.races().get(0);
        dndClass = Data.classes().get(0);
        abilities = new AbilityScores();
        alignment = "True Neutral";
        background = "";
        equipment = new ArrayList<>();
    }
    public Map<String,Integer> abilitiesMap() {
        return abilities.toMap();
    }

    public void setAbilitiesFromMap(Map<String,Integer> map) {
        abilities = AbilityScores.fromMap(map);
    }
}
