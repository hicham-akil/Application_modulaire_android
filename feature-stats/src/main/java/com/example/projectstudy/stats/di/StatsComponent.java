package com.example.projectstudy.stats.di;

import com.example.projectstudy.core.scope.ActivityScope;
import com.example.projectstudy.stats.ui.StatsActivity;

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
