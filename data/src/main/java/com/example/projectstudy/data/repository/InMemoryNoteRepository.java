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
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(title);
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        Note note = new Note(nextId++, normalized);
        notes.add(note);
        return note;
    }

    @Override
    public void update(long id, String title) {
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(title);
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        for (int i = 0; i < notes.size(); i++) {
            Note note = notes.get(i);
            if (note.getId() == id) {
                notes.set(i, new Note(id, normalized));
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
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(note.getTitle());
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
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
        Note restored = new Note(targetId, normalized);
        notes.add(insertIndex, restored);
        if (targetId >= nextId) {
            nextId = targetId + 1;
        }
        return restored;
    }
}
