package com.example.projectstudy.data;

import com.example.projectstudy.core.Note;
import com.example.projectstudy.core.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class InMemoryNoteRepository implements NoteRepository {
    private final List<Note> notes = new ArrayList<>();
    private long nextId = 1;

    @Inject
    public InMemoryNoteRepository() {
    }

    @Override
    public List<Note> getAll() {
        return new ArrayList<>(notes);
    }

    @Override
    public Note add(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = title.trim();
        Note note = new Note(nextId++, trimmedTitle);
        notes.add(note);
        return note;
    }

    @Override
    public void update(long id, String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = title.trim();
        for (int i = 0; i < notes.size(); i++) {
            Note note = notes.get(i);
            if (note.getId() == id) {
                notes.set(i, new Note(id, trimmedTitle));
                break;
            }
        }
    }

    @Override
    public void delete(long id) {
        notes.removeIf(note -> note.getId() == id);
    }
}
