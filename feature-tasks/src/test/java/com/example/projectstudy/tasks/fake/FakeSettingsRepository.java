package com.example.projectstudy.tasks.fake;

import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.model.ThemeMode;

public class FakeSettingsRepository implements SettingsRepository {
    private boolean hideDoneTasks = false;

    @Override
    public NoteSort getNoteSort() {
        return NoteSort.NEWEST;
    }

    @Override
    public void setNoteSort(NoteSort sort) {}

    @Override
    public boolean isHideDoneTasks() {
        return hideDoneTasks;
    }

    @Override
    public void setHideDoneTasks(boolean hide) {
        this.hideDoneTasks = hide;
    }

    @Override
    public int getSessionMinutes() {
        return 25;
    }

    @Override
    public void setSessionMinutes(int minutes) {}

    @Override
    public ThemeMode getThemeMode() {
        return ThemeMode.SYSTEM;
    }

    @Override
    public void setThemeMode(ThemeMode mode) {}

    @Override
    public int getDailyGoalMinutes() {
        return 60;
    }

    @Override
    public void setDailyGoalMinutes(int minutes) {}

    @Override
    public int getBreakMinutes() {
        return 5;
    }

    @Override
    public void setBreakMinutes(int minutes) {}
}
