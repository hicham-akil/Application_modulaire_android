package com.example.projectstudy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectstudy.notes.NotesActivity;
import com.example.projectstudy.tasks.TasksActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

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
    }
}
