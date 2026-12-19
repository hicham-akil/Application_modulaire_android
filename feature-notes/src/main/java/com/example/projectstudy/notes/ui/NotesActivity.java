package com.example.projectstudy.notes.ui;

import com.example.projectstudy.notes.R;
import com.example.projectstudy.notes.di.NotesComponentProvider;
import com.example.projectstudy.notes.viewmodel.NotesViewModel;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.ui.nav.BottomNavBinder;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import javax.inject.Inject;
import javax.inject.Provider;

public class NotesActivity extends AppCompatActivity {

    @Inject
    Provider<NotesViewModel> viewModelProvider;

    @Inject
    Navigator navigator;

    private NotesViewModel viewModel;
    private NotesAdapter adapter;
    private AlertDialog activeDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notes);

        View mainView = findViewById(R.id.main_notes_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_screen_padding) + systemBars.left,
                        getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_space_lg) + systemBars.top,
                        getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_screen_padding) + systemBars.right,
                        0
                );
                return insets;
            });
        }

        NotesComponentProvider provider = (NotesComponentProvider) getApplicationContext();
        provider.notesComponentFactory().create().inject(this);

        BottomNavBinder.bind(this, Destination.NOTES, navigator);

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

        EditText editSearchNote = findViewById(R.id.edit_search_note);
        EditText editNoteTitle = findViewById(R.id.edit_note_title);
        View buttonAdd = findViewById(R.id.button_add);
        View buttonShare = findViewById(R.id.button_share);
        RecyclerView recyclerNotes = findViewById(R.id.recycler_notes);
        View emptyState = findViewById(R.id.text_empty_notes);
        TextView textNotesSummary = findViewById(R.id.text_notes_summary);

        if (editSearchNote != null) {
            editSearchNote.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    viewModel.setQuery(s != null ? s.toString() : "");
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        adapter = new NotesAdapter(
                note -> showEditDialog(note),
                note -> {
                    viewModel.delete(note.getId());
                    if (mainView != null) {
                        Snackbar.make(mainView, R.string.snackbar_note_deleted, Snackbar.LENGTH_LONG)
                                .setAction(R.string.action_undo, v -> viewModel.undo())
                                .show();
                    }
                }
        );
        recyclerNotes.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerNotes.setAdapter(adapter);

        viewModel.getNotes().observe(this, notes -> {
            adapter.setNotes(notes);
            int count = notes != null ? notes.size() : 0;
            if (textNotesSummary != null) {
                textNotesSummary.setText(count == 1
                        ? getString(R.string.notes_summary_single, count)
                        : getString(R.string.notes_summary_plural, count));
            }
            if (count == 0) {
                if (emptyState != null) emptyState.setVisibility(View.VISIBLE);
                recyclerNotes.setVisibility(View.GONE);
            } else {
                if (emptyState != null) emptyState.setVisibility(View.GONE);
                recyclerNotes.setVisibility(View.VISIBLE);
            }
        });

        buttonAdd.setOnClickListener(v -> {
            String title = editNoteTitle.getText().toString();
            boolean success = viewModel.add(title);
            if (success) {
                editNoteTitle.setText("");
            } else {
                Toast.makeText(NotesActivity.this, R.string.error_invalid_title, Toast.LENGTH_SHORT).show();
            }
        });

        if (buttonShare != null) {
            buttonShare.setOnClickListener(v -> {
                String shareText = viewModel.buildShareText(getString(R.string.share_header));
                if (shareText == null) {
                    Toast.makeText(NotesActivity.this, R.string.share_empty, Toast.LENGTH_SHORT).show();
                } else {
                    Intent sendIntent = new Intent();
                    sendIntent.setAction(Intent.ACTION_SEND);
                    sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                    sendIntent.setType("text/plain");

                    Intent shareIntent = Intent.createChooser(sendIntent, getString(R.string.share_chooser_title));
                    startActivity(shareIntent);
                }
            });
        }
    }

    private void showEditDialog(Note note) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_note, null);
        TextInputEditText editText = dialogView.findViewById(R.id.edit_edit_note_title);
        editText.setText(note.getTitle());
        editText.setSelection(editText.getText().length());

        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_edit_title)
                .setView(dialogView)
                .setPositiveButton(R.string.dialog_save, (dialog, which) -> {
                    String newTitle = editText.getText().toString();
                    boolean success = viewModel.update(note.getId(), newTitle);
                    if (!success) {
                        Toast.makeText(NotesActivity.this, R.string.error_invalid_title, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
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

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.reload();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
