package com.example.projectstudy.stats.fake;

import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.model.ThemeMode;

public class FakeSettingsRepository implements SettingsRepository {
    private int dailyGoalMinutes = 60;
    private int sessionMinutes = 25;
    private int breakMinutes = 5;

    @Override
    public NoteSort getNoteSort() {
        return NoteSort.NEWEST;
    }

    @Override
    public void setNoteSort(NoteSort sort) {}

    @Override
    public boolean isHideDoneTasks() {
        return false;
    }

    @Override
    public void setHideDoneTasks(boolean hide) {}

    @Override
    public int getSessionMinutes() {
        return sessionMinutes;
    }

    @Override
    public void setSessionMinutes(int minutes) {
        this.sessionMinutes = minutes;
    }

    @Override
    public ThemeMode getThemeMode() {
        return ThemeMode.SYSTEM;
    }

    @Override
    public void setThemeMode(ThemeMode mode) {}

    @Override
    public int getDailyGoalMinutes() {
        return dailyGoalMinutes;
    }

    @Override
    public void setDailyGoalMinutes(int minutes) {
        this.dailyGoalMinutes = minutes;
    }

    @Override
    public int getBreakMinutes() {
        return breakMinutes;
    }

    @Override
    public void setBreakMinutes(int minutes) {
        this.breakMinutes = minutes;
    }
}
