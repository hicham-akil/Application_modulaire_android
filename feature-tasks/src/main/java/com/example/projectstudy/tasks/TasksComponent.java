package com.example.projectstudy.tasks;

import com.example.projectstudy.core.scope.ActivityScope;

import dagger.Subcomponent;

@ActivityScope
@Subcomponent
public interface TasksComponent {
    @Subcomponent.Factory
    interface Factory {
        TasksComponent create();
    }

    void inject(TasksActivity activity);
}
