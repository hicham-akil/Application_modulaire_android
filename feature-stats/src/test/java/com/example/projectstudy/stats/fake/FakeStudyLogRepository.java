package com.example.projectstudy.stats.fake;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.util.StudyDates;
import com.example.projectstudy.core.repository.StudyLogRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeStudyLogRepository implements StudyLogRepository {
    private DayStudy today = new DayStudy("2026-03-31", 0, 0);
    private List<DayStudy> lastDays = new ArrayList<>();
    private final Map<String, DayStudy> byDate = new HashMap<>();

    public void setToday(DayStudy today) {
        this.today = today;
        if (today != null && today.getDateKey() != null) {
            byDate.put(today.getDateKey(), today);
        }
    }

    public void setLastDays(List<DayStudy> lastDays) {
        this.lastDays = lastDays;
        if (lastDays != null) {
            for (DayStudy day : lastDays) {
                if (day != null && day.getDateKey() != null) {
                    byDate.put(day.getDateKey(), day);
                }
            }
        }
    }

    public void putDay(DayStudy day) {
        if (day != null && day.getDateKey() != null) {
            byDate.put(day.getDateKey(), day);
        }
    }

    @Override
    public void addSession(int minutes) {
        if (minutes <= 0) return;
        int currentMin = today != null ? today.getMinutes() : 0;
        int currentSes = today != null ? today.getSessions() : 0;
        today = new DayStudy(today != null ? today.getDateKey() : "2026-03-31", currentMin + minutes, currentSes + 1);
        byDate.put(today.getDateKey(), today);
    }

    @Override
    public DayStudy getToday() {
        return today;
    }

    @Override
    public List<DayStudy> getLastDays(int count) {
        return lastDays;
    }

    @Override
    public DayStudy getDay(String dateKey) {
        DayStudy found = byDate.get(dateKey);
        return found != null ? found : new DayStudy(dateKey, 0, 0);
    }

    @Override
    public List<DayStudy> getRange(String startDateKey, int dayCount) {
        if (dayCount <= 0 || !StudyDates.isValidKey(startDateKey)) {
            return Collections.emptyList();
        }
        int capped = Math.min(dayCount, 62);
        List<DayStudy> list = new ArrayList<>(capped);
        for (int i = 0; i < capped; i++) {
            String key = StudyDates.addDays(startDateKey, i);
            if (key == null) break;
            list.add(getDay(key));
        }
        return list;
    }
}
