package com.example.projectstudy.stats;

import com.example.projectstudy.core.DayStudy;
import com.example.projectstudy.core.StudyLogRepository;

import java.util.ArrayList;
import java.util.List;

public class FakeStudyLogRepository implements StudyLogRepository {
    private DayStudy today = new DayStudy("2026-03-31", 0, 0);
    private List<DayStudy> lastDays = new ArrayList<>();

    public void setToday(DayStudy today) {
        this.today = today;
    }

    public void setLastDays(List<DayStudy> lastDays) {
        this.lastDays = lastDays;
    }

    @Override
    public void addSession(int minutes) {
        if (minutes <= 0) return;
        int currentMin = today != null ? today.getMinutes() : 0;
        int currentSes = today != null ? today.getSessions() : 0;
        today = new DayStudy(today != null ? today.getDateKey() : "2026-03-31", currentMin + minutes, currentSes + 1);
    }

    @Override
    public DayStudy getToday() {
        return today;
    }

    @Override
    public List<DayStudy> getLastDays(int count) {
        return lastDays;
    }
}
