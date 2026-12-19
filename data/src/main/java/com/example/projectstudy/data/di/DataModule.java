package com.example.projectstudy.data.di;

import com.example.projectstudy.data.local.db.AppDatabase;
import com.example.projectstudy.data.local.prefs.PrefsSettingsRepository;
import com.example.projectstudy.data.local.prefs.PrefsStudyLogRepository;
import com.example.projectstudy.data.repository.RoomNoteRepository;
import com.example.projectstudy.data.repository.RoomTaskRepository;

import android.content.Context;

import androidx.room.Room;

import com.example.projectstudy.core.scope.IoExecutor;
import com.example.projectstudy.core.repository.NoteRepository;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.repository.StudyLogRepository;
import com.example.projectstudy.core.repository.TaskRepository;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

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
                .build();
    }

    @Provides
    @Singleton
    @IoExecutor
    public static Executor provideIoExecutor() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "studyhub-io");
            thread.setDaemon(true);
            return thread;
        });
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
