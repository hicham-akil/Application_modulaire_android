package com.example.projectstudy.settings.di;

import com.example.projectstudy.core.scope.ActivityScope;
import com.example.projectstudy.settings.ui.SettingsActivity;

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
