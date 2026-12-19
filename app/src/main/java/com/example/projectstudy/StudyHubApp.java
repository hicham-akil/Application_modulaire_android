package com.example.projectstudy;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.projectstudy.core.model.ThemeMode;
import com.example.projectstudy.di.AppComponent;
import com.example.projectstudy.di.DaggerAppComponent;
import com.example.projectstudy.navigation.ActivityNavigator;
import com.example.projectstudy.notes.di.NotesComponent;
import com.example.projectstudy.notes.di.NotesComponentProvider;
import com.example.projectstudy.settings.di.SettingsComponent;
import com.example.projectstudy.settings.di.SettingsComponentProvider;
import com.example.projectstudy.tasks.di.TasksComponent;
import com.example.projectstudy.tasks.di.TasksComponentProvider;
import com.example.projectstudy.timer.di.TimerComponent;
import com.example.projectstudy.timer.di.TimerComponentProvider;
import com.example.projectstudy.stats.di.StatsComponent;
import com.example.projectstudy.stats.di.StatsComponentProvider;

public class StudyHubApp extends Application implements NotesComponentProvider, TasksComponentProvider, SettingsComponentProvider, TimerComponentProvider, StatsComponentProvider {

    private AppComponent appComponent;

    @Override
    public void onCreate() {
        super.onCreate();
        appComponent = DaggerAppComponent.factory().create(this);
        applyThemeMode(appComponent.settingsRepository().getThemeMode());
        ActivityNavigator navigator = appComponent.activityNavigator();
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                navigator.setCurrentActivity(activity);
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                navigator.clearCurrentActivity(activity);
            }
        });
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
