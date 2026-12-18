package com.example.projectstudy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectstudy.notes.NotesActivity;
import com.example.projectstudy.tasks.TasksActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button buttonNotes = findViewById(R.id.button_notes);
        Button buttonTasks = findViewById(R.id.button_tasks);

        buttonNotes.setOnClickListener(v -> {
            Intent intent = new Intent(this, NotesActivity.class);
            startActivity(intent);
        });

        buttonTasks.setOnClickListener(v -> {
            Intent intent = new Intent(this, TasksActivity.class);
            startActivity(intent);
        });
    }
}
