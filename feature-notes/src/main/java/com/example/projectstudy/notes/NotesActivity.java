package com.example.projectstudy.notes;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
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
        setContentView(R.layout.activity_notes);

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
}
