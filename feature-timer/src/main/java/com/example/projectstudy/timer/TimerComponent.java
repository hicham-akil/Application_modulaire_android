package com.example.projectstudy.timer;

import com.example.projectstudy.core.ActivityScope;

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
