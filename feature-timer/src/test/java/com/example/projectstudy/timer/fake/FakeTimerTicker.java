package com.example.projectstudy.timer.fake;

import com.example.projectstudy.timer.viewmodel.TimerTicker;

public class FakeTimerTicker implements TimerTicker {
    private Listener currentListener;
    private long lastStartedDurationMillis;
    private boolean running;

    @Override
    public void start(long durationMillis, Listener listener) {
        this.lastStartedDurationMillis = durationMillis;
        this.currentListener = listener;
        this.running = true;
    }

    @Override
    public void cancel() {
        this.running = false;
        this.currentListener = null;
    }

    public boolean isRunning() {
        return running;
    }

    public long getLastStartedDurationMillis() {
        return lastStartedDurationMillis;
    }

    public void tick(long millisUntilFinished) {
        if (running && currentListener != null) {
            currentListener.onTick(millisUntilFinished);
        }
    }

    public void finish() {
        if (running && currentListener != null) {
            Listener listener = currentListener;
            running = false;
            currentListener = null;
            listener.onFinish();
        }
    }
}
