package com.example.projectstudy.home;

import com.example.projectstudy.R;
import com.example.projectstudy.StudyHubApp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.util.StudyDates;
import com.example.projectstudy.core.repository.StudyLogRepository;
import com.example.projectstudy.ui.nav.BottomNavBinder;
import com.example.projectstudy.ui.util.DayDetailBinder;
import com.example.projectstudy.ui.view.StudyCalendarView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Provider;

public class HomeActivity extends AppCompatActivity {

    @Inject
    Provider<HomeViewModel> viewModelProvider;

    @Inject
    StudyLogRepository studyLogRepository;

    @Inject
    SettingsRepository settingsRepository;

    @Inject
    Navigator navigator;

    private HomeViewModel viewModel;
    private StudyCalendarView calendarWeek;
    private View weekDayDetail;
    private String lastTodayKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ((StudyHubApp) getApplication()).getAppComponent().inject(this);

        View mainView = findViewById(R.id.main_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
                return insets;
            });
        }

        BottomNavBinder.bind(this, Destination.HOME, navigator);

        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass.isAssignableFrom(HomeViewModel.class)) {
                    return (T) viewModelProvider.get();
                }
                throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
            }
        };

        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        TextView textNotesCount = findViewById(R.id.text_notes_count);
        TextView textTasksCount = findViewById(R.id.text_tasks_count);

        viewModel.getNoteCount().observe(this, noteCount -> {
            if (textNotesCount != null && noteCount != null) {
                String notesText = noteCount == 1
                        ? getString(R.string.count_note_single, noteCount)
                        : getString(R.string.count_notes_plural, noteCount);
                textNotesCount.setText(notesText);
            }
        });

        viewModel.getPendingTaskCount().observe(this, todoCount -> {
            if (textTasksCount != null && todoCount != null) {
                String tasksText = todoCount == 1
                        ? getString(R.string.count_task_single, todoCount)
                        : getString(R.string.count_tasks_plural, todoCount);
                textTasksCount.setText(tasksText);
            }
        });

        calendarWeek = findViewById(R.id.calendar_week);
        weekDayDetail = findViewById(R.id.week_day_detail);
        lastTodayKey = StudyDates.todayKey();
        if (calendarWeek != null) {
            calendarWeek.setMode(StudyCalendarView.Mode.WEEK);
            calendarWeek.setOnDateSelectedListener(this::updateDayDetail);
        }

        View buttonNotes = findViewById(R.id.button_notes);
        View buttonTasks = findViewById(R.id.button_tasks);
        View buttonSettings = findViewById(R.id.button_settings);
        View buttonTimer = findViewById(R.id.button_timer);
        View buttonStats = findViewById(R.id.button_stats);
        View linkSeeAllStats = findViewById(R.id.link_see_all_stats);

        if (buttonNotes != null) {
            buttonNotes.setOnClickListener(v -> navigator.navigate(Destination.NOTES));
        }
        if (buttonTasks != null) {
            buttonTasks.setOnClickListener(v -> navigator.navigate(Destination.TASKS));
        }
        if (buttonSettings != null) {
            buttonSettings.setOnClickListener(v -> navigator.navigate(Destination.SETTINGS));
        }
        if (buttonTimer != null) {
            buttonTimer.setOnClickListener(v -> navigator.navigate(Destination.TIMER));
        }
        if (buttonStats != null) {
            buttonStats.setOnClickListener(v -> navigator.navigate(Destination.STATS));
        }
        if (linkSeeAllStats != null) {
            linkSeeAllStats.setOnClickListener(v -> navigator.navigate(Destination.STATS));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refresh();
        }
        updateStudyProgress();
        updatePromoDuration();
        updateWeekCalendar();
    }

    private void updateStudyProgress() {
        if (studyLogRepository != null && settingsRepository != null) {
            int minutes = studyLogRepository.getToday().getMinutes();
            int goal = settingsRepository.getDailyGoalMinutes();
            TextView textTodayStudy = findViewById(R.id.text_today_study);
            LinearProgressIndicator progressTodayStudy = findViewById(R.id.progress_today_study);

            if (textTodayStudy != null) {
                textTodayStudy.setText(getString(R.string.text_today_study_format, minutes, goal));
            }
            if (progressTodayStudy != null) {
                progressTodayStudy.setMax(100);
                int progress = goal > 0 ? (minutes * 100) / goal : 0;
                if (progress > 100) {
                    progress = 100;
                }
                progressTodayStudy.setProgress(progress);
            }
        }
    }

    private void updatePromoDuration() {
        TextView textPromoDuration = findViewById(R.id.text_promo_duration);
        if (textPromoDuration != null && settingsRepository != null) {
            textPromoDuration.setText(getString(R.string.home_promo_duration, settingsRepository.getSessionMinutes()));
        }
    }

    private void updateWeekCalendar() {
        if (studyLogRepository == null || settingsRepository == null || calendarWeek == null) {
            return;
        }
        String todayKey = StudyDates.todayKey();
        if (lastTodayKey == null || !lastTodayKey.equals(todayKey)) {
            lastTodayKey = todayKey;
            calendarWeek.setSelectedDateKey(todayKey);
        }
        String weekStart = StudyDates.weekStartKey(todayKey, Locale.getDefault());
        List<DayStudy> weekDays = studyLogRepository.getRange(weekStart, 7);
        int goal = settingsRepository.getDailyGoalMinutes();
        calendarWeek.setData(weekDays, goal);
        updateDayDetail(calendarWeek.getSelectedDateKey());
    }

    private void updateDayDetail(String dateKey) {
        if (studyLogRepository == null || settingsRepository == null || weekDayDetail == null) {
            return;
        }
        DayStudy day = studyLogRepository.getDay(dateKey);
        DayDetailBinder.bind(weekDayDetail, day, settingsRepository.getDailyGoalMinutes());
    }
}
