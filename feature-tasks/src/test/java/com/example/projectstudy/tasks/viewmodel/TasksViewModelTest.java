package com.example.projectstudy.tasks.viewmodel;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.tasks.fake.FakeSettingsRepository;
import com.example.projectstudy.tasks.fake.FakeTaskRepository;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TasksViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeTaskRepository fakeTaskRepository;
    private FakeSettingsRepository fakeSettingsRepository;
    private TasksViewModel viewModel;

    @Before
    public void setUp() {
        fakeTaskRepository = new FakeTaskRepository();
        fakeSettingsRepository = new FakeSettingsRepository();
        viewModel = new TasksViewModel(fakeTaskRepository, fakeSettingsRepository, Runnable::run);
        viewModel.getTasks().observeForever(tasks -> {});
        viewModel.getCounter().observeForever(counter -> {});
    }

    @Test
    public void undoRestoresOriginalIdDoneFlagAndPosition() {
        assertTrue(viewModel.add("First"));
        assertTrue(viewModel.add("Second"));
        assertTrue(viewModel.add("Third"));

        Task second = viewModel.getTasks().getValue().get(1);
        viewModel.toggle(second);
        Task doneSecond = viewModel.getTasks().getValue().get(1);
        assertTrue(doneSecond.isDone());

        viewModel.delete(doneSecond.getId());
        assertEquals(2, viewModel.getTasks().getValue().size());

        viewModel.undo();
        List<Task> restored = viewModel.getTasks().getValue();
        assertEquals(3, restored.size());
        assertEquals(doneSecond, restored.get(1));
        assertTrue(restored.get(1).isDone());
    }

    @Test
    public void updateModifiesTitleAndReturnsTrue() {
        assertTrue(viewModel.add("Initial"));
        long id = viewModel.getTasks().getValue().get(0).getId();

        assertTrue(viewModel.update(id, "Updated Task"));
        assertEquals("Updated Task", viewModel.getTasks().getValue().get(0).getTitle());

        assertFalse(viewModel.update(id, "  "));
        assertFalse(viewModel.update(id, null));
        assertFalse(viewModel.update(-1L, "Valid"));
    }

    @Test
    public void titleLongerThan200IsRejected() {
        StringBuilder sb201 = new StringBuilder();
        for (int i = 0; i < 201; i++) {
            sb201.append("a");
        }
        assertFalse(viewModel.add(sb201.toString()));
    }

    @Test
    public void twoDeletesThenTwoUndosRestoreBoth() {
        viewModel.add("Task 1");
        viewModel.add("Task 2");
        viewModel.add("Task 3");

        List<Task> initial = viewModel.getTasks().getValue();
        Task first = initial.get(0);
        Task second = initial.get(1);

        viewModel.delete(first.getId());
        viewModel.delete(second.getId());
        assertEquals(1, viewModel.getTasks().getValue().size());

        viewModel.undo();
        viewModel.undo();

        List<Task> restored = viewModel.getTasks().getValue();
        assertEquals(3, restored.size());
        assertEquals(first, restored.get(0));
        assertEquals(second, restored.get(1));
    }

    @Test
    public void blankTitleReturnsFalseAndNeverCallsRepository() {
        fakeTaskRepository.resetCallCount();

        assertFalse(viewModel.add(null));
        assertFalse(viewModel.add(""));
        assertFalse(viewModel.add("   "));

        assertEquals(0, fakeTaskRepository.getCallCount());
    }

    @Test
    public void counterExposesDoneAndTotalCount() {
        viewModel.add("Task 1");
        viewModel.add("Task 2");
        viewModel.toggle(viewModel.getTasks().getValue().get(0));

        TasksViewModel.TaskCounter counter = viewModel.getCounter().getValue();
        assertNotNull(counter);
        assertEquals(1, counter.done);
        assertEquals(2, counter.total);
    }

    @Test
    public void repositoryExceptionPostsErrorEventWithoutCrashing() {
        fakeTaskRepository.setShouldThrow(true);
        viewModel.add("New Task");
        assertEquals(Integer.valueOf(com.example.projectstudy.tasks.R.string.error_generic), viewModel.getErrorEvent().getValue());
    }

    @Test
    public void clearCompletedEmitsCountEventAndRemovesOnlyDoneTasks() {
        viewModel.add("Todo");
        viewModel.add("Done 1");
        viewModel.add("Done 2");

        List<Task> all = viewModel.getTasks().getValue();
        viewModel.toggle(all.get(1));
        viewModel.toggle(all.get(2));

        viewModel.clearCompleted();

        assertEquals(Integer.valueOf(2), viewModel.getClearedCompletedEvent().getValue());
        List<Task> remaining = viewModel.getTasks().getValue();
        assertEquals(1, remaining.size());
        assertEquals("Todo", remaining.get(0).getTitle());

        viewModel.clearCompletedEvent();
        assertEquals(Integer.valueOf(0), viewModel.getClearedCompletedEvent().getValue());
    }
}
