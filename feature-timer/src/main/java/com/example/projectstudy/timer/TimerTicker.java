package com.example.projectstudy.timer;

interface TimerTicker {
    interface Listener {
        void onTick(long millisUntilFinished);
        void onFinish();
    }

    void start(long durationMillis, Listener listener);
    void cancel();
}
