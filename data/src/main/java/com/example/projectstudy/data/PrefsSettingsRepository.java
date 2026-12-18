package com.example.projectstudy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.projectstudy.core.NoteSort;
import com.example.projectstudy.core.SettingsRepository;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PrefsSettingsRepository implements SettingsRepository {

    private static final String PREF_NAME = "studyhub_settings";
    private static final String KEY_NOTE_SORT = "note_sort";
    private static final String KEY_HIDE_DONE = "hide_done_tasks";
    private static final String KEY_SESSION_MINUTES = "session_minutes";

    private final SharedPreferences sharedPreferences;

    @Inject
    public PrefsSettingsRepository(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private int clamp(int minutes) {
        return Math.max(1, Math.min(120, minutes));
    }

    @Override
    public NoteSort getNoteSort() {
        String sortName = sharedPreferences.getString(KEY_NOTE_SORT, NoteSort.NEWEST.name());
        try {
            return NoteSort.valueOf(sortName);
        } catch (IllegalArgumentException e) {
            return NoteSort.NEWEST;
        }
    }

    @Override
    public void setNoteSort(NoteSort sort) {
        if (sort != null) {
            sharedPreferences.edit().putString(KEY_NOTE_SORT, sort.name()).apply();
        }
    }

    @Override
    public boolean isHideDoneTasks() {
        return sharedPreferences.getBoolean(KEY_HIDE_DONE, false);
    }

    @Override
    public void setHideDoneTasks(boolean hide) {
        sharedPreferences.edit().putBoolean(KEY_HIDE_DONE, hide).apply();
    }

    @Override
    public int getSessionMinutes() {
        int minutes = sharedPreferences.getInt(KEY_SESSION_MINUTES, 25);
        return clamp(minutes);
    }

    @Override
    public void setSessionMinutes(int minutes) {
        sharedPreferences.edit().putInt(KEY_SESSION_MINUTES, clamp(minutes)).apply();
    }
}
