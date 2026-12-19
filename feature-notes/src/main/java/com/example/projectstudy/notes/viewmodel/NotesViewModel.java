package com.example.projectstudy.notes.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.scope.IoExecutor;
import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.repository.NoteRepository;
import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.core.repository.SettingsRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import javax.inject.Inject;

public class NotesViewModel extends ViewModel {

    private static final int MAX_UNDO_STACK = 20;

    private final NoteRepository repository;
    private final SettingsRepository settingsRepository;
    private final Executor ioExecutor;
    private final MutableLiveData<List<Note>> allNotesLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> queryLiveData = new MutableLiveData<>("");
    private final MediatorLiveData<List<Note>> filteredNotesLiveData = new MediatorLiveData<>();

    // Accessed only on ioExecutor
    private final Deque<Note> deletedStack = new ArrayDeque<>();
    private volatile List<Note> cachedSortedNotes = Collections.emptyList();

    @Inject
    public NotesViewModel(NoteRepository repository,
                          SettingsRepository settingsRepository,
                          @IoExecutor Executor ioExecutor) {
        this.repository = repository;
        this.settingsRepository = settingsRepository;
        this.ioExecutor = ioExecutor;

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
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        String trimmed = title.trim();
        ioExecutor.execute(() -> {
            repository.add(trimmed);
            refreshInternal();
        });
        return true;
    }

    public boolean update(long id, String title) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        String trimmed = title.trim();
        ioExecutor.execute(() -> {
            repository.update(id, trimmed);
            refreshInternal();
        });
        return true;
    }

    public void delete(long id) {
        ioExecutor.execute(() -> {
            List<Note> currentNotes = repository.getAll();
            for (Note note : currentNotes) {
                if (note.getId() == id) {
                    if (deletedStack.size() >= MAX_UNDO_STACK) {
                        deletedStack.removeLast();
                    }
                    deletedStack.push(note);
                    break;
                }
            }
            repository.delete(id);
            refreshInternal();
        });
    }

    public void undo() {
        ioExecutor.execute(() -> {
            if (!deletedStack.isEmpty()) {
                Note note = deletedStack.pop();
                repository.restore(note);
                refreshInternal();
            }
        });
    }

    public void reload() {
        refresh();
    }

    public String buildShareText(String header) {
        List<Note> notes = cachedSortedNotes;
        if (notes == null || notes.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        if (header != null && !header.isEmpty()) {
            sb.append(header).append("\n");
        }
        for (int i = 0; i < notes.size(); i++) {
            Note note = notes.get(i);
            sb.append("- ").append(note.getTitle());
            if (i < notes.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private void refresh() {
        ioExecutor.execute(this::refreshInternal);
    }

    private void refreshInternal() {
        List<Note> notes = new ArrayList<>(repository.getAll());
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
        cachedSortedNotes = Collections.unmodifiableList(new ArrayList<>(notes));
        allNotesLiveData.postValue(notes);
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
            String lowerQuery = query.trim().toLowerCase(Locale.getDefault());
            List<Note> filtered = new ArrayList<>();
            for (Note note : notes) {
                if (note.getTitle() != null && note.getTitle().toLowerCase(Locale.getDefault()).contains(lowerQuery)) {
                    filtered.add(note);
                }
            }
            filteredNotesLiveData.setValue(filtered);
        }
    }
}
