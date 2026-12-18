package com.example.projectstudy.notes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.Note;
import com.example.projectstudy.core.NoteRepository;
import com.example.projectstudy.core.NoteSort;
import com.example.projectstudy.core.SettingsRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;

public class NotesViewModel extends ViewModel {

    private final NoteRepository repository;
    private final SettingsRepository settingsRepository;
    private final MutableLiveData<List<Note>> allNotesLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> queryLiveData = new MutableLiveData<>("");
    private final MediatorLiveData<List<Note>> filteredNotesLiveData = new MediatorLiveData<>();

    private Note lastDeletedNote;

    @Inject
    public NotesViewModel(NoteRepository repository, SettingsRepository settingsRepository) {
        this.repository = repository;
        this.settingsRepository = settingsRepository;

        filteredNotesLiveData.addSource(allNotesLiveData, notes -> updateFilteredNotes());
        filteredNotesLiveData.addSource(queryLiveData, query -> updateFilteredNotes());

        refresh();
    }

    public LiveData<List<Note>> getNotes() {
        return filteredNotesLiveData;
    }

    public void setQuery(String query) {
        queryLiveData.setValue(query);
    }

    public boolean add(String title) {
        try {
            repository.add(title);
            refresh();
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public void delete(long id) {
        List<Note> currentNotes = repository.getAll();
        lastDeletedNote = null;
        for (Note note : currentNotes) {
            if (note.getId() == id) {
                lastDeletedNote = note;
                break;
            }
        }
        repository.delete(id);
        refresh();
    }

    public void undo() {
        if (lastDeletedNote != null) {
            repository.add(lastDeletedNote.getTitle());
            lastDeletedNote = null;
            refresh();
        }
    }

    public void reload() {
        refresh();
    }

    private void refresh() {
        List<Note> notes = repository.getAll();
        NoteSort sort = settingsRepository.getNoteSort();
        if (sort == NoteSort.OLDEST) {
            notes.sort((a, b) -> Long.compare(a.getId(), b.getId()));
        } else if (sort == NoteSort.ALPHABETICAL) {
            notes.sort((a, b) -> {
                String titleA = a.getTitle() != null ? a.getTitle() : "";
                String titleB = b.getTitle() != null ? b.getTitle() : "";
                return titleA.compareToIgnoreCase(titleB);
            });
        } else {
            notes.sort((a, b) -> Long.compare(b.getId(), a.getId()));
        }
        allNotesLiveData.setValue(notes);
    }

    private void updateFilteredNotes() {
        List<Note> notes = allNotesLiveData.getValue();
        String query = queryLiveData.getValue();
        if (notes == null) {
            filteredNotesLiveData.setValue(Collections.emptyList());
            return;
        }
        if (query == null || query.trim().isEmpty()) {
            filteredNotesLiveData.setValue(notes);
        } else {
            String lowerQuery = query.trim().toLowerCase();
            List<Note> filtered = new ArrayList<>();
            for (Note note : notes) {
                if (note.getTitle() != null && note.getTitle().toLowerCase().contains(lowerQuery)) {
                    filtered.add(note);
                }
            }
            filteredNotesLiveData.setValue(filtered);
        }
    }
}
