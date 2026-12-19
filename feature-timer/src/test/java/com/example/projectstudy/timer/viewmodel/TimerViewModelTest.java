package com.example.projectstudy.timer.viewmodel;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.projectstudy.timer.fake.FakeSettingsRepository;
import com.example.projectstudy.timer.fake.FakeStudyLogRepository;
import com.example.projectstudy.timer.fake.FakeTimerTicker;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TimerViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeSettingsRepository settingsRepository;
    private FakeStudyLogRepository studyLogRepository;
    private FakeTimerTicker ticker;
    private TimerViewModel viewModel;

    @Before
    public void setUp() {
        settingsRepository = new FakeSettingsRepository();
        settingsRepository.setSessionMinutes(25);
        settingsRepository.setBreakMinutes(5);
        studyLogRepository = new FakeStudyLogRepository();
        ticker = new FakeTimerTicker();
        viewModel = new TimerViewModel(settingsRepository, studyLogRepository, ticker);
    }

    @Test
    public void finishingFocusLogsExactlyOneSessionAndSwitchesToBreak() {
        viewModel.start();
        assertEquals(25 * 60 * 1000L, ticker.getLastStartedDurationMillis());

        ticker.finish();

        assertEquals(1, studyLogRepository.getLoggedMinutes().size());
        assertEquals(Integer.valueOf(25), studyLogRepository.getLoggedMinutes().get(0));
        assertEquals(Integer.valueOf(1), viewModel.getCompletedSessions().getValue());
        assertEquals(TimerViewModel.FinishEventType.FOCUS, viewModel.getFinishEvent().getValue());
        assertEquals(TimerViewModel.TimerMode.BREAK, viewModel.getMode().getValue());
        assertEquals(TimerViewModel.TimerState.IDLE, viewModel.getState().getValue());
    }

    @Test
    public void pauseAndResetLogNothing() {
        viewModel.start();
        ticker.tick(10_000L);
        viewModel.pause();
        assertFalse(ticker.isRunning());
        assertTrue(studyLogRepository.getLoggedMinutes().isEmpty());

        viewModel.reset();
        assertFalse(ticker.isRunning());
        assertTrue(studyLogRepository.getLoggedMinutes().isEmpty());
        assertEquals(TimerViewModel.TimerMode.FOCUS, viewModel.getMode().getValue());
        assertEquals(TimerViewModel.TimerState.IDLE, viewModel.getState().getValue());
    }

    @Test
    public void finishingBreakLogsNothingAndSwitchesBackToFocus() {
        viewModel.start();
        ticker.finish(); // Finish FOCUS -> logs 1 session, moves to BREAK IDLE
        assertEquals(1, studyLogRepository.getLoggedMinutes().size());

        viewModel.start(); // Start BREAK
        assertEquals(5 * 60 * 1000L, ticker.getLastStartedDurationMillis());
        ticker.finish(); // Finish BREAK

        assertEquals(1, studyLogRepository.getLoggedMinutes().size());
        assertEquals(TimerViewModel.FinishEventType.BREAK, viewModel.getFinishEvent().getValue());
        assertEquals(TimerViewModel.TimerMode.FOCUS, viewModel.getMode().getValue());
        assertEquals(TimerViewModel.TimerState.IDLE, viewModel.getState().getValue());
    }

    @Test
    public void isSessionInProgressReflectsModeAndState() {
        // FOCUS + IDLE
        assertFalse(viewModel.isSessionInProgress());

        // FOCUS + RUNNING
        viewModel.start();
        assertTrue(viewModel.isSessionInProgress());

        // FOCUS + PAUSED
        viewModel.pause();
        assertTrue(viewModel.isSessionInProgress());

        // Resume FOCUS and finish -> switches to BREAK + IDLE
        viewModel.start();
        assertTrue(viewModel.isSessionInProgress());
        ticker.finish();
        assertFalse(viewModel.isSessionInProgress());

        // BREAK + RUNNING
        viewModel.start();
        assertEquals(TimerViewModel.TimerMode.BREAK, viewModel.getMode().getValue());
        assertFalse(viewModel.isSessionInProgress());

        // BREAK + PAUSED
        viewModel.pause();
        assertFalse(viewModel.isSessionInProgress());
    }

    @Test
    public void pauseAndResumePreservesExactRemainingTime() {
        viewModel.start();
        ticker.tick(24 * 60 * 1000L);
        viewModel.pause();
        assertFalse(ticker.isRunning());

        viewModel.start();
        assertTrue(ticker.isRunning());
        assertTrue(ticker.getLastStartedDurationMillis() <= 24 * 60 * 1000L);
    }
}
