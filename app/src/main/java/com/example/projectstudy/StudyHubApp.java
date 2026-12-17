package com.example.projectstudy;

import android.app.Application;

import com.example.projectstudy.notes.NotesComponent;
import com.example.projectstudy.notes.NotesComponentProvider;

public class StudyHubApp extends Application implements NotesComponentProvider {

    private AppComponent appComponent;

    @Override
    public void onCreate() {
        super.onCreate();
        appComponent = DaggerAppComponent.factory().create(this);
    }

    @Override
    public NotesComponent.Factory notesComponentFactory() {
        return appComponent.notesComponentFactory();
    }
}
