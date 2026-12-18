package com.example.projectstudy.notes;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import javax.inject.Inject;
import javax.inject.Provider;

public class NotesActivity extends AppCompatActivity {

    @Inject
    Provider<NotesViewModel> viewModelProvider;

    private NotesViewModel viewModel;
    private NotesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notes);

        View mainView = findViewById(R.id.main_notes_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.notes_title);
        }

        NotesComponentProvider provider = (NotesComponentProvider) getApplicationContext();
        provider.notesComponentFactory().create().inject(this);

        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass.isAssignableFrom(NotesViewModel.class)) {
                    return (T) viewModelProvider.get();
                }
                throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
            }
        };

        viewModel = new ViewModelProvider(this, factory).get(NotesViewModel.class);

        EditText editNoteTitle = findViewById(R.id.edit_note_title);
        Button buttonAdd = findViewById(R.id.button_add);
        RecyclerView recyclerNotes = findViewById(R.id.recycler_notes);

        adapter = new NotesAdapter(note -> viewModel.delete(note.getId()));
        recyclerNotes.setLayoutManager(new LinearLayoutManager(this));
        recyclerNotes.setAdapter(adapter);

        viewModel.getNotes().observe(this, notes -> adapter.setNotes(notes));

        buttonAdd.setOnClickListener(v -> {
            String title = editNoteTitle.getText().toString();
            boolean success = viewModel.add(title);
            if (success) {
                editNoteTitle.setText("");
            } else {
                Toast.makeText(NotesActivity.this, R.string.error_invalid_title, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
