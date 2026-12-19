package com.example.projectstudy.data.local.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;

    public boolean done;

    public TaskEntity() {
    }

    public TaskEntity(String title, boolean done) {
        this.title = title;
        this.done = done;
    }
}
