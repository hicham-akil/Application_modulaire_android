package com.example.projectstudy.stats;

import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectstudy.core.DayStudy;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import javax.inject.Inject;
import javax.inject.Provider;

public class StatsActivity extends AppCompatActivity {

    @Inject
    Provider<StatsViewModel> viewModelProvider;

    private StatsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stats);

        View mainView = findViewById(R.id.main_stats_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.stats_title);
        }

        StatsComponentProvider provider = (StatsComponentProvider) getApplicationContext();
        provider.statsComponentFactory().create().inject(this);

        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass.isAssignableFrom(StatsViewModel.class)) {
                    return (T) viewModelProvider.get();
                }
                throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
            }
        };

        viewModel = new ViewModelProvider(this, factory).get(StatsViewModel.class);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            StatsSummary summary = viewModel.loadSummary();
            renderSummary(summary);
        }
    }

    private void renderSummary(StatsSummary summary) {
        TextView textEmptyState = findViewById(R.id.text_empty_state);
        View layoutStatsContent = findViewById(R.id.layout_stats_content);

        if (summary == null || (summary.getTodayMinutes() == 0 && summary.getTotal7DaysMinutes() == 0)) {
            if (textEmptyState != null) textEmptyState.setVisibility(View.VISIBLE);
            if (layoutStatsContent != null) layoutStatsContent.setVisibility(View.GONE);
            return;
        }

        if (textEmptyState != null) textEmptyState.setVisibility(View.GONE);
        if (layoutStatsContent != null) layoutStatsContent.setVisibility(View.VISIBLE);

        TextView textTodayProgress = findViewById(R.id.text_today_progress);
        LinearProgressIndicator progressToday = findViewById(R.id.progress_today);
        if (textTodayProgress != null) {
            textTodayProgress.setText(getString(R.string.today_progress_text, summary.getTodayMinutes(), summary.getDailyGoal()));
        }
        if (progressToday != null) {
            progressToday.setMax(100);
            progressToday.setProgress(summary.getGoalProgressPercent());
        }

        LinearLayout containerBarChart = findViewById(R.id.container_bar_chart);
        if (containerBarChart != null) {
            renderBarChart(containerBarChart, summary.getLast7Days());
        }

        TextView textTotalMinutes = findViewById(R.id.text_total_minutes);
        TextView textTotalSessions = findViewById(R.id.text_total_sessions);
        TextView textBestDay = findViewById(R.id.text_best_day);

        if (textTotalMinutes != null) {
            textTotalMinutes.setText(getString(R.string.total_minutes_text, summary.getTotal7DaysMinutes()));
        }
        if (textTotalSessions != null) {
            textTotalSessions.setText(getString(R.string.total_sessions_text, summary.getTotal7DaysSessions()));
        }
        if (textBestDay != null) {
            DayStudy best = summary.getBestDay();
            if (best != null && best.getMinutes() > 0) {
                textBestDay.setText(getString(R.string.best_day_text, best.getDateKey(), best.getMinutes()));
            } else {
                textBestDay.setText(R.string.best_day_none);
            }
        }
    }

    private void renderBarChart(LinearLayout container, List<DayStudy> last7Days) {
        container.removeAllViews();
        if (last7Days == null || last7Days.isEmpty()) {
            return;
        }

        int maxMinutes = 0;
        for (DayStudy d : last7Days) {
            if (d.getMinutes() > maxMinutes) {
                maxMinutes = d.getMinutes();
            }
        }
        int scaleMax = Math.max(1, maxMinutes);

        int maxBarHeightPx = dpToPx(90);
        int primaryColor = MaterialColors.getColor(container, androidx.appcompat.R.attr.colorPrimary);

        for (DayStudy day : last7Days) {
            LinearLayout column = new LinearLayout(this);
            LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f);
            column.setLayoutParams(columnParams);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            int barHeightPx;
            if (day.getMinutes() > 0) {
                barHeightPx = Math.max(dpToPx(6), (day.getMinutes() * maxBarHeightPx) / scaleMax);
            } else {
                barHeightPx = dpToPx(4);
            }

            View bar = new View(this);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    dpToPx(16), barHeightPx);
            barParams.setMargins(0, 0, 0, dpToPx(6));
            bar.setLayoutParams(barParams);
            bar.setBackgroundColor(primaryColor);

            TextView label = new TextView(this);
            label.setText(shortDateLabel(day.getDateKey()));
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);

            column.addView(bar);
            column.addView(label);

            container.addView(column);
        }
    }

    private String shortDateLabel(String dateKey) {
        if (dateKey != null && dateKey.length() >= 5) {
            return dateKey.substring(5); // "MM-dd"
        }
        return dateKey != null ? dateKey : "";
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
