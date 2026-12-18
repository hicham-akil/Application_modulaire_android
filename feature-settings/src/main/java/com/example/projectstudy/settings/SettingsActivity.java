package com.example.projectstudy.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectstudy.core.NoteSort;
import com.example.projectstudy.core.ThemeMode;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

import javax.inject.Inject;
import javax.inject.Provider;

public class SettingsActivity extends AppCompatActivity {

    @Inject
    Provider<SettingsViewModel> viewModelProvider;

    private SettingsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        View mainView = findViewById(R.id.main_settings_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings_title);
        }

        SettingsComponentProvider provider = (SettingsComponentProvider) getApplicationContext();
        provider.settingsComponentFactory().create().inject(this);

        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass.isAssignableFrom(SettingsViewModel.class)) {
                    return (T) viewModelProvider.get();
                }
                throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
            }
        };

        viewModel = new ViewModelProvider(this, factory).get(SettingsViewModel.class);

        RadioGroup radioGroupTheme = findViewById(R.id.radio_group_theme);
        RadioGroup radioGroupSort = findViewById(R.id.radio_group_sort);
        MaterialSwitch switchHideDone = findViewById(R.id.switch_hide_done);
        Slider sliderSessionMinutes = findViewById(R.id.slider_session_minutes);
        TextView textSessionDurationValue = findViewById(R.id.text_session_duration_value);
        Slider sliderDailyGoal = findViewById(R.id.slider_daily_goal);
        TextView textDailyGoalValue = findViewById(R.id.text_daily_goal_value);
        Slider sliderBreakMinutes = findViewById(R.id.slider_break_minutes);
        TextView textBreakDurationValue = findViewById(R.id.text_break_duration_value);

        // Initialize theme UI
        ThemeMode currentTheme = viewModel.getThemeMode();
        if (currentTheme == ThemeMode.LIGHT) {
            radioGroupTheme.check(R.id.radio_theme_light);
        } else if (currentTheme == ThemeMode.DARK) {
            radioGroupTheme.check(R.id.radio_theme_dark);
        } else {
            radioGroupTheme.check(R.id.radio_theme_system);
        }

        // Initialize sort UI
        NoteSort currentSort = viewModel.getNoteSort();
        if (currentSort == NoteSort.OLDEST) {
            radioGroupSort.check(R.id.radio_oldest);
        } else if (currentSort == NoteSort.ALPHABETICAL) {
            radioGroupSort.check(R.id.radio_alphabetical);
        } else {
            radioGroupSort.check(R.id.radio_newest);
        }

        switchHideDone.setChecked(viewModel.isHideDoneTasks());

        // Session slider
        int currentMinutes = viewModel.getSessionMinutes();
        float validSession = Math.max(1.0f, Math.min(120.0f, (float) currentMinutes));
        sliderSessionMinutes.setValue(validSession);
        textSessionDurationValue.setText(getString(R.string.session_duration_value, (int) validSession));

        // Daily goal slider (step 5)
        int goalMinutes = viewModel.getDailyGoalMinutes();
        float validGoal = Math.max(10.0f, Math.min(240.0f, Math.round(goalMinutes / 5.0f) * 5.0f));
        sliderDailyGoal.setValue(validGoal);
        textDailyGoalValue.setText(getString(R.string.daily_goal_value, (int) validGoal));

        // Break slider (step 1)
        int breakMinutes = viewModel.getBreakMinutes();
        float validBreak = Math.max(1.0f, Math.min(60.0f, (float) breakMinutes));
        sliderBreakMinutes.setValue(validBreak);
        textBreakDurationValue.setText(getString(R.string.break_duration_value, (int) validBreak));

        // Listeners for immediate saving
        radioGroupTheme.setOnCheckedChangeListener((group, checkedId) -> {
            ThemeMode mode;
            if (checkedId == R.id.radio_theme_light) {
                mode = ThemeMode.LIGHT;
            } else if (checkedId == R.id.radio_theme_dark) {
                mode = ThemeMode.DARK;
            } else {
                mode = ThemeMode.SYSTEM;
            }
            viewModel.setThemeMode(mode);
            applyThemeMode(mode);
        });

        radioGroupSort.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_oldest) {
                viewModel.setNoteSort(NoteSort.OLDEST);
            } else if (checkedId == R.id.radio_alphabetical) {
                viewModel.setNoteSort(NoteSort.ALPHABETICAL);
            } else {
                viewModel.setNoteSort(NoteSort.NEWEST);
            }
        });

        switchHideDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            viewModel.setHideDoneTasks(isChecked);
        });

        sliderSessionMinutes.addOnChangeListener((slider, value, fromUser) -> {
            int minutes = (int) value;
            viewModel.setSessionMinutes(minutes);
            textSessionDurationValue.setText(getString(R.string.session_duration_value, minutes));
        });

        sliderDailyGoal.addOnChangeListener((slider, value, fromUser) -> {
            int minutes = (int) value;
            viewModel.setDailyGoalMinutes(minutes);
            textDailyGoalValue.setText(getString(R.string.daily_goal_value, minutes));
        });

        sliderBreakMinutes.addOnChangeListener((slider, value, fromUser) -> {
            int minutes = (int) value;
            viewModel.setBreakMinutes(minutes);
            textBreakDurationValue.setText(getString(R.string.break_duration_value, minutes));
        });
    }

    private void applyThemeMode(ThemeMode mode) {
        if (mode == ThemeMode.LIGHT) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (mode == ThemeMode.DARK) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
