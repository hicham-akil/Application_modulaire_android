package com.example.projectstudy.tasks;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.Task;
import com.example.projectstudy.core.TaskRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;

public class TasksViewModel extends ViewModel {

    public enum FilterMode {
        ALL, TODO, DONE
    }

    private final TaskRepository repository;
    private final MutableLiveData<List<Task>> allTasksLiveData = new MutableLiveData<>();
    private final MutableLiveData<FilterMode> filterLiveData = new MutableLiveData<>(FilterMode.ALL);
    private final MediatorLiveData<List<Task>> filteredTasksLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<String> counterLiveData = new MediatorLiveData<>();

    private Task lastDeletedTask;

    @Inject
    public TasksViewModel(TaskRepository repository) {
        this.repository = repository;

        filteredTasksLiveData.addSource(allTasksLiveData, tasks -> updateFilteredTasks());
        filteredTasksLiveData.addSource(filterLiveData, filter -> updateFilteredTasks());

        counterLiveData.addSource(allTasksLiveData, tasks -> updateCounter());

        refresh();
    }

    public LiveData<List<Task>> getTasks() {
        return filteredTasksLiveData;
    }

    public LiveData<String> getCounter() {
        return counterLiveData;
    }

    public void setFilter(FilterMode filterMode) {
        if (filterMode != null) {
            filterLiveData.setValue(filterMode);
        }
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
        List<Task> currentTasks = repository.getAll();
        lastDeletedTask = null;
        for (Task t : currentTasks) {
            if (t.getId() == id) {
                lastDeletedTask = t;
                break;
            }
        }
        repository.delete(id);
        refresh();
    }

    public void undo() {
        if (lastDeletedTask != null) {
            Task added = repository.add(lastDeletedTask.getTitle());
            if (lastDeletedTask.isDone()) {
                repository.setDone(added.getId(), true);
            }
            lastDeletedTask = null;
            refresh();
        }
    }

    private void refresh() {
        allTasksLiveData.setValue(repository.getAll());
    }

    private void updateFilteredTasks() {
        List<Task> tasks = allTasksLiveData.getValue();
        FilterMode filter = filterLiveData.getValue();
        if (tasks == null) {
            filteredTasksLiveData.setValue(Collections.emptyList());
            return;
        }
        if (filter == null || filter == FilterMode.ALL) {
            filteredTasksLiveData.setValue(tasks);
        } else {
            List<Task> filtered = new ArrayList<>();
            for (Task t : tasks) {
                if (filter == FilterMode.TODO && !t.isDone()) {
                    filtered.add(t);
                } else if (filter == FilterMode.DONE && t.isDone()) {
                    filtered.add(t);
                }
            }
            filteredTasksLiveData.setValue(filtered);
        }
    }

    private void updateCounter() {
        List<Task> tasks = allTasksLiveData.getValue();
        if (tasks == null || tasks.isEmpty()) {
            counterLiveData.setValue("0 / 0 terminées");
            return;
        }
        int total = tasks.size();
        int doneCount = 0;
        for (Task t : tasks) {
            if (t.isDone()) {
                doneCount++;
            }
        }
        counterLiveData.setValue(doneCount + " / " + total + " terminées");
    }
}
