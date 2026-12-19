package com.example.projectstudy.tasks.di;

import com.example.projectstudy.core.scope.ActivityScope;
import com.example.projectstudy.tasks.ui.TasksActivity;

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
