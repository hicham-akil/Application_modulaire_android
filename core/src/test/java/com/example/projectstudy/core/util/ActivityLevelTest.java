package com.example.projectstudy.core.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ActivityLevelTest {

    @Test
    public void zeroOrNegativeGoal_returnsZero() {
        assertEquals(0, ActivityLevel.of(30, 0));
        assertEquals(0, ActivityLevel.of(30, -10));
    }

    @Test
    public void zeroOrNegativeMinutes_returnsZero() {
        assertEquals(0, ActivityLevel.of(0, 60));
        assertEquals(0, ActivityLevel.of(-5, 60));
    }

    @Test
    public void thresholds_returnExpectedLevels() {
        // Goal = 60: <15 -> 1, [15,30) -> 2, [30,60) -> 3, >=60 -> 4
        assertEquals(1, ActivityLevel.of(1, 60));
        assertEquals(1, ActivityLevel.of(14, 60));
        assertEquals(2, ActivityLevel.of(15, 60));
        assertEquals(2, ActivityLevel.of(29, 60));
        assertEquals(3, ActivityLevel.of(30, 60));
        assertEquals(3, ActivityLevel.of(59, 60));
        assertEquals(4, ActivityLevel.of(60, 60));
        assertEquals(4, ActivityLevel.of(150, 60));
    }
}
