package com.example.projectstudy.core;

import java.util.List;

public interface NoteRepository {
    List<Note> getAll();
    Note add(String title);
    void delete(long id);
}
