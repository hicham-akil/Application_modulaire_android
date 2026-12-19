package com.example.projectstudy.settings;

import com.example.projectstudy.core.scope.ActivityScope;

import dagger.Subcomponent;

@ActivityScope
@Subcomponent
public interface SettingsComponent {
    @Subcomponent.Factory
    interface Factory {
        SettingsComponent create();
    }

    void inject(SettingsActivity activity);
}
