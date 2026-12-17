package com.example.projectstudy.data;

import com.example.projectstudy.core.Task;
import com.example.projectstudy.core.TaskRepository;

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
    public Task add(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        String trimmedTitle = title.trim();
        Task task = new Task(nextId++, trimmedTitle, false);
        tasks.add(task);
        return task;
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
}
