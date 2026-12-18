package com.example.projectstudy.tasks;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.SettingsRepository;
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
    private final SettingsRepository settingsRepository;
    private final MutableLiveData<List<Task>> allTasksLiveData = new MutableLiveData<>();
    private final MutableLiveData<FilterMode> filterLiveData = new MutableLiveData<>(FilterMode.ALL);
    private final MediatorLiveData<List<Task>> filteredTasksLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<String> counterLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<Boolean> hasCompletedLiveData = new MediatorLiveData<>();

    private Task lastDeletedTask;

    @Inject
    public TasksViewModel(TaskRepository repository, SettingsRepository settingsRepository) {
        this.repository = repository;
        this.settingsRepository = settingsRepository;

        filteredTasksLiveData.addSource(allTasksLiveData, tasks -> updateFilteredTasks());
        filteredTasksLiveData.addSource(filterLiveData, filter -> updateFilteredTasks());

        counterLiveData.addSource(allTasksLiveData, tasks -> updateCounter());
        hasCompletedLiveData.addSource(allTasksLiveData, tasks -> updateHasCompleted());

        refresh();
    }

    public LiveData<List<Task>> getTasks() {
        return filteredTasksLiveData;
    }

    public LiveData<String> getCounter() {
        return counterLiveData;
    }

    public LiveData<Boolean> getHasCompleted() {
        return hasCompletedLiveData;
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

    public void reload() {
        refresh();
    }

    private void refresh() {
        allTasksLiveData.setValue(repository.getAll());
    }

    private void updateFilteredTasks() {
        List<Task> tasks = allTasksLiveData.getValue();
        FilterMode filter = filterLiveData.getValue();
        boolean hideDone = settingsRepository.isHideDoneTasks();
        if (tasks == null) {
            filteredTasksLiveData.setValue(Collections.emptyList());
            return;
        }
        List<Task> filtered = new ArrayList<>();
        if (filter == null || filter == FilterMode.ALL) {
            for (Task t : tasks) {
                if (!hideDone || !t.isDone()) {
                    filtered.add(t);
                }
            }
        } else {
            for (Task t : tasks) {
                if (filter == FilterMode.TODO && !t.isDone()) {
                    filtered.add(t);
                } else if (filter == FilterMode.DONE && t.isDone()) {
                    filtered.add(t);
                }
            }
        }
        filteredTasksLiveData.setValue(filtered);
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

    private void updateHasCompleted() {
        List<Task> tasks = allTasksLiveData.getValue();
        if (tasks == null) {
            hasCompletedLiveData.setValue(false);
            return;
        }
        boolean hasDone = false;
        for (Task t : tasks) {
            if (t.isDone()) {
                hasDone = true;
                break;
            }
        }
        hasCompletedLiveData.setValue(hasDone);
    }

    public int clearCompleted() {
        List<Task> tasks = repository.getAll();
        int count = 0;
        for (Task t : tasks) {
            if (t.isDone()) {
                repository.delete(t.getId());
                count++;
            }
        }
        refresh();
        return count;
    }
}
