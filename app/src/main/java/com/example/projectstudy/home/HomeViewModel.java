package com.example.projectstudy.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.projectstudy.core.scope.IoExecutor;
import com.example.projectstudy.core.repository.NoteRepository;
import com.example.projectstudy.core.repository.TaskRepository;

import java.util.concurrent.Executor;

import javax.inject.Inject;

public class HomeViewModel extends ViewModel {

    private final NoteRepository noteRepository;
    private final TaskRepository taskRepository;
    private final Executor ioExecutor;

    private final MutableLiveData<Integer> noteCountLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> pendingTaskCountLiveData = new MutableLiveData<>();

    @Inject
    public HomeViewModel(NoteRepository noteRepository,
                         TaskRepository taskRepository,
                         @IoExecutor Executor ioExecutor) {
        this.noteRepository = noteRepository;
        this.taskRepository = taskRepository;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<Integer> getNoteCount() {
        return noteCountLiveData;
    }

    public LiveData<Integer> getPendingTaskCount() {
        return pendingTaskCountLiveData;
    }

    public void refresh() {
        ioExecutor.execute(() -> {
            try {
                noteCountLiveData.postValue(noteRepository.count());
                pendingTaskCountLiveData.postValue(taskRepository.countPending());
            } catch (RuntimeException e) {
                // Background exception handled safely
            }
        });
    }
}
