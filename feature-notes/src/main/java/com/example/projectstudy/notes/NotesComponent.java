package com.example.projectstudy.notes;

import com.example.projectstudy.core.scope.ActivityScope;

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
