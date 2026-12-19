package com.example.projectstudy.stats.ui;

import com.example.projectstudy.stats.R;
import com.example.projectstudy.stats.di.StatsComponentProvider;
import com.example.projectstudy.stats.model.StatsSummary;
import com.example.projectstudy.stats.viewmodel.StatsViewModel;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.core.util.StudyDates;
import com.example.projectstudy.ui.nav.BottomNavBinder;
import com.example.projectstudy.ui.util.DayDetailBinder;
import com.example.projectstudy.ui.view.StudyCalendarView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Provider;

public class StatsActivity extends AppCompatActivity {

    @Inject
    Provider<StatsViewModel> viewModelProvider;

    @Inject
    Navigator navigator;

    private StatsViewModel viewModel;
    private StudyCalendarView calendarMonth;
    private View statsDayDetail;
    private String lastTodayKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stats);

        View mainView = findViewById(R.id.main_stats_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
                return insets;
            });
        }

        StatsComponentProvider provider = (StatsComponentProvider) getApplicationContext();
        provider.statsComponentFactory().create().inject(this);

        BottomNavBinder.bind(this, Destination.STATS, navigator);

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

        calendarMonth = findViewById(R.id.calendar_month);
        statsDayDetail = findViewById(R.id.stats_day_detail);
        lastTodayKey = StudyDates.todayKey();

        if (calendarMonth != null) {
            calendarMonth.setMode(StudyCalendarView.Mode.MONTH);
            calendarMonth.setMonth(viewModel.getDisplayedYear(), viewModel.getDisplayedMonth());
            calendarMonth.setSelectedDateKey(viewModel.getSelectedDateKey());
            calendarMonth.setOnDateSelectedListener(dateKey -> {
                viewModel.setSelectedDateKey(dateKey);
                updateSelectedDayDetail(dateKey);
            });
            calendarMonth.setOnMonthChangedListener((year, month) -> {
                viewModel.setDisplayedMonth(year, month);
                refreshMonthCalendar();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel == null) {
            return;
        }
        String todayKey = StudyDates.todayKey();
        if (lastTodayKey == null || !lastTodayKey.equals(todayKey)) {
            lastTodayKey = todayKey;
            viewModel.setSelectedDateKey(todayKey);
            viewModel.setDisplayedMonth(StudyDates.getYear(todayKey), StudyDates.getMonth(todayKey));
            if (calendarMonth != null) {
                calendarMonth.setMonth(viewModel.getDisplayedYear(), viewModel.getDisplayedMonth());
                calendarMonth.setSelectedDateKey(todayKey);
            }
        }
        refreshMonthCalendar();
        updateSelectedDayDetail(viewModel.getSelectedDateKey());
        StatsSummary summary = viewModel.loadSummary();
        renderSummary(summary);
    }

    private void refreshMonthCalendar() {
        if (calendarMonth == null || viewModel == null) {
            return;
        }
        List<DayStudy> monthDays = viewModel.loadMonth(
                viewModel.getDisplayedYear(),
                viewModel.getDisplayedMonth()
        );
        calendarMonth.setData(monthDays, viewModel.getDailyGoalMinutes());
    }

    private void updateSelectedDayDetail(String dateKey) {
        if (statsDayDetail == null || viewModel == null) {
            return;
        }
        DayStudy day = viewModel.loadDay(dateKey);
        DayDetailBinder.bind(statsDayDetail, day, viewModel.getDailyGoalMinutes());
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
            textTotalMinutes.setText(getString(R.string.stat_total_minutes_value, summary.getTotal7DaysMinutes()));
        }
        if (textTotalSessions != null) {
            textTotalSessions.setText(getString(R.string.stat_total_sessions_value, summary.getTotal7DaysSessions()));
        }
        if (textBestDay != null) {
            DayStudy best = summary.getBestDay();
            if (best != null && best.getMinutes() > 0) {
                textBestDay.setText(getString(R.string.best_day_value, formatShortDate(best.getDateKey()), best.getMinutes()));
            } else {
                textBestDay.setText(R.string.best_day_value_none);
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

        int maxBarHeightPx = getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_chart_bar_max_height);
        int minBarHeightPx = getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_chart_bar_min_height);
        int zeroBarHeightPx = getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_chart_bar_zero_height);
        int barWidthPx = getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_chart_bar_width);
        int labelMarginTopPx = getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_space_sm);
        float barCornerRadius = barWidthPx / 2f;

        int primaryColor = MaterialColors.getColor(container, androidx.appcompat.R.attr.colorPrimary);
        int primaryContainerColor = MaterialColors.getColor(container, com.google.android.material.R.attr.colorPrimaryContainer);
        int onSurfaceColor = MaterialColors.getColor(container, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariantColor = MaterialColors.getColor(container, com.google.android.material.R.attr.colorOnSurfaceVariant);

        String todayKey = StudyDates.todayKey();
        Locale locale = Locale.getDefault();
        SimpleDateFormat weekdayFormat = new SimpleDateFormat("EEE", locale);
        Typeface regularFont = ResourcesCompat.getFont(this, com.example.projectstudy.ui.R.font.plus_jakarta_sans_medium);
        Typeface boldFont = ResourcesCompat.getFont(this, com.example.projectstudy.ui.R.font.plus_jakarta_sans_bold);

        for (DayStudy day : last7Days) {
            boolean isToday = todayKey.equals(day.getDateKey());

            LinearLayout column = new LinearLayout(this);
            LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f);
            column.setLayoutParams(columnParams);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            int barHeightPx;
            if (day.getMinutes() > 0) {
                barHeightPx = Math.max(minBarHeightPx, (day.getMinutes() * maxBarHeightPx) / scaleMax);
            } else {
                barHeightPx = zeroBarHeightPx;
            }

            GradientDrawable barDrawable = new GradientDrawable();
            barDrawable.setShape(GradientDrawable.RECTANGLE);
            barDrawable.setCornerRadius(barCornerRadius);
            barDrawable.setColor(isToday ? primaryColor : primaryContainerColor);

            View bar = new View(this);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(barWidthPx, barHeightPx);
            barParams.setMargins(0, 0, 0, labelMarginTopPx);
            bar.setLayoutParams(barParams);
            bar.setBackground(barDrawable);

            TextView label = new TextView(this);
            Date date = StudyDates.toDate(day.getDateKey());
            String labelText = date != null ? weekdayFormat.format(date) : shortDateLabel(day.getDateKey());
            label.setText(labelText);
            label.setTextAppearance(com.example.projectstudy.ui.R.style.TextAppearance_StudyHub_Caption);
            label.setTextColor(isToday ? onSurfaceColor : onSurfaceVariantColor);
            if (isToday && boldFont != null) {
                label.setTypeface(boldFont);
            } else if (regularFont != null) {
                label.setTypeface(regularFont);
            }
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);

            column.addView(bar);
            column.addView(label);

            container.addView(column);
        }
    }

    private String formatShortDate(String dateKey) {
        Date date = StudyDates.toDate(dateKey);
        if (date == null) {
            return shortDateLabel(dateKey);
        }
        SimpleDateFormat fmt = new SimpleDateFormat("d MMM", Locale.getDefault());
        return fmt.format(date);
    }

    private String shortDateLabel(String dateKey) {
        if (dateKey != null && dateKey.length() >= 5) {
            return dateKey.substring(5);
        }
        return dateKey != null ? dateKey : "";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
