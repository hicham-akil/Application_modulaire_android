package com.example.projectstudy.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id ASC")
    List<NoteEntity> getAll();

    @Insert
    long insert(NoteEntity note);

    @Query("DELETE FROM notes WHERE id = :id")
    void delete(long id);
}
