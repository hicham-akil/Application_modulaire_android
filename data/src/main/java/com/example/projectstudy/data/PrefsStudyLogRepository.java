package com.example.projectstudy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.projectstudy.core.DayStudy;
import com.example.projectstudy.core.StudyLogRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PrefsStudyLogRepository implements StudyLogRepository {

    private static final String PREF_NAME = "studyhub_study_log";
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private final SharedPreferences sharedPreferences;

    @Inject
    public PrefsStudyLogRepository(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private String getTodayKey() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        return sdf.format(Calendar.getInstance().getTime());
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
        String todayKey = getTodayKey();
        int minutes = sharedPreferences.getInt("min_" + todayKey, 0);
        int sessions = sharedPreferences.getInt("ses_" + todayKey, 0);
        return new DayStudy(todayKey, minutes, sessions);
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
            int minutes = sharedPreferences.getInt("min_" + dateKey, 0);
            int sessions = sharedPreferences.getInt("ses_" + dateKey, 0);
            list.add(new DayStudy(dateKey, minutes, sessions));
        }
        return list;
    }
}
