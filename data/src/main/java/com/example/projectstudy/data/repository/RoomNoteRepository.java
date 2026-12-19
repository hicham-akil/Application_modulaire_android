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
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(title);
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        NoteEntity entity = new NoteEntity(normalized);
        long id = database.noteDao().insert(entity);
        return new Note(id, normalized);
    }

    @Override
    public void update(long id, String title) {
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(title);
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        database.noteDao().updateTitle(id, normalized);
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
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(note.getTitle());
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        NoteEntity entity = new NoteEntity(normalized);
        entity.id = note.getId();
        long rowId = database.noteDao().insertIgnore(entity);
        return rowId == -1L ? null : new Note(rowId, normalized);
    }
}
