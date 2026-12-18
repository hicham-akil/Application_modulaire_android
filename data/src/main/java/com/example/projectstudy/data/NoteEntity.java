package com.example.projectstudy.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class NoteEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;

    public NoteEntity() {
    }

    public NoteEntity(String title) {
        this.title = title;
    }
}
