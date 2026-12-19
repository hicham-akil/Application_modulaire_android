package com.example.projectstudy.core.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GoalProgressTest {

    @Test
    public void percentRoundsAndClampsCorrectly() {
        assertEquals(0, GoalProgress.percent(0, 60));
        assertEquals(0, GoalProgress.percent(25, 0));
        assertEquals(0, GoalProgress.percent(-10, 60));
        assertEquals(42, GoalProgress.percent(25, 60));
        assertEquals(50, GoalProgress.percent(30, 60));
        assertEquals(100, GoalProgress.percent(60, 60));
        assertEquals(100, GoalProgress.percent(120, 60));
    }
}
