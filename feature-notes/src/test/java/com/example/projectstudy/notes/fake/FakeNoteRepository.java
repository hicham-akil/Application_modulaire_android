package com.example.projectstudy.notes.fake;

import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.repository.NoteRepository;

import java.util.ArrayList;
import java.util.List;

public class FakeNoteRepository implements NoteRepository {
    private final List<Note> notes = new ArrayList<>();
    private long nextId = 1;
    private int callCount = 0;
    private boolean shouldThrow = false;

    public void setShouldThrow(boolean shouldThrow) {
        this.shouldThrow = shouldThrow;
    }

    public int getCallCount() {
        return callCount;
    }

    public void resetCallCount() {
        callCount = 0;
    }

    @Override
    public List<Note> getAll() {
        callCount++;
        if (shouldThrow) {
            throw new RuntimeException("Database error");
        }
        return new ArrayList<>(notes);
    }

    @Override
    public int count() {
        callCount++;
        return notes.size();
    }

    @Override
    public Note add(String title) {
        callCount++;
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        Note note = new Note(nextId++, title.trim());
        notes.add(note);
        return note;
    }

    @Override
    public void update(long id, String title) {
        callCount++;
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId() == id) {
                notes.set(i, new Note(id, title.trim()));
                break;
            }
        }
    }

    @Override
    public void delete(long id) {
        callCount++;
        notes.removeIf(note -> note.getId() == id);
    }

    @Override
    public Note restore(Note note) {
        callCount++;
        int insertIndex = notes.size();
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId() == note.getId()) {
                return null;
            }
            if (notes.get(i).getId() > note.getId()) {
                insertIndex = i;
                break;
            }
        }
        Note restored = new Note(note.getId(), note.getTitle());
        notes.add(insertIndex, restored);
        if (note.getId() >= nextId) {
            nextId = note.getId() + 1;
        }
        return restored;
    }
}
