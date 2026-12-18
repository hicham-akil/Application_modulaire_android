package com.example.projectstudy.stats;

import com.example.projectstudy.core.DayStudy;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class StatsViewModelTest {

    private FakeStudyLogRepository fakeStudyLogRepository;
    private FakeSettingsRepository fakeSettingsRepository;
    private StatsViewModel viewModel;

    @Before
    public void setUp() {
        fakeStudyLogRepository = new FakeStudyLogRepository();
        fakeSettingsRepository = new FakeSettingsRepository();
        viewModel = new StatsViewModel(fakeStudyLogRepository, fakeSettingsRepository);
    }

    @Test
    public void testGoalProgressCappedAt100() {
        fakeSettingsRepository.setDailyGoalMinutes(60);
        fakeStudyLogRepository.setToday(new DayStudy("2026-03-31", 120, 4));

        StatsSummary summary = viewModel.loadSummary();

        assertEquals(120, summary.getTodayMinutes());
        assertEquals(60, summary.getDailyGoal());
        assertEquals(100, summary.getGoalProgressPercent());
    }

    @Test
    public void testWeeklyTotalsAndBestDay() {
        fakeSettingsRepository.setDailyGoalMinutes(60);
        fakeStudyLogRepository.setToday(new DayStudy("2026-03-31", 30, 1));

        List<DayStudy> days = new ArrayList<>();
        days.add(new DayStudy("2026-03-25", 20, 1));
        days.add(new DayStudy("2026-03-26", 45, 2));
        days.add(new DayStudy("2026-03-27", 0, 0));
        days.add(new DayStudy("2026-03-28", 90, 3));
        days.add(new DayStudy("2026-03-29", 15, 1));
        days.add(new DayStudy("2026-03-30", 60, 2));
        days.add(new DayStudy("2026-03-31", 30, 1));

        fakeStudyLogRepository.setLastDays(days);

        StatsSummary summary = viewModel.loadSummary();

        assertEquals(260, summary.getTotal7DaysMinutes());
        assertEquals(10, summary.getTotal7DaysSessions());
        assertNotNull(summary.getBestDay());
        assertEquals("2026-03-28", summary.getBestDay().getDateKey());
        assertEquals(90, summary.getBestDay().getMinutes());
    }

    @Test
    public void testEmptyCase() {
        fakeSettingsRepository.setDailyGoalMinutes(60);
        fakeStudyLogRepository.setToday(new DayStudy("2026-03-31", 0, 0));

        List<DayStudy> days = new ArrayList<>();
        days.add(new DayStudy("2026-03-25", 0, 0));
        days.add(new DayStudy("2026-03-26", 0, 0));
        days.add(new DayStudy("2026-03-27", 0, 0));
        days.add(new DayStudy("2026-03-28", 0, 0));
        days.add(new DayStudy("2026-03-29", 0, 0));
        days.add(new DayStudy("2026-03-30", 0, 0));
        days.add(new DayStudy("2026-03-31", 0, 0));

        fakeStudyLogRepository.setLastDays(days);

        StatsSummary summary = viewModel.loadSummary();

        assertEquals(0, summary.getTodayMinutes());
        assertEquals(0, summary.getGoalProgressPercent());
        assertEquals(0, summary.getTotal7DaysMinutes());
        assertEquals(0, summary.getTotal7DaysSessions());
        assertNull(summary.getBestDay());
    }
}
