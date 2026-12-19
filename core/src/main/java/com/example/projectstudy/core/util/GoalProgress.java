package com.example.projectstudy.core.util;

public final class GoalProgress {

    private GoalProgress() {
    }

    public static int percent(int minutes, int goal) {
        if (goal <= 0 || minutes <= 0) {
            return 0;
        }
        int pct = (int) Math.round((minutes * 100.0) / goal);
        return Math.min(100, Math.max(0, pct));
    }
}
