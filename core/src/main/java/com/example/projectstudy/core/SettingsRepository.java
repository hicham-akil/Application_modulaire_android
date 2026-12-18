package com.example.projectstudy.core;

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
