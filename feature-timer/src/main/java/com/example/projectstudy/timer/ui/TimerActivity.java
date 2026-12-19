package com.example.projectstudy.timer.ui;

import com.example.projectstudy.timer.R;
import com.example.projectstudy.timer.di.TimerComponentProvider;
import com.example.projectstudy.timer.viewmodel.TimerViewModel;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.ui.nav.BottomNavBinder;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Provider;

public class TimerActivity extends AppCompatActivity {

    @Inject
    Provider<TimerViewModel> viewModelProvider;

    @Inject
    Navigator navigator;

    private TimerViewModel viewModel;
    private CircularProgressIndicator progressTimer;
    private AlertDialog activeDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_timer);

        View mainView = findViewById(R.id.main_timer_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
                return insets;
            });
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

        BottomNavBinder.bind(this, Destination.TIMER, navigator, target -> {
            if (viewModel != null && viewModel.isSessionInProgress()) {
                showExitConfirmation(() -> {
                    viewModel.reset();
                    navigator.navigate(target);
                });
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleExitAttempt();
            }
        });

        TextView textTimerMode = findViewById(R.id.text_timer_mode);
        TextView textCountdown = findViewById(R.id.text_countdown);
        TextView textCompletedSessions = findViewById(R.id.text_completed_sessions);
        progressTimer = findViewById(R.id.progress_timer);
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
                    textTimerMode.setBackgroundResource(com.example.projectstudy.ui.R.drawable.ui_bg_amber_pill);
                    textTimerMode.setTextColor(MaterialColors.getColor(textTimerMode, com.example.projectstudy.ui.R.attr.uiOnAmber));
                }
                if (progressTimer != null) {
                    progressTimer.setIndicatorColor(MaterialColors.getColor(progressTimer, com.example.projectstudy.ui.R.attr.uiAmber));
                }
            } else {
                if (textTimerMode != null) {
                    textTimerMode.setText(R.string.timer_mode_focus);
                    textTimerMode.setBackgroundResource(com.example.projectstudy.ui.R.drawable.ui_bg_pill_primary_container);
                    textTimerMode.setTextColor(MaterialColors.getColor(textTimerMode, com.google.android.material.R.attr.colorOnPrimaryContainer));
                }
                if (progressTimer != null) {
                    progressTimer.setIndicatorColor(MaterialColors.getColor(progressTimer, androidx.appcompat.R.attr.colorPrimary));
                }
            }
        });

        viewModel.getRemainingSeconds().observe(this, totalSeconds -> {
            if (totalSeconds != null) {
                int minutes = totalSeconds / 60;
                int seconds = totalSeconds % 60;
                textCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }
            updateTimerProgress();
        });

        viewModel.getState().observe(this, state -> {
            if (state == null) {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                updateTimerProgress();
                return;
            }
            if (state == TimerViewModel.TimerState.RUNNING) {
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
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
            updateTimerProgress();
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

    private void updateTimerProgress() {
        if (progressTimer == null || viewModel == null) {
            return;
        }
        TimerViewModel.TimerState state = viewModel.getState().getValue();
        if (state == null || state == TimerViewModel.TimerState.IDLE) {
            progressTimer.setProgress(0);
            return;
        }
        int total = viewModel.getTotalSeconds();
        Integer remaining = viewModel.getRemainingSeconds().getValue();
        if (total <= 0 || remaining == null) {
            progressTimer.setProgress(0);
            return;
        }
        int elapsed = Math.max(0, total - remaining);
        int progress = Math.min(1000, Math.round((elapsed * 1000f) / total));
        progressTimer.setProgress(progress);
    }

    private void showExitConfirmation(Runnable onConfirm) {
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_quit_session_title)
                .setMessage(R.string.dialog_quit_session_message)
                .setPositiveButton(R.string.dialog_quit_confirm, (dialog, which) -> onConfirm.run())
                .setNegativeButton(R.string.dialog_quit_cancel, null)
                .create();
        activeDialog.show();
    }

    @Override
    protected void onDestroy() {
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = null;
        super.onDestroy();
    }

    private void handleExitAttempt() {
        if (viewModel != null && viewModel.isSessionInProgress()) {
            showExitConfirmation(() -> {
                viewModel.reset();
                finish();
            });
        } else {
            finish();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        handleExitAttempt();
        return true;
    }
}
