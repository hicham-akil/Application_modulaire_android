package com.example.projectstudy.tasks.fake;

import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.repository.TaskRepository;

import java.util.ArrayList;
import java.util.List;

public class FakeTaskRepository implements TaskRepository {
    private final List<Task> tasks = new ArrayList<>();
    private long nextId = 1;
    private int callCount = 0;

    public int getCallCount() {
        return callCount;
    }

    public void resetCallCount() {
        callCount = 0;
    }

    @Override
    public List<Task> getAll() {
        callCount++;
        return new ArrayList<>(tasks);
    }

    @Override
    public int countPending() {
        callCount++;
        int count = 0;
        for (Task task : tasks) {
            if (!task.isDone()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public Task add(String title) {
        callCount++;
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        Task task = new Task(nextId++, title.trim(), false);
        tasks.add(task);
        return task;
    }

    @Override
    public void setDone(long id, boolean done) {
        callCount++;
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                tasks.set(i, tasks.get(i).withDone(done));
                break;
            }
        }
    }

    @Override
    public void delete(long id) {
        callCount++;
        tasks.removeIf(task -> task.getId() == id);
    }

    @Override
    public Task restore(Task task) {
        callCount++;
        int insertIndex = tasks.size();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == task.getId()) {
                return null;
            }
            if (tasks.get(i).getId() > task.getId()) {
                insertIndex = i;
                break;
            }
        }
        Task restored = new Task(task.getId(), task.getTitle(), task.isDone());
        tasks.add(insertIndex, restored);
        if (task.getId() >= nextId) {
            nextId = task.getId() + 1;
        }
        return restored;
    }

    @Override
    public int deleteCompleted() {
        callCount++;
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
