package com.example.projectstudy.timer.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.repository.StudyLogRepository;

import javax.inject.Inject;

public class TimerViewModel extends ViewModel {

    public enum TimerState {
        IDLE, RUNNING, PAUSED, FINISHED
    }

    public enum TimerMode {
        FOCUS, BREAK
    }

    public enum FinishEventType {
        NONE, FOCUS, BREAK
    }

    private final SettingsRepository settingsRepository;
    private final StudyLogRepository studyLogRepository;
    private final TimerTicker ticker;

    private final MutableLiveData<Integer> remainingSecondsLiveData = new MutableLiveData<>();
    private final MutableLiveData<TimerState> stateLiveData = new MutableLiveData<>(TimerState.IDLE);
    private final MutableLiveData<TimerMode> modeLiveData = new MutableLiveData<>(TimerMode.FOCUS);
    private final MutableLiveData<Integer> completedSessionsLiveData = new MutableLiveData<>(0);
    private final MutableLiveData<FinishEventType> finishEventLiveData = new MutableLiveData<>(FinishEventType.NONE);

    private long totalSeconds;
    private long remainingMillis;
    private int currentSessionMinutes;
    private long startSystemTime;
    private long startRemainingMillis;

    @Inject
    public TimerViewModel(SettingsRepository settingsRepository, StudyLogRepository studyLogRepository) {
        this(settingsRepository, studyLogRepository, new CountDownTimerTicker());
    }

    TimerViewModel(SettingsRepository settingsRepository, StudyLogRepository studyLogRepository, TimerTicker ticker) {
        this.settingsRepository = settingsRepository;
        this.studyLogRepository = studyLogRepository;
        this.ticker = ticker;
        resetDuration();
    }

    private void resetDuration() {
        modeLiveData.setValue(TimerMode.FOCUS);
        stateLiveData.setValue(TimerState.IDLE);
        int minutes = settingsRepository.getSessionMinutes();
        currentSessionMinutes = minutes;
        totalSeconds = minutes * 60L;
        remainingMillis = totalSeconds * 1000L;
        remainingSecondsLiveData.setValue((int) totalSeconds);
    }

    public LiveData<Integer> getRemainingSeconds() {
        return remainingSecondsLiveData;
    }

    public int getTotalSeconds() {
        return (int) totalSeconds;
    }

    public LiveData<TimerState> getState() {
        return stateLiveData;
    }

    public LiveData<TimerMode> getMode() {
        return modeLiveData;
    }

    public LiveData<Integer> getCompletedSessions() {
        return completedSessionsLiveData;
    }

    public LiveData<FinishEventType> getFinishEvent() {
        return finishEventLiveData;
    }

    public void clearFinishEvent() {
        finishEventLiveData.setValue(FinishEventType.NONE);
    }

    public boolean isSessionInProgress() {
        TimerMode mode = modeLiveData.getValue();
        TimerState state = stateLiveData.getValue();
        return mode == TimerMode.FOCUS
                && (state == TimerState.RUNNING || state == TimerState.PAUSED);
    }

    public void start() {
        TimerState currentState = stateLiveData.getValue();
        if (currentState == TimerState.RUNNING) {
            return;
        }

        if (currentState == TimerState.IDLE || currentState == TimerState.FINISHED) {
            TimerMode currentMode = modeLiveData.getValue();
            if (currentMode == TimerMode.BREAK) {
                int minutes = settingsRepository.getBreakMinutes();
                currentSessionMinutes = minutes;
                totalSeconds = minutes * 60L;
                remainingMillis = totalSeconds * 1000L;
            } else {
                int minutes = settingsRepository.getSessionMinutes();
                currentSessionMinutes = minutes;
                totalSeconds = minutes * 60L;
                remainingMillis = totalSeconds * 1000L;
            }
            remainingSecondsLiveData.setValue((int) totalSeconds);
        }

        stateLiveData.setValue(TimerState.RUNNING);
        startSystemTime = System.currentTimeMillis();
        startRemainingMillis = remainingMillis;

        ticker.cancel();

        ticker.start(remainingMillis, new TimerTicker.Listener() {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                int secs = (int) Math.ceil(millisUntilFinished / 1000.0);
                remainingSecondsLiveData.setValue(Math.max(0, secs));
            }

            @Override
            public void onFinish() {
                remainingMillis = 0;
                remainingSecondsLiveData.setValue(0);
                stateLiveData.setValue(TimerState.FINISHED);

                TimerMode modeAtFinish = modeLiveData.getValue();
                if (modeAtFinish == TimerMode.FOCUS) {
                    studyLogRepository.addSession(currentSessionMinutes);
                    Integer currentSessions = completedSessionsLiveData.getValue();
                    completedSessionsLiveData.setValue(currentSessions != null ? currentSessions + 1 : 1);
                    finishEventLiveData.setValue(FinishEventType.FOCUS);

                    // Switch to BREAK in IDLE state
                    modeLiveData.setValue(TimerMode.BREAK);
                    stateLiveData.setValue(TimerState.IDLE);
                    int breakMins = settingsRepository.getBreakMinutes();
                    totalSeconds = breakMins * 60L;
                    remainingMillis = totalSeconds * 1000L;
                    remainingSecondsLiveData.setValue((int) totalSeconds);

                } else { // BREAK finished
                    finishEventLiveData.setValue(FinishEventType.BREAK);

                    // Switch back to FOCUS in IDLE state
                    modeLiveData.setValue(TimerMode.FOCUS);
                    stateLiveData.setValue(TimerState.IDLE);
                    int focusMins = settingsRepository.getSessionMinutes();
                    totalSeconds = focusMins * 60L;
                    remainingMillis = totalSeconds * 1000L;
                    remainingSecondsLiveData.setValue((int) totalSeconds);
                }
            }
        });
    }

    public void pause() {
        if (stateLiveData.getValue() == TimerState.RUNNING) {
            long elapsed = System.currentTimeMillis() - startSystemTime;
            if (elapsed > 0 && elapsed < startRemainingMillis) {
                remainingMillis = startRemainingMillis - elapsed;
            }
            int secs = (int) Math.ceil(remainingMillis / 1000.0);
            remainingSecondsLiveData.setValue(Math.max(0, secs));
            ticker.cancel();
            stateLiveData.setValue(TimerState.PAUSED);
        }
    }

    public void reset() {
        ticker.cancel();
        resetDuration();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        ticker.cancel();
    }
}
