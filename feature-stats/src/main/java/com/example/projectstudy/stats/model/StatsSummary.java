package com.example.projectstudy.stats.model;

import com.example.projectstudy.core.model.DayStudy;

import java.util.List;

public class StatsSummary {
    private final int todayMinutes;
    private final int dailyGoal;
    private final int goalProgressPercent;
    private final List<DayStudy> last7Days;
    private final int total7DaysMinutes;
    private final int total7DaysSessions;
    private final DayStudy bestDay;

    public StatsSummary(int todayMinutes, int dailyGoal, int goalProgressPercent,
                        List<DayStudy> last7Days, int total7DaysMinutes,
                        int total7DaysSessions, DayStudy bestDay) {
        this.todayMinutes = todayMinutes;
        this.dailyGoal = dailyGoal;
        this.goalProgressPercent = goalProgressPercent;
        this.last7Days = last7Days;
        this.total7DaysMinutes = total7DaysMinutes;
        this.total7DaysSessions = total7DaysSessions;
        this.bestDay = bestDay;
    }

    public int getTodayMinutes() {
        return todayMinutes;
    }

    public int getDailyGoal() {
        return dailyGoal;
    }

    public int getGoalProgressPercent() {
        return goalProgressPercent;
    }

    public List<DayStudy> getLast7Days() {
        return last7Days;
    }

    public int getTotal7DaysMinutes() {
        return total7DaysMinutes;
    }

    public int getTotal7DaysSessions() {
        return total7DaysSessions;
    }

    public DayStudy getBestDay() {
        return bestDay;
    }
}
