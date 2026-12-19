package com.example.projectstudy.notes.di;

import com.example.projectstudy.core.scope.ActivityScope;
import com.example.projectstudy.notes.ui.NotesActivity;

import dagger.Subcomponent;

@ActivityScope
@Subcomponent
public interface NotesComponent {
    @Subcomponent.Factory
    interface Factory {
        NotesComponent create();
    }

    void inject(NotesActivity activity);
}
