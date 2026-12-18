package com.example.projectstudy.core;

public interface SettingsRepository {
    NoteSort getNoteSort();
    void setNoteSort(NoteSort sort);
    boolean isHideDoneTasks();
    void setHideDoneTasks(boolean hide);
    int getSessionMinutes();
    void setSessionMinutes(int minutes);
}
