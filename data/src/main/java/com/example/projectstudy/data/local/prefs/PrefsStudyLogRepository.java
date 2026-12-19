package com.example.projectstudy.data.local.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.util.StudyDates;
import com.example.projectstudy.core.repository.StudyLogRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PrefsStudyLogRepository implements StudyLogRepository {

    private static final String PREF_NAME = "studyhub_study_log";
    private static final int MAX_RANGE_DAYS = 62;

    private final SharedPreferences sharedPreferences;

    @Inject
    public PrefsStudyLogRepository(Context context) {
        this(context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE));
    }

    PrefsStudyLogRepository(SharedPreferences sharedPreferences) {
        this.sharedPreferences = sharedPreferences;
    }

    @Override
    public synchronized void addSession(int minutes) {
        if (minutes <= 0) {
            return;
        }
        String todayKey = StudyDates.todayKey();
        String minKey = "min_" + todayKey;
        String sesKey = "ses_" + todayKey;

        int currentMin = sharedPreferences.getInt(minKey, 0);
        int currentSes = sharedPreferences.getInt(sesKey, 0);

        sharedPreferences.edit()
                .putInt(minKey, currentMin + minutes)
                .putInt(sesKey, currentSes + 1)
                .apply();
    }

    @Override
    public synchronized DayStudy getToday() {
        return getDay(StudyDates.todayKey());
    }

    @Override
    public synchronized List<DayStudy> getLastDays(int count) {
        if (count <= 0) {
            return Collections.emptyList();
        }
        String todayKey = StudyDates.todayKey();
        String startKey = StudyDates.addDays(todayKey, -(count - 1));
        if (startKey == null) {
            return Collections.emptyList();
        }
        List<DayStudy> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String dateKey = StudyDates.addDays(startKey, i);
            if (dateKey == null) {
                break;
            }
            list.add(readDay(dateKey));
        }
        return list;
    }

    @Override
    public synchronized DayStudy getDay(String dateKey) {
        if (!StudyDates.isValidKey(dateKey)) {
            return new DayStudy(dateKey, 0, 0);
        }
        return readDay(dateKey);
    }

    @Override
    public synchronized List<DayStudy> getRange(String startDateKey, int dayCount) {
        if (dayCount <= 0 || !StudyDates.isValidKey(startDateKey)) {
            return Collections.emptyList();
        }
        int capped = Math.min(dayCount, MAX_RANGE_DAYS);
        List<DayStudy> list = new ArrayList<>(capped);
        for (int i = 0; i < capped; i++) {
            String key = StudyDates.addDays(startDateKey, i);
            if (key == null) {
                break;
            }
            list.add(readDay(key));
        }
        return list;
    }

    private DayStudy readDay(String dateKey) {
        int minutes = sharedPreferences.getInt("min_" + dateKey, 0);
        int sessions = sharedPreferences.getInt("ses_" + dateKey, 0);
        return new DayStudy(dateKey, minutes, sessions);
    }
}
