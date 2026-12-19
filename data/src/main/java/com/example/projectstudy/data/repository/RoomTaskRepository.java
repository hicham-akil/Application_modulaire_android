package com.example.projectstudy.data.repository;

import com.example.projectstudy.data.local.db.AppDatabase;
import com.example.projectstudy.data.local.db.TaskEntity;

import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.repository.TaskRepository;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class RoomTaskRepository implements TaskRepository {

    private final AppDatabase database;

    @Inject
    public RoomTaskRepository(AppDatabase database) {
        this.database = database;
    }

    @Override
    public List<Task> getAll() {
        List<TaskEntity> entities = database.taskDao().getAll();
        List<Task> tasks = new ArrayList<>(entities.size());
        for (TaskEntity entity : entities) {
            tasks.add(new Task(entity.id, entity.title, entity.done));
        }
        return tasks;
    }

    @Override
    public int countPending() {
        return database.taskDao().countPending();
    }

    @Override
    public Task add(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = title.trim();
        TaskEntity entity = new TaskEntity(trimmedTitle, false);
        long id = database.taskDao().insert(entity);
        return new Task(id, trimmedTitle, false);
    }

    @Override
    public void setDone(long id, boolean done) {
        database.taskDao().setDone(id, done);
    }

    @Override
    public void delete(long id) {
        database.taskDao().delete(id);
    }

    @Override
    public Task restore(Task task) {
        if (task == null || task.getId() <= 0) {
            throw new IllegalArgumentException("Task and positive id are required");
        }
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = task.getTitle().trim();
        TaskEntity entity = new TaskEntity(trimmedTitle, task.isDone());
        entity.id = task.getId();
        long rowId = database.taskDao().insertIgnore(entity);
        return rowId == -1L ? null : new Task(rowId, trimmedTitle, task.isDone());
    }

    @Override
    public int deleteCompleted() {
        return database.taskDao().deleteCompleted();
    }
}
