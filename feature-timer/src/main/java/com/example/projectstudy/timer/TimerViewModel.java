package com.example.projectstudy.timer;

import android.os.CountDownTimer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.SettingsRepository;

import javax.inject.Inject;

public class TimerViewModel extends ViewModel {

    public enum TimerState {
        IDLE, RUNNING, PAUSED, FINISHED
    }

    private final SettingsRepository settingsRepository;

    private final MutableLiveData<Integer> remainingSecondsLiveData = new MutableLiveData<>();
    private final MutableLiveData<TimerState> stateLiveData = new MutableLiveData<>(TimerState.IDLE);
    private final MutableLiveData<Integer> completedSessionsLiveData = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> finishEventLiveData = new MutableLiveData<>();

    private CountDownTimer countDownTimer;
    private long totalSeconds;
    private long remainingMillis;

    @Inject
    public TimerViewModel(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
        resetDuration();
    }

    private void resetDuration() {
        int minutes = settingsRepository.getSessionMinutes();
        totalSeconds = minutes * 60L;
        remainingMillis = totalSeconds * 1000L;
        remainingSecondsLiveData.setValue((int) totalSeconds);
        stateLiveData.setValue(TimerState.IDLE);
    }

    public LiveData<Integer> getRemainingSeconds() {
        return remainingSecondsLiveData;
    }

    public LiveData<TimerState> getState() {
        return stateLiveData;
    }

    public LiveData<Integer> getCompletedSessions() {
        return completedSessionsLiveData;
    }

    public LiveData<Boolean> getFinishEvent() {
        return finishEventLiveData;
    }

    public void clearFinishEvent() {
        finishEventLiveData.setValue(false);
    }

    public void start() {
        TimerState currentState = stateLiveData.getValue();
        if (currentState == TimerState.RUNNING) {
            return;
        }

        if (currentState == TimerState.IDLE || currentState == TimerState.FINISHED) {
            int minutes = settingsRepository.getSessionMinutes();
            totalSeconds = minutes * 60L;
            remainingMillis = totalSeconds * 1000L;
        }

        stateLiveData.setValue(TimerState.RUNNING);

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(remainingMillis, 1000) {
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
                Integer currentSessions = completedSessionsLiveData.getValue();
                completedSessionsLiveData.setValue(currentSessions != null ? currentSessions + 1 : 1);
                finishEventLiveData.setValue(true);
            }
        }.start();
    }

    public void pause() {
        if (stateLiveData.getValue() == TimerState.RUNNING) {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            stateLiveData.setValue(TimerState.PAUSED);
        }
    }

    public void reset() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        resetDuration();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
