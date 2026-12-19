package com.example.projectstudy.core.util;

public final class ActivityLevel {

    private ActivityLevel() {
    }

    public static int of(int minutes, int dailyGoal) {
        if (minutes <= 0 || dailyGoal <= 0) {
            return 0;
        }
        long scaled = (long) minutes * 100L;
        if (scaled >= (long) dailyGoal * 100L) {
            return 4;
        }
        if (scaled >= (long) dailyGoal * 50L) {
            return 3;
        }
        if (scaled >= (long) dailyGoal * 25L) {
            return 2;
        }
        return 1;
    }
}
