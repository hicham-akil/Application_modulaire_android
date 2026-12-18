package com.example.projectstudy.timer;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Provider;

public class TimerActivity extends AppCompatActivity {

    @Inject
    Provider<TimerViewModel> viewModelProvider;

    private TimerViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_timer);

        View mainView = findViewById(R.id.main_timer_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.timer_title);
        }

        TimerComponentProvider provider = (TimerComponentProvider) getApplicationContext();
        provider.timerComponentFactory().create().inject(this);

        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass.isAssignableFrom(TimerViewModel.class)) {
                    return (T) viewModelProvider.get();
                }
                throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
            }
        };

        viewModel = new ViewModelProvider(this, factory).get(TimerViewModel.class);

        TextView textTimerMode = findViewById(R.id.text_timer_mode);
        TextView textCountdown = findViewById(R.id.text_countdown);
        TextView textCompletedSessions = findViewById(R.id.text_completed_sessions);
        Button buttonStart = findViewById(R.id.button_start);
        Button buttonPause = findViewById(R.id.button_pause);
        Button buttonReset = findViewById(R.id.button_reset);

        buttonStart.setOnClickListener(v -> viewModel.start());
        buttonPause.setOnClickListener(v -> viewModel.pause());
        buttonReset.setOnClickListener(v -> viewModel.reset());

        viewModel.getMode().observe(this, mode -> {
            if (mode == TimerViewModel.TimerMode.BREAK) {
                if (textTimerMode != null) {
                    textTimerMode.setText(R.string.timer_mode_break);
                }
            } else {
                if (textTimerMode != null) {
                    textTimerMode.setText(R.string.timer_mode_focus);
                }
            }
        });

        viewModel.getRemainingSeconds().observe(this, totalSeconds -> {
            if (totalSeconds != null) {
                int minutes = totalSeconds / 60;
                int seconds = totalSeconds % 60;
                textCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }
        });

        viewModel.getState().observe(this, state -> {
            if (state == null) return;
            switch (state) {
                case IDLE:
                case PAUSED:
                case FINISHED:
                    buttonStart.setEnabled(true);
                    buttonPause.setEnabled(false);
                    buttonReset.setEnabled(true);
                    break;
                case RUNNING:
                    buttonStart.setEnabled(false);
                    buttonPause.setEnabled(true);
                    buttonReset.setEnabled(true);
                    break;
            }
        });

        viewModel.getCompletedSessions().observe(this, count -> {
            if (count != null) {
                textCompletedSessions.setText(getString(R.string.completed_sessions, count));
            }
        });

        viewModel.getFinishEvent().observe(this, eventType -> {
            if (eventType == null || eventType == TimerViewModel.FinishEventType.NONE) return;
            if (eventType == TimerViewModel.FinishEventType.FOCUS) {
                Toast.makeText(this, R.string.session_finished_toast, Toast.LENGTH_SHORT).show();
            } else if (eventType == TimerViewModel.FinishEventType.BREAK) {
                Toast.makeText(this, R.string.break_finished_toast, Toast.LENGTH_SHORT).show();
            }
            viewModel.clearFinishEvent();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
