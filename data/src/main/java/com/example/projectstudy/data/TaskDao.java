package com.example.projectstudy.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id ASC")
    List<TaskEntity> getAll();

    @Insert
    long insert(TaskEntity task);

    @Query("UPDATE tasks SET done = :done WHERE id = :id")
    void setDone(long id, boolean done);

    @Query("DELETE FROM tasks WHERE id = :id")
    void delete(long id);
}
