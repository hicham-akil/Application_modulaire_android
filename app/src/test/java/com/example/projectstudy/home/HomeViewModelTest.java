package com.example.projectstudy.home;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.repository.NoteRepository;
import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.repository.TaskRepository;

import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class HomeViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Test
    public void refreshPostsNoteCountAndPendingTaskCount() {
        NoteRepository noteRepo = new StubNoteRepository(3);
        TaskRepository taskRepo = new StubTaskRepository(5);
        HomeViewModel viewModel = new HomeViewModel(noteRepo, taskRepo, Runnable::run);

        viewModel.refresh();

        assertEquals(Integer.valueOf(3), viewModel.getNoteCount().getValue());
        assertEquals(Integer.valueOf(5), viewModel.getPendingTaskCount().getValue());
    }

    private static final class StubNoteRepository implements NoteRepository {
        private final int count;

        StubNoteRepository(int count) {
            this.count = count;
        }

        @Override public List<Note> getAll() { return Collections.emptyList(); }
        @Override public int count() { return count; }
        @Override public Note add(String title) { return null; }
        @Override public void update(long id, String title) {}
        @Override public void delete(long id) {}
        @Override public Note restore(Note note) { return null; }
    }

    private static final class StubTaskRepository implements TaskRepository {
        private final int pendingCount;

        StubTaskRepository(int pendingCount) {
            this.pendingCount = pendingCount;
        }

        @Override public List<Task> getAll() { return Collections.emptyList(); }
        @Override public int countPending() { return pendingCount; }
        @Override public Task add(String title) { return null; }
        @Override public void setDone(long id, boolean done) {}
        @Override public void delete(long id) {}
        @Override public Task restore(Task task) { return null; }
        @Override public int deleteCompleted() { return 0; }
    }
}
