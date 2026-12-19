package com.example.projectstudy.core.util;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class StudyDatesTest {

    @Test
    public void weekStartKey_mondayFirstLocale() {
        // 2026-12-19 is a Saturday; in France (Monday-first) week starts 2026-12-14
        assertEquals("2026-12-14", StudyDates.weekStartKey("2026-12-19", Locale.FRANCE));
        // Monday itself returns itself
        assertEquals("2026-12-14", StudyDates.weekStartKey("2026-12-14", Locale.FRANCE));
        // Sunday returns Monday of that week
        assertEquals("2026-12-14", StudyDates.weekStartKey("2026-12-20", Locale.FRANCE));
    }

    @Test
    public void weekStartKey_sundayFirstLocale() {
        // 2026-12-19 is a Saturday; in US (Sunday-first) week starts 2026-12-13
        assertEquals("2026-12-13", StudyDates.weekStartKey("2026-12-19", Locale.US));
        // Sunday returns itself
        assertEquals("2026-12-13", StudyDates.weekStartKey("2026-12-13", Locale.US));
    }

    @Test
    public void daysInMonth_includingLeapFebruary() {
        assertEquals(29, StudyDates.daysInMonth(2024, 2));
        assertEquals(28, StudyDates.daysInMonth(2025, 2));
        assertEquals(29, StudyDates.daysInMonth(2000, 2));
        assertEquals(28, StudyDates.daysInMonth(1900, 2));
        assertEquals(30, StudyDates.daysInMonth(2026, 4));
        assertEquals(31, StudyDates.daysInMonth(2026, 12));
    }

    @Test
    public void addDays_acrossMonthAndYearBoundaries() {
        assertEquals("2026-01-02", StudyDates.addDays("2025-12-30", 3));
        assertEquals("2025-12-30", StudyDates.addDays("2026-01-02", -3));
        assertEquals("2024-02-29", StudyDates.addDays("2024-02-28", 1));
        assertEquals("2024-03-01", StudyDates.addDays("2024-02-29", 1));
        assertEquals("2025-03-01", StudyDates.addDays("2025-02-28", 1));
        assertNull(StudyDates.addDays("invalid", 1));
    }

    @Test
    public void isFuture_handlesPastTodayFutureAndInvalid() {
        String today = StudyDates.todayKey();
        String yesterday = StudyDates.addDays(today, -1);
        String tomorrow = StudyDates.addDays(today, 1);

        assertFalse(StudyDates.isFuture(today));
        assertFalse(StudyDates.isFuture(yesterday));
        assertTrue(StudyDates.isFuture(tomorrow));
        assertFalse(StudyDates.isFuture(null));
        assertFalse(StudyDates.isFuture("2026-13-40"));
    }

    @Test
    public void monthStartKey_andValidation() {
        assertEquals("2026-02-01", StudyDates.monthStartKey(2026, 2));
        assertTrue(StudyDates.isValidKey("2024-02-29"));
        assertFalse(StudyDates.isValidKey("2025-02-29"));
        assertFalse(StudyDates.isValidKey("bad-date"));
    }
}
