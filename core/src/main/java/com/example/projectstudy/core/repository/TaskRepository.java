package com.example.projectstudy.core.repository;

import com.example.projectstudy.core.model.Task;

import java.util.List;

public interface TaskRepository {
    List<Task> getAll();
    int countPending();
    Task add(String title);
    boolean update(long id, String title);
    void setDone(long id, boolean done);
    void delete(long id);
    Task restore(Task task);
    int deleteCompleted();
}
