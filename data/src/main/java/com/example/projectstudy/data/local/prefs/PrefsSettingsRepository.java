package com.example.projectstudy.data.local.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.model.ThemeMode;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PrefsSettingsRepository implements SettingsRepository {

    private static final String PREF_NAME = "studyhub_settings";
    private static final String KEY_NOTE_SORT = "note_sort";
    private static final String KEY_HIDE_DONE = "hide_done_tasks";
    private static final String KEY_SESSION_MINUTES = "session_minutes";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_DAILY_GOAL_MINUTES = "daily_goal_minutes";
    private static final String KEY_BREAK_MINUTES = "break_minutes";

    private final SharedPreferences sharedPreferences;

    @Inject
    public PrefsSettingsRepository(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private int clampSession(int minutes) {
        return Math.max(1, Math.min(120, minutes));
    }

    private int clampGoal(int minutes) {
        return Math.max(10, Math.min(240, minutes));
    }

    private int clampBreak(int minutes) {
        return Math.max(1, Math.min(60, minutes));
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
        return clampSession(minutes);
    }

    @Override
    public void setSessionMinutes(int minutes) {
        sharedPreferences.edit().putInt(KEY_SESSION_MINUTES, clampSession(minutes)).apply();
    }

    @Override
    public ThemeMode getThemeMode() {
        String modeName = sharedPreferences.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name());
        try {
            return ThemeMode.valueOf(modeName);
        } catch (IllegalArgumentException e) {
            return ThemeMode.SYSTEM;
        }
    }

    @Override
    public void setThemeMode(ThemeMode mode) {
        if (mode != null) {
            sharedPreferences.edit().putString(KEY_THEME_MODE, mode.name()).apply();
        }
    }

    @Override
    public int getDailyGoalMinutes() {
        int minutes = sharedPreferences.getInt(KEY_DAILY_GOAL_MINUTES, 60);
        return clampGoal(minutes);
    }

    @Override
    public void setDailyGoalMinutes(int minutes) {
        sharedPreferences.edit().putInt(KEY_DAILY_GOAL_MINUTES, clampGoal(minutes)).apply();
    }

    @Override
    public int getBreakMinutes() {
        int minutes = sharedPreferences.getInt(KEY_BREAK_MINUTES, 5);
        return clampBreak(minutes);
    }

    @Override
    public void setBreakMinutes(int minutes) {
        sharedPreferences.edit().putInt(KEY_BREAK_MINUTES, clampBreak(minutes)).apply();
    }
}
