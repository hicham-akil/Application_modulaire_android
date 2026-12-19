package com.example.projectstudy.core.repository;

import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.core.model.ThemeMode;

public interface SettingsRepository {
    NoteSort getNoteSort();
    void setNoteSort(NoteSort sort);
    boolean isHideDoneTasks();
    void setHideDoneTasks(boolean hide);
    int getSessionMinutes();
    void setSessionMinutes(int minutes);
    ThemeMode getThemeMode();
    void setThemeMode(ThemeMode mode);
    int getDailyGoalMinutes();
    void setDailyGoalMinutes(int minutes);
    int getBreakMinutes();
    void setBreakMinutes(int minutes);
}
