package com.example.projectstudy.di;

import android.content.Context;

import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.data.di.DataModule;
import com.example.projectstudy.home.HomeActivity;
import com.example.projectstudy.navigation.ActivityNavigator;
import com.example.projectstudy.notes.di.NotesComponent;
import com.example.projectstudy.settings.di.SettingsComponent;
import com.example.projectstudy.stats.di.StatsComponent;
import com.example.projectstudy.tasks.di.TasksComponent;
import com.example.projectstudy.timer.di.TimerComponent;

import javax.inject.Singleton;

import dagger.BindsInstance;
import dagger.Component;

@Singleton
@Component(modules = {DataModule.class, NavigationModule.class})
public interface AppComponent {
    @Component.Factory
    interface Factory {
        AppComponent create(@BindsInstance Context context);
    }

    void inject(HomeActivity activity);

    SettingsRepository settingsRepository();
    ActivityNavigator activityNavigator();

    NotesComponent.Factory notesComponentFactory();
    TasksComponent.Factory tasksComponentFactory();
    SettingsComponent.Factory settingsComponentFactory();
    TimerComponent.Factory timerComponentFactory();
    StatsComponent.Factory statsComponentFactory();
}
