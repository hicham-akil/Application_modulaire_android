package com.example.projectstudy.timer.viewmodel;

public interface TimerTicker {
    interface Listener {
        void onTick(long millisUntilFinished);
        void onFinish();
    }

    void start(long durationMillis, Listener listener);
    void cancel();
}
