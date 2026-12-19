package com.example.projectstudy.tasks.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.model.TitleRules;
import com.example.projectstudy.core.repository.SettingsRepository;
import com.example.projectstudy.core.repository.TaskRepository;
import com.example.projectstudy.core.scope.IoExecutor;
import com.example.projectstudy.tasks.R;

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

    public static final class TaskCounter {
        public final int done;
        public final int total;

        public TaskCounter(int done, int total) {
            this.done = done;
            this.total = total;
        }
    }

    private final TaskRepository repository;
    private final SettingsRepository settingsRepository;
    private final Executor ioExecutor;
    private final MutableLiveData<List<Task>> allTasksLiveData = new MutableLiveData<>();
    private final MutableLiveData<FilterMode> filterLiveData = new MutableLiveData<>(FilterMode.ALL);
    private final MediatorLiveData<List<Task>> filteredTasksLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<TaskCounter> counterLiveData = new MediatorLiveData<>();
    private final MediatorLiveData<Boolean> hasCompletedLiveData = new MediatorLiveData<>();
    private final MutableLiveData<Integer> clearedCompletedEventLiveData = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> errorEventLiveData = new MutableLiveData<>(0);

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

    public LiveData<TaskCounter> getCounter() {
        return counterLiveData;
    }

    public LiveData<Boolean> getHasCompleted() {
        return hasCompletedLiveData;
    }

    public LiveData<Integer> getClearedCompletedEvent() {
        return clearedCompletedEventLiveData;
    }

    public LiveData<Integer> getErrorEvent() {
        return errorEventLiveData;
    }

    public void clearErrorEvent() {
        errorEventLiveData.setValue(0);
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
        String normalized = TitleRules.normalize(title);
        if (normalized == null) {
            return false;
        }
        ioExecutor.execute(() -> {
            try {
                repository.add(normalized);
                refreshInternal();
            } catch (RuntimeException e) {
                refreshInternal();
                errorEventLiveData.postValue(R.string.error_generic);
            }
        });
        return true;
    }

    public boolean update(long id, String title) {
        String normalized = TitleRules.normalize(title);
        if (normalized == null || id <= 0) {
            return false;
        }
        ioExecutor.execute(() -> {
            try {
                repository.update(id, normalized);
                refreshInternal();
            } catch (RuntimeException e) {
                refreshInternal();
                errorEventLiveData.postValue(R.string.error_generic);
            }
        });
        return true;
    }

    public void toggle(Task task) {
        if (task == null || task.getId() <= 0) {
            return;
        }
        ioExecutor.execute(() -> {
            try {
                repository.setDone(task.getId(), !task.isDone());
                refreshInternal();
            } catch (RuntimeException e) {
                refreshInternal();
                errorEventLiveData.postValue(R.string.error_generic);
            }
        });
    }

    public void delete(long id) {
        if (id <= 0) {
            return;
        }
        ioExecutor.execute(() -> {
            try {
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
            } catch (RuntimeException e) {
                refreshInternal();
                errorEventLiveData.postValue(R.string.error_generic);
            }
        });
    }

    public void undo() {
        ioExecutor.execute(() -> {
            try {
                if (!deletedStack.isEmpty()) {
                    Task task = deletedStack.pop();
                    repository.restore(task);
                    refreshInternal();
                }
            } catch (RuntimeException e) {
                refreshInternal();
                errorEventLiveData.postValue(R.string.error_generic);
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
        try {
            hideDoneTasks = settingsRepository.isHideDoneTasks();
            allTasksLiveData.postValue(repository.getAll());
        } catch (RuntimeException e) {
            errorEventLiveData.postValue(R.string.error_generic);
        }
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
            counterLiveData.setValue(new TaskCounter(0, 0));
            return;
        }
        int total = tasks.size();
        int doneCount = 0;
        for (Task t : tasks) {
            if (t.isDone()) {
                doneCount++;
            }
        }
        counterLiveData.setValue(new TaskCounter(doneCount, total));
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
            try {
                int count = repository.deleteCompleted();
                clearedCompletedEventLiveData.postValue(count);
                refreshInternal();
            } catch (RuntimeException e) {
                refreshInternal();
                errorEventLiveData.postValue(R.string.error_generic);
            }
        });
    }
}
