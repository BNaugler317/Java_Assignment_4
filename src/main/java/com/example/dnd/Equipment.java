package com.example.dnd;

public class Equipment {
    public final String name;
    public final String category;

    public Equipment(String name, String category) {
        this.name = name;
        this.category = category;
    }

    @Override public String toString() {
        return name + " [" + category + "]";
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipment)) return false;
        Equipment e = (Equipment) o;
        return name.equals(e.name) && category.equals(e.category);
    }
    @Override public int hashCode() {
        return name.hashCode() * 31 + category.hashCode();
    }
}
