package com.example.projectstudy.core.model;

import java.util.Objects;

public final class Note {
    private final long id;
    private final String title;

    public Note(long id, String title) {
        this.id = id;
        this.title = title;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return id == note.id && Objects.equals(title, note.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }
}
