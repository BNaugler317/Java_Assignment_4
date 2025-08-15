package com.example.dnd;

import java.util.*;

public class DnDClass {
    public final String name;
    public final List<String> proficiencies; // weapon categories etc.
    public final String hitDie;

    public DnDClass(String name, String hitDie, List<String> proficiencies) {
        this.name = name;
        this.hitDie = hitDie;
        this.proficiencies = proficiencies;
    }

    @Override public String toString() {
        return name + " (" + hitDie + ")";
    }
}
