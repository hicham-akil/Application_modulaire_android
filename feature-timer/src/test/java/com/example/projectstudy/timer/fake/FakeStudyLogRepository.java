package com.example.projectstudy.timer.fake;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.repository.StudyLogRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FakeStudyLogRepository implements StudyLogRepository {
    private final List<Integer> loggedMinutes = new ArrayList<>();

    public List<Integer> getLoggedMinutes() {
        return loggedMinutes;
    }

    @Override
    public void addSession(int minutes) {
        loggedMinutes.add(minutes);
    }

    @Override
    public DayStudy getToday() {
        int total = 0;
        for (int m : loggedMinutes) {
            total += m;
        }
        return new DayStudy("2026-12-19", total, loggedMinutes.size());
    }

    @Override
    public List<DayStudy> getLastDays(int count) {
        return Collections.emptyList();
    }

    @Override
    public DayStudy getDay(String dateKey) {
        return new DayStudy(dateKey, 0, 0);
    }

    @Override
    public List<DayStudy> getRange(String startDateKey, int dayCount) {
        return Collections.emptyList();
    }
}
