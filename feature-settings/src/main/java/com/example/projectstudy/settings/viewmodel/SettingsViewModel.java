package com.example.projectstudy.settings.viewmodel;

import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.model.ThemeMode;

import javax.inject.Inject;

public class SettingsViewModel extends ViewModel {

    private final SettingsRepository repository;

    @Inject
    public SettingsViewModel(SettingsRepository repository) {
        this.repository = repository;
    }

    public NoteSort getNoteSort() {
        return repository.getNoteSort();
    }

    public void setNoteSort(NoteSort sort) {
        repository.setNoteSort(sort);
    }

    public boolean isHideDoneTasks() {
        return repository.isHideDoneTasks();
    }

    public void setHideDoneTasks(boolean hide) {
        repository.setHideDoneTasks(hide);
    }

    public int getSessionMinutes() {
        return repository.getSessionMinutes();
    }

    public void setSessionMinutes(int minutes) {
        repository.setSessionMinutes(minutes);
    }

    public ThemeMode getThemeMode() {
        return repository.getThemeMode();
    }

    public void setThemeMode(ThemeMode mode) {
        repository.setThemeMode(mode);
    }

    public int getDailyGoalMinutes() {
        return repository.getDailyGoalMinutes();
    }

    public void setDailyGoalMinutes(int minutes) {
        repository.setDailyGoalMinutes(minutes);
    }

    public int getBreakMinutes() {
        return repository.getBreakMinutes();
    }

    public void setBreakMinutes(int minutes) {
        repository.setBreakMinutes(minutes);
    }
}
