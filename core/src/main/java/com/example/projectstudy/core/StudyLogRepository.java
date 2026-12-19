package com.example.projectstudy.core;

import java.util.List;

public interface StudyLogRepository {
    void addSession(int minutes);
    DayStudy getToday();
    List<DayStudy> getLastDays(int count);
    DayStudy getDay(String dateKey);
    List<DayStudy> getRange(String startDateKey, int dayCount);
}
