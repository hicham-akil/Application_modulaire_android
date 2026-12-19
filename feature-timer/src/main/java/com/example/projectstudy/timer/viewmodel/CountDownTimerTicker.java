package com.example.projectstudy.timer.viewmodel;

import android.os.CountDownTimer;

final class CountDownTimerTicker implements TimerTicker {
    private static final long TICK_INTERVAL_MS = 1000L;

    private CountDownTimer countDownTimer;

    @Override
    public void start(long durationMillis, Listener listener) {
        cancel();
        countDownTimer = new CountDownTimer(durationMillis, TICK_INTERVAL_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                listener.onTick(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                listener.onFinish();
            }
        }.start();
    }

    @Override
    public void cancel() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }
}
