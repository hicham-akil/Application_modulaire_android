package com.example.projectstudy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectstudy.core.NoteRepository;
import com.example.projectstudy.core.Task;
import com.example.projectstudy.core.TaskRepository;
import com.example.projectstudy.notes.NotesActivity;
import com.example.projectstudy.settings.SettingsActivity;
import com.example.projectstudy.tasks.TasksActivity;
import com.example.projectstudy.timer.TimerActivity;

import java.util.List;
import javax.inject.Inject;

public class HomeActivity extends AppCompatActivity {

    @Inject
    NoteRepository noteRepository;

    @Inject
    TaskRepository taskRepository;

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
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        View buttonNotes = findViewById(R.id.button_notes);
        View buttonTasks = findViewById(R.id.button_tasks);
        View buttonSettings = findViewById(R.id.button_settings);
        View buttonTimer = findViewById(R.id.button_timer);

        if (buttonNotes != null) {
            buttonNotes.setOnClickListener(v -> {
                Intent intent = new Intent(this, NotesActivity.class);
                startActivity(intent);
            });
        }

        if (buttonTasks != null) {
            buttonTasks.setOnClickListener(v -> {
                Intent intent = new Intent(this, TasksActivity.class);
                startActivity(intent);
            });
        }

        if (buttonSettings != null) {
            buttonSettings.setOnClickListener(v -> {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
            });
        }

        if (buttonTimer != null) {
            buttonTimer.setOnClickListener(v -> {
                Intent intent = new Intent(this, TimerActivity.class);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCounts();
    }

    private void updateCounts() {
        if (noteRepository != null && taskRepository != null) {
            int noteCount = noteRepository.getAll().size();
            List<Task> tasks = taskRepository.getAll();
            int todoCount = 0;
            for (Task task : tasks) {
                if (!task.isDone()) {
                    todoCount++;
                }
            }

            TextView textNotesCount = findViewById(R.id.text_notes_count);
            TextView textTasksCount = findViewById(R.id.text_tasks_count);

            if (textNotesCount != null) {
                String notesText = noteCount == 1
                        ? getString(R.string.count_note_single, noteCount)
                        : getString(R.string.count_notes_plural, noteCount);
                textNotesCount.setText(notesText);
            }

            if (textTasksCount != null) {
                String tasksText = todoCount == 1
                        ? getString(R.string.count_task_single, todoCount)
                        : getString(R.string.count_tasks_plural, todoCount);
                textTasksCount.setText(tasksText);
            }
        }
    }
}
