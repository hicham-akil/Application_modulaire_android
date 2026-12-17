package com.example.projectstudy.data;

import com.example.projectstudy.core.NoteRepository;
import com.example.projectstudy.core.TaskRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;

@Module
public abstract class DataModule {
    @Binds
    @Singleton
    public abstract NoteRepository bindNoteRepository(InMemoryNoteRepository impl);

    @Binds
    @Singleton
    public abstract TaskRepository bindTaskRepository(InMemoryTaskRepository impl);
}
