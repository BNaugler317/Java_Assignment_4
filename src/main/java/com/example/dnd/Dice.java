package com.example.dnd;

import java.util.*;

public class Dice {
    private static final Random RNG = new Random();

    public static int d6() { return RNG.nextInt(6) + 1; }

    public static int roll4d6DropLowest() {
        int[] r = new int[] { d6(), d6(), d6(), d6() };
        int sum = r[0] + r[1] + r[2] + r[3];
        int min = Math.min(Math.min(r[0], r[1]), Math.min(r[2], r[3]));
        return sum - min;
    }

    public static java.util.List<Integer> rollSixScores() {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (int i=0;i<6;i++) list.add(roll4d6DropLowest());
        return list;
    }
}
