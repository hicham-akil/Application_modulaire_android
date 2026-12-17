package com.example.projectstudy.notes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.Note;
import com.example.projectstudy.core.NoteRepository;

import java.util.List;
import javax.inject.Inject;

public class NotesViewModel extends ViewModel {

    private final NoteRepository repository;
    private final MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();

    @Inject
    public NotesViewModel(NoteRepository repository) {
        this.repository = repository;
        refresh();
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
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
        repository.delete(id);
        refresh();
    }

    private void refresh() {
        notesLiveData.setValue(repository.getAll());
    }
}
