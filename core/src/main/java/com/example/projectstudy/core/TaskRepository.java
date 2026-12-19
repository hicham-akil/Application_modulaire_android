package com.example.projectstudy.core;

import java.util.List;

public interface TaskRepository {
    List<Task> getAll();
    int countPending();
    Task add(String title);
    void setDone(long id, boolean done);
    void delete(long id);
    Task restore(Task task);
    int deleteCompleted();
}
