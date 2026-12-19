package com.example.projectstudy.stats.viewmodel;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.stats.fake.FakeSettingsRepository;
import com.example.projectstudy.stats.fake.FakeStudyLogRepository;
import com.example.projectstudy.stats.model.StatsSummary;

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

    @Test
    public void testLoadMonthReturnsAllDaysInMonthAscending() {
        fakeStudyLogRepository.putDay(new DayStudy("2024-02-01", 25, 1));
        fakeStudyLogRepository.putDay(new DayStudy("2024-02-29", 60, 2));

        List<DayStudy> feb2024 = viewModel.loadMonth(2024, 2);

        assertEquals(29, feb2024.size());
        assertEquals("2024-02-01", feb2024.get(0).getDateKey());
        assertEquals(25, feb2024.get(0).getMinutes());
        assertEquals("2024-02-29", feb2024.get(28).getDateKey());
        assertEquals(60, feb2024.get(28).getMinutes());
    }

    @Test
    public void testLoadDayReturnsStoredOrZero() {
        fakeStudyLogRepository.putDay(new DayStudy("2026-03-15", 45, 2));

        DayStudy found = viewModel.loadDay("2026-03-15");
        assertEquals(45, found.getMinutes());
        assertEquals(2, found.getSessions());

        DayStudy empty = viewModel.loadDay("2026-03-16");
        assertEquals(0, empty.getMinutes());
        assertEquals(0, empty.getSessions());
    }

    @Test
    public void testSelectedDateAndDisplayedMonthRetention() {
        viewModel.setSelectedDateKey("2026-02-14");
        viewModel.setDisplayedMonth(2026, 2);

        assertEquals("2026-02-14", viewModel.getSelectedDateKey());
        assertEquals(2026, viewModel.getDisplayedYear());
        assertEquals(2, viewModel.getDisplayedMonth());

        // Invalid values are ignored
        viewModel.setSelectedDateKey("invalid");
        viewModel.setDisplayedMonth(2026, 13);
        assertEquals("2026-02-14", viewModel.getSelectedDateKey());
        assertEquals(2026, viewModel.getDisplayedYear());
        assertEquals(2, viewModel.getDisplayedMonth());
    }
}
