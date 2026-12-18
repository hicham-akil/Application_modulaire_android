package com.example.projectstudy;

import android.app.Application;

import com.example.projectstudy.notes.NotesComponent;
import com.example.projectstudy.notes.NotesComponentProvider;
import com.example.projectstudy.settings.SettingsComponent;
import com.example.projectstudy.settings.SettingsComponentProvider;
import com.example.projectstudy.tasks.TasksComponent;
import com.example.projectstudy.tasks.TasksComponentProvider;
import com.example.projectstudy.timer.TimerComponent;
import com.example.projectstudy.timer.TimerComponentProvider;

public class StudyHubApp extends Application implements NotesComponentProvider, TasksComponentProvider, SettingsComponentProvider, TimerComponentProvider {

    private AppComponent appComponent;

    @Override
    public void onCreate() {
        super.onCreate();
        appComponent = DaggerAppComponent.factory().create(this);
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
}
