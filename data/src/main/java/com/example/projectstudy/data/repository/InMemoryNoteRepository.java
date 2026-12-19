package com.example.projectstudy.data.repository;

import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.repository.NoteRepository;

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
    public int count() {
        return notes.size();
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

    @Override
    public Note restore(Note note) {
        if (note == null || note.getId() <= 0) {
            throw new IllegalArgumentException("Note and positive id are required");
        }
        if (note.getTitle() == null || note.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = note.getTitle().trim();
        long targetId = note.getId();
        int insertIndex = notes.size();
        for (int i = 0; i < notes.size(); i++) {
            long existingId = notes.get(i).getId();
            if (existingId == targetId) {
                return null;
            }
            if (existingId > targetId) {
                insertIndex = i;
                break;
            }
        }
        Note restored = new Note(targetId, trimmedTitle);
        notes.add(insertIndex, restored);
        if (targetId >= nextId) {
            nextId = targetId + 1;
        }
        return restored;
    }
}
