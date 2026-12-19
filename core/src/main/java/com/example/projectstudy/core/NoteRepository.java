package com.example.projectstudy.core;

import java.util.List;

public interface NoteRepository {
    List<Note> getAll();
    int count();
    Note add(String title);
    void update(long id, String title);
    void delete(long id);
    Note restore(Note note);
}
