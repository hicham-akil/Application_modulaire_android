package com.example.projectstudy.tasks;

import com.example.projectstudy.core.ActivityScope;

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
