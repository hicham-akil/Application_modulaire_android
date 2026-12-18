package com.example.projectstudy.data;

import android.content.Context;

import androidx.room.Room;

import com.example.projectstudy.core.NoteRepository;
import com.example.projectstudy.core.SettingsRepository;
import com.example.projectstudy.core.StudyLogRepository;
import com.example.projectstudy.core.TaskRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;

@Module
public abstract class DataModule {

    @Provides
    @Singleton
    public static AppDatabase provideDatabase(Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, "studyhub.db")
                .allowMainThreadQueries()
                .build();
    }

    @Binds
    @Singleton
    public abstract NoteRepository bindNoteRepository(RoomNoteRepository impl);

    @Binds
    @Singleton
    public abstract TaskRepository bindTaskRepository(RoomTaskRepository impl);

    @Binds
    @Singleton
    public abstract SettingsRepository bindSettingsRepository(PrefsSettingsRepository impl);

    @Binds
    @Singleton
    public abstract StudyLogRepository bindStudyLogRepository(PrefsStudyLogRepository impl);
}
