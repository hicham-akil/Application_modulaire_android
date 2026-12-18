package com.example.projectstudy;

import android.app.Application;

import com.example.projectstudy.notes.NotesComponent;
import com.example.projectstudy.notes.NotesComponentProvider;
import com.example.projectstudy.tasks.TasksComponent;
import com.example.projectstudy.tasks.TasksComponentProvider;

public class StudyHubApp extends Application implements NotesComponentProvider, TasksComponentProvider {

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
}
