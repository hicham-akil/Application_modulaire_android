package com.example.projectstudy.timer;

class FakeTimerTicker implements TimerTicker {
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

    boolean isRunning() {
        return running;
    }

    long getLastStartedDurationMillis() {
        return lastStartedDurationMillis;
    }

    void tick(long millisUntilFinished) {
        if (running && currentListener != null) {
            currentListener.onTick(millisUntilFinished);
        }
    }

    void finish() {
        if (running && currentListener != null) {
            Listener listener = currentListener;
            running = false;
            currentListener = null;
            listener.onFinish();
        }
    }
}
