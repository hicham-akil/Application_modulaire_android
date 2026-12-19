package com.example.projectstudy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.projectstudy.core.DayStudy;
import com.example.projectstudy.core.StudyDates;
import com.example.projectstudy.core.StudyLogRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PrefsStudyLogRepository implements StudyLogRepository {

    private static final String PREF_NAME = "studyhub_study_log";
    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final int MAX_RANGE_DAYS = 62;

    private final SharedPreferences sharedPreferences;

    @Inject
    public PrefsStudyLogRepository(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private String getTodayKey() {
        return StudyDates.todayKey();
    }

    @Override
    public void addSession(int minutes) {
        if (minutes <= 0) {
            return;
        }
        String todayKey = getTodayKey();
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
    public DayStudy getToday() {
        return getDay(getTodayKey());
    }

    @Override
    public List<DayStudy> getLastDays(int count) {
        List<DayStudy> list = new ArrayList<>();
        if (count <= 0) {
            return list;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        for (int i = count - 1; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -i);
            String dateKey = sdf.format(cal.getTime());
            list.add(readDay(dateKey));
        }
        return list;
    }

    @Override
    public DayStudy getDay(String dateKey) {
        if (!StudyDates.isValidKey(dateKey)) {
            return new DayStudy(dateKey, 0, 0);
        }
        return readDay(dateKey);
    }

    @Override
    public List<DayStudy> getRange(String startDateKey, int dayCount) {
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
