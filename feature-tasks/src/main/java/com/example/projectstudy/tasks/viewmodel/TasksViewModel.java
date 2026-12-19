package com.example.projectstudy.tasks.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.scope.IoExecutor;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.repository.TaskRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Executor;
import javax.inject.Inject;

public class TasksViewModel extends ViewModel {

    private static final int MAX_UNDO_STACK = 20;

    public enum FilterMode {
        ALL, TODO, DONE
    }

    private final TaskRepository repository;
    private final SettingsRepository settingsRepository;
    private final Executor ioExecutor;
    private final MutableLiveData<List<Task>> allTasksLiveData = new MutableLiveData<>();
    private final MutableLiveData<FilterMode> filterLiveData = new MutableLiveData<>(FilterMode.ALL);
    private final MediatorLiveData<List<Task>> filteredTasksLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<String> counterLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<Boolean> hasCompletedLiveData = new MediatorLiveData<>();
    private final MutableLiveData<Integer> clearedCompletedEventLiveData = new MutableLiveData<>(0);

    // Accessed only on ioExecutor
    private final Deque<Task> deletedStack = new ArrayDeque<>();
    private volatile boolean hideDoneTasks;

    @Inject
    public TasksViewModel(TaskRepository repository,
                          SettingsRepository settingsRepository,
                          @IoExecutor Executor ioExecutor) {
        this.repository = repository;
        this.settingsRepository = settingsRepository;
        this.ioExecutor = ioExecutor;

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

    public LiveData<Integer> getClearedCompletedEvent() {
        return clearedCompletedEventLiveData;
    }

    public void clearCompletedEvent() {
        clearedCompletedEventLiveData.setValue(0);
    }

    public void setFilter(FilterMode filterMode) {
        if (filterMode != null) {
            filterLiveData.setValue(filterMode);
        }
    }

    public boolean add(String title) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        String trimmed = title.trim();
        ioExecutor.execute(() -> {
            repository.add(trimmed);
            refreshInternal();
        });
        return true;
    }

    public void toggle(Task task) {
        ioExecutor.execute(() -> {
            repository.setDone(task.getId(), !task.isDone());
            refreshInternal();
        });
    }

    public void delete(long id) {
        ioExecutor.execute(() -> {
            List<Task> currentTasks = repository.getAll();
            for (Task t : currentTasks) {
                if (t.getId() == id) {
                    if (deletedStack.size() >= MAX_UNDO_STACK) {
                        deletedStack.removeLast();
                    }
                    deletedStack.push(t);
                    break;
                }
            }
            repository.delete(id);
            refreshInternal();
        });
    }

    public void undo() {
        ioExecutor.execute(() -> {
            if (!deletedStack.isEmpty()) {
                Task task = deletedStack.pop();
                repository.restore(task);
                refreshInternal();
            }
        });
    }

    public void reload() {
        refresh();
    }

    private void refresh() {
        ioExecutor.execute(this::refreshInternal);
    }

    private void refreshInternal() {
        hideDoneTasks = settingsRepository.isHideDoneTasks();
        allTasksLiveData.postValue(repository.getAll());
    }

    private void updateFilteredTasks() {
        List<Task> tasks = allTasksLiveData.getValue();
        FilterMode filter = filterLiveData.getValue();
        boolean hideDone = hideDoneTasks;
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

    public void clearCompleted() {
        ioExecutor.execute(() -> {
            int count = repository.deleteCompleted();
            clearedCompletedEventLiveData.postValue(count);
            refreshInternal();
        });
    }
}
