package com.example.projectstudy.data;

import com.example.projectstudy.core.NoteRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;

@Module
public abstract class DataModule {
    @Binds
    @Singleton
    public abstract NoteRepository bindNoteRepository(InMemoryNoteRepository impl);
}
