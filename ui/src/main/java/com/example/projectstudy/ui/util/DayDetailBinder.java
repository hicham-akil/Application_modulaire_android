package com.example.projectstudy.ui.util;

import com.example.projectstudy.ui.R;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.util.StudyDates;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DayDetailBinder {

    private DayDetailBinder() {
    }

    public static void bind(View root, DayStudy day, int dailyGoalMinutes) {
        if (root == null) {
            return;
        }
        Context context = root.getContext();
        TextView dateView = root.findViewById(R.id.ui_day_detail_date);
        TextView subtitleView = root.findViewById(R.id.ui_day_detail_subtitle);
        TextView minutesView = root.findViewById(R.id.ui_day_detail_minutes);
        LinearProgressIndicator progressView = root.findViewById(R.id.ui_day_detail_progress);

        String dateKey = day != null ? day.getDateKey() : StudyDates.todayKey();
        int minutes = day != null ? day.getMinutes() : 0;
        int sessions = day != null ? day.getSessions() : 0;
        int goal = Math.max(0, dailyGoalMinutes);

        if (dateView != null) {
            dateView.setText(formatLongDate(dateKey));
        }
        if (subtitleView != null) {
            if (minutes <= 0 && sessions <= 0) {
                subtitleView.setText(R.string.ui_day_detail_empty);
            } else if (sessions == 1) {
                subtitleView.setText(context.getString(R.string.ui_day_detail_session_single, sessions));
            } else {
                subtitleView.setText(context.getString(R.string.ui_day_detail_sessions_plural, sessions));
            }
        }
        if (minutesView != null) {
            minutesView.setText(context.getString(R.string.ui_day_detail_minutes, minutes, goal));
        }
        if (progressView != null) {
            progressView.setMax(100);
            int percent = com.example.projectstudy.core.util.GoalProgress.percent(minutes, goal);
            progressView.setProgress(percent);
        }
    }

    public static String formatLongDate(String dateKey) {
        Date date = StudyDates.toDate(dateKey);
        if (date == null) {
            return dateKey != null ? dateKey : "";
        }
        Locale locale = Locale.getDefault();
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d MMMM yyyy", locale);
        String formatted = sdf.format(date);
        if (formatted.isEmpty()) {
            return formatted;
        }
        return formatted.substring(0, 1).toUpperCase(locale) + formatted.substring(1);
    }
}
