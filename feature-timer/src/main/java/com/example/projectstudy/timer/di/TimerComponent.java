package com.example.projectstudy.timer.di;

import com.example.projectstudy.core.scope.ActivityScope;
import com.example.projectstudy.timer.ui.TimerActivity;

import dagger.Subcomponent;

@ActivityScope
@Subcomponent
public interface TimerComponent {
    @Subcomponent.Factory
    interface Factory {
        TimerComponent create();
    }

    void inject(TimerActivity activity);
}
