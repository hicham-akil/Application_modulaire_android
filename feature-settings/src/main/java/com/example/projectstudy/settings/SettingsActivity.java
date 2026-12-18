package com.example.projectstudy.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectstudy.core.NoteSort;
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

        RadioGroup radioGroupSort = findViewById(R.id.radio_group_sort);
        MaterialSwitch switchHideDone = findViewById(R.id.switch_hide_done);
        Slider sliderSessionMinutes = findViewById(R.id.slider_session_minutes);
        TextView textSessionDurationValue = findViewById(R.id.text_session_duration_value);

        // Initialize UI from viewModel
        NoteSort currentSort = viewModel.getNoteSort();
        if (currentSort == NoteSort.OLDEST) {
            radioGroupSort.check(R.id.radio_oldest);
        } else if (currentSort == NoteSort.ALPHABETICAL) {
            radioGroupSort.check(R.id.radio_alphabetical);
        } else {
            radioGroupSort.check(R.id.radio_newest);
        }

        switchHideDone.setChecked(viewModel.isHideDoneTasks());

        int currentMinutes = viewModel.getSessionMinutes();
        sliderSessionMinutes.setValue(currentMinutes);
        textSessionDurationValue.setText(getString(R.string.session_duration_value, currentMinutes));

        // Listeners for immediate saving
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
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
