package com.example.projectstudy.stats;

import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.DayStudy;
import com.example.projectstudy.core.SettingsRepository;
import com.example.projectstudy.core.StudyLogRepository;

import java.util.List;
import javax.inject.Inject;

public class StatsViewModel extends ViewModel {

    private final StudyLogRepository studyLogRepository;
    private final SettingsRepository settingsRepository;

    @Inject
    public StatsViewModel(StudyLogRepository studyLogRepository, SettingsRepository settingsRepository) {
        this.studyLogRepository = studyLogRepository;
        this.settingsRepository = settingsRepository;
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
