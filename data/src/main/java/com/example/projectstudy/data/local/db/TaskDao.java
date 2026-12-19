package com.example.projectstudy.data.local.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id ASC")
    List<TaskEntity> getAll();

    @Query("SELECT COUNT(*) FROM tasks WHERE done = 0")
    int countPending();

    @Insert
    long insert(TaskEntity task);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertIgnore(TaskEntity task);

    @Query("UPDATE tasks SET done = :done WHERE id = :id")
    void setDone(long id, boolean done);

    @Query("UPDATE tasks SET title = :title WHERE id = :id")
    int updateTitle(long id, String title);

    @Query("DELETE FROM tasks WHERE id = :id")
    void delete(long id);

    @Query("DELETE FROM tasks WHERE done = 1")
    int deleteCompleted();
}
