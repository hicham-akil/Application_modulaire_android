package com.example.projectstudy.stats;

import com.example.projectstudy.core.ActivityScope;

import dagger.Subcomponent;

@ActivityScope
@Subcomponent
public interface StatsComponent {
    @Subcomponent.Factory
    interface Factory {
        StatsComponent create();
    }

    void inject(StatsActivity activity);
}
