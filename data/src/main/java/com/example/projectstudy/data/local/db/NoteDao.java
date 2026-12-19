package com.example.projectstudy.data.local.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id ASC")
    List<NoteEntity> getAll();

    @Query("SELECT COUNT(*) FROM notes")
    int count();

    @Insert
    long insert(NoteEntity note);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertIgnore(NoteEntity note);

    @Query("UPDATE notes SET title = :title WHERE id = :id")
    void updateTitle(long id, String title);

    @Query("DELETE FROM notes WHERE id = :id")
    void delete(long id);
}
