package com.example.projectstudy.data.repository;

import com.example.projectstudy.data.local.db.AppDatabase;
import com.example.projectstudy.data.local.db.NoteEntity;

import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.repository.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class RoomNoteRepository implements NoteRepository {

    private final AppDatabase database;

    @Inject
    public RoomNoteRepository(AppDatabase database) {
        this.database = database;
    }

    @Override
    public List<Note> getAll() {
        List<NoteEntity> entities = database.noteDao().getAll();
        List<Note> notes = new ArrayList<>(entities.size());
        for (NoteEntity entity : entities) {
            notes.add(new Note(entity.id, entity.title));
        }
        return notes;
    }

    @Override
    public int count() {
        return database.noteDao().count();
    }

    @Override
    public Note add(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = title.trim();
        NoteEntity entity = new NoteEntity(trimmedTitle);
        long id = database.noteDao().insert(entity);
        return new Note(id, trimmedTitle);
    }

    @Override
    public void update(long id, String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = title.trim();
        database.noteDao().updateTitle(id, trimmedTitle);
    }

    @Override
    public void delete(long id) {
        database.noteDao().delete(id);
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
        NoteEntity entity = new NoteEntity(trimmedTitle);
        entity.id = note.getId();
        long rowId = database.noteDao().insertIgnore(entity);
        return rowId == -1L ? null : new Note(rowId, trimmedTitle);
    }
}
