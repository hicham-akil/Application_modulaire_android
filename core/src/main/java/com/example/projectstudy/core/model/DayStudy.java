package com.example.projectstudy.core.model;

import java.util.Objects;

public final class DayStudy {
    private final String dateKey;
    private final int minutes;
    private final int sessions;

    public DayStudy(String dateKey, int minutes, int sessions) {
        this.dateKey = dateKey;
        this.minutes = minutes;
        this.sessions = sessions;
    }

    public String getDateKey() {
        return dateKey;
    }

    public int getMinutes() {
        return minutes;
    }

    public int getSessions() {
        return sessions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DayStudy dayStudy = (DayStudy) o;
        return minutes == dayStudy.minutes &&
                sessions == dayStudy.sessions &&
                Objects.equals(dateKey, dayStudy.dateKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dateKey, minutes, sessions);
    }
}
