package com.example.projectstudy.tasks;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.Task;
import com.example.projectstudy.core.TaskRepository;

import java.util.List;
import javax.inject.Inject;

public class TasksViewModel extends ViewModel {

    private final TaskRepository repository;
    private final MutableLiveData<List<Task>> tasksLiveData = new MutableLiveData<>();

    @Inject
    public TasksViewModel(TaskRepository repository) {
        this.repository = repository;
        refresh();
    }

    public LiveData<List<Task>> getTasks() {
        return tasksLiveData;
    }

    public boolean add(String title) {
        try {
            repository.add(title);
            refresh();
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public void toggle(Task task) {
        repository.setDone(task.getId(), !task.isDone());
        refresh();
    }

    public void delete(long id) {
        repository.delete(id);
        refresh();
    }

    private void refresh() {
        tasksLiveData.setValue(repository.getAll());
    }
}
