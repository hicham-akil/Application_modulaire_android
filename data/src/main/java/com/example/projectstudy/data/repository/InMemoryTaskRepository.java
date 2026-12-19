package com.example.projectstudy.data.repository;

import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.repository.TaskRepository;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class InMemoryTaskRepository implements TaskRepository {
    private final List<Task> tasks = new ArrayList<>();
    private long nextId = 1;

    @Inject
    public InMemoryTaskRepository() {
    }

    @Override
    public List<Task> getAll() {
        return new ArrayList<>(tasks);
    }

    @Override
    public int countPending() {
        int pending = 0;
        for (Task task : tasks) {
            if (!task.isDone()) {
                pending++;
            }
        }
        return pending;
    }

    @Override
    public Task add(String title) {
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(title);
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        Task task = new Task(nextId++, normalized, false);
        tasks.add(task);
        return task;
    }

    @Override
    public boolean update(long id, String title) {
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(title);
        if (normalized == null) {
            return false;
        }
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.getId() == id) {
                tasks.set(i, new Task(id, normalized, task.isDone()));
                return true;
            }
        }
        return false;
    }

    @Override
    public void setDone(long id, boolean done) {
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.getId() == id) {
                tasks.set(i, task.withDone(done));
                break;
            }
        }
    }

    @Override
    public void delete(long id) {
        tasks.removeIf(task -> task.getId() == id);
    }

    @Override
    public Task restore(Task task) {
        if (task == null || task.getId() <= 0) {
            throw new IllegalArgumentException("Task and positive id are required");
        }
        String normalized = com.example.projectstudy.core.model.TitleRules.normalize(task.getTitle());
        if (normalized == null) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        long targetId = task.getId();
        int insertIndex = tasks.size();
        for (int i = 0; i < tasks.size(); i++) {
            long existingId = tasks.get(i).getId();
            if (existingId == targetId) {
                return null;
            }
            if (existingId > targetId) {
                insertIndex = i;
                break;
            }
        }
        Task restored = new Task(targetId, normalized, task.isDone());
        tasks.add(insertIndex, restored);
        if (targetId >= nextId) {
            nextId = targetId + 1;
        }
        return restored;
    }

    @Override
    public int deleteCompleted() {
        int removed = 0;
        for (int i = tasks.size() - 1; i >= 0; i--) {
            if (tasks.get(i).isDone()) {
                tasks.remove(i);
                removed++;
            }
        }
        return removed;
    }
}
