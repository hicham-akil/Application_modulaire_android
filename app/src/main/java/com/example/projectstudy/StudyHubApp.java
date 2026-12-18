package com.example.projectstudy;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.projectstudy.core.ThemeMode;
import com.example.projectstudy.notes.NotesComponent;
import com.example.projectstudy.notes.NotesComponentProvider;
import com.example.projectstudy.settings.SettingsComponent;
import com.example.projectstudy.settings.SettingsComponentProvider;
import com.example.projectstudy.tasks.TasksComponent;
import com.example.projectstudy.tasks.TasksComponentProvider;
import com.example.projectstudy.timer.TimerComponent;
import com.example.projectstudy.timer.TimerComponentProvider;
import com.example.projectstudy.stats.StatsComponent;
import com.example.projectstudy.stats.StatsComponentProvider;

public class StudyHubApp extends Application implements NotesComponentProvider, TasksComponentProvider, SettingsComponentProvider, TimerComponentProvider, StatsComponentProvider {

    private AppComponent appComponent;

    @Override
    public void onCreate() {
        super.onCreate();
        appComponent = DaggerAppComponent.factory().create(this);
        applyThemeMode(appComponent.settingsRepository().getThemeMode());
    }

    private void applyThemeMode(ThemeMode mode) {
        if (mode == ThemeMode.LIGHT) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (mode == ThemeMode.DARK) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public AppComponent getAppComponent() {
        return appComponent;
    }

    @Override
    public NotesComponent.Factory notesComponentFactory() {
        return appComponent.notesComponentFactory();
    }

    @Override
    public TasksComponent.Factory tasksComponentFactory() {
        return appComponent.tasksComponentFactory();
    }

    @Override
    public SettingsComponent.Factory settingsComponentFactory() {
        return appComponent.settingsComponentFactory();
    }

    @Override
    public TimerComponent.Factory timerComponentFactory() {
        return appComponent.timerComponentFactory();
    }

    @Override
    public StatsComponent.Factory statsComponentFactory() {
        return appComponent.statsComponentFactory();
    }
}
