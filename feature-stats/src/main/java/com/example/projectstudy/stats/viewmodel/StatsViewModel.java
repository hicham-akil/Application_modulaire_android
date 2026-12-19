package com.example.projectstudy.stats.viewmodel;

import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.util.StudyDates;
import com.example.projectstudy.core.repository.StudyLogRepository;
import com.example.projectstudy.stats.model.StatsSummary;

import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

public class StatsViewModel extends ViewModel {

    private final StudyLogRepository studyLogRepository;
    private final SettingsRepository settingsRepository;

    private String selectedDateKey;
    private int displayedYear;
    private int displayedMonth; // 1..12

    @Inject
    public StatsViewModel(StudyLogRepository studyLogRepository, SettingsRepository settingsRepository) {
        this.studyLogRepository = studyLogRepository;
        this.settingsRepository = settingsRepository;
        String today = StudyDates.todayKey();
        this.selectedDateKey = today;
        this.displayedYear = StudyDates.getYear(today);
        this.displayedMonth = StudyDates.getMonth(today);
    }

    public String getSelectedDateKey() {
        return selectedDateKey;
    }

    public void setSelectedDateKey(String dateKey) {
        if (StudyDates.isValidKey(dateKey)) {
            this.selectedDateKey = dateKey;
        }
    }

    public int getDisplayedYear() {
        return displayedYear;
    }

    public int getDisplayedMonth() {
        return displayedMonth;
    }

    public void setDisplayedMonth(int year, int month) {
        if (month >= 1 && month <= 12) {
            this.displayedYear = year;
            this.displayedMonth = month;
        }
    }

    public List<DayStudy> loadMonth(int year, int month) {
        if (month < 1 || month > 12) {
            return Collections.emptyList();
        }
        int days = StudyDates.daysInMonth(year, month);
        String startKey = StudyDates.monthStartKey(year, month);
        return studyLogRepository.getRange(startKey, days);
    }

    public DayStudy loadDay(String dateKey) {
        if (!StudyDates.isValidKey(dateKey)) {
            return new DayStudy(dateKey, 0, 0);
        }
        return studyLogRepository.getDay(dateKey);
    }

    public int getDailyGoalMinutes() {
        return settingsRepository.getDailyGoalMinutes();
    }

    public StatsSummary loadSummary() {
        DayStudy today = studyLogRepository.getToday();
        int todayMinutes = today != null ? today.getMinutes() : 0;
        int dailyGoal = settingsRepository.getDailyGoalMinutes();

        int rawPercent = (dailyGoal > 0) ? (int) Math.round((todayMinutes * 100.0) / dailyGoal) : 0;
        int goalProgressPercent = Math.min(100, Math.max(0, rawPercent));

        List<DayStudy> last7Days = studyLogRepository.getLastDays(7);

        int totalMinutes = 0;
        int totalSessions = 0;
        DayStudy maxDay = null;
        int maxMinutes = 0;

        if (last7Days != null) {
            for (DayStudy day : last7Days) {
                totalMinutes += day.getMinutes();
                totalSessions += day.getSessions();
                if (day.getMinutes() > maxMinutes) {
                    maxMinutes = day.getMinutes();
                    maxDay = day;
                }
            }
        }

        if (maxMinutes == 0) {
            maxDay = null;
        }

        return new StatsSummary(todayMinutes, dailyGoal, goalProgressPercent,
                last7Days, totalMinutes, totalSessions, maxDay);
    }
}
