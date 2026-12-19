package com.example.projectstudy.timer;

import com.example.projectstudy.core.scope.ActivityScope;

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
