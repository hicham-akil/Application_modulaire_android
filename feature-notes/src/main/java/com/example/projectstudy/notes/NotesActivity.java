package com.example.projectstudy.notes;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectstudy.core.NoteRepository;

import javax.inject.Inject;

public class NotesActivity extends AppCompatActivity {

    @Inject
    NoteRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        NotesComponentProvider provider = (NotesComponentProvider) getApplicationContext();
        provider.notesComponentFactory().create().inject(this);

        Log.d("NotesActivity", "Repository: " + repository);
    }
}
