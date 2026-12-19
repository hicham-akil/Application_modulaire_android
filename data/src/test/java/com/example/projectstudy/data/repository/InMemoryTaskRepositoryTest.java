package com.example.projectstudy.data.repository;

import com.example.projectstudy.core.model.Task;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class InMemoryTaskRepositoryTest {

    private InMemoryTaskRepository repository;

    @Before
    public void setUp() {
        repository = new InMemoryTaskRepository();
    }

    @Test
    public void testAdd() {
        Task task1 = repository.add("  Task 1  ");
        assertNotNull(task1);
        assertEquals(1L, task1.getId());
        assertEquals("Task 1", task1.getTitle());
        assertFalse(task1.isDone());

        Task task2 = repository.add("Task 2");
        assertEquals(2L, task2.getId());

        List<Task> all = repository.getAll();
        assertEquals(2, all.size());
        assertEquals(task1, all.get(0));
        assertEquals(task2, all.get(1));
    }

    @Test
    public void testUpdate() {
        Task task = repository.add("Initial Task");
        assertTrue(repository.update(task.getId(), "Updated Task"));
        assertEquals("Updated Task", repository.getAll().get(0).getTitle());

        assertFalse(repository.update(task.getId(), "   "));
        assertFalse(repository.update(task.getId(), null));
        assertEquals("Updated Task", repository.getAll().get(0).getTitle());

        assertFalse(repository.update(999L, "New Title"));
    }

    @Test
    public void testSetDone() {
        Task task = repository.add("My Task");
        assertFalse(repository.getAll().get(0).isDone());

        repository.setDone(task.getId(), true);
        assertTrue(repository.getAll().get(0).isDone());

        repository.setDone(task.getId(), false);
        assertFalse(repository.getAll().get(0).isDone());

        // Unknown ID should do nothing
        repository.setDone(999L, true);
        assertEquals(1, repository.getAll().size());
    }

    @Test
    public void testDelete() {
        Task task1 = repository.add("Task 1");
        Task task2 = repository.add("Task 2");

        repository.delete(task1.getId());
        List<Task> all = repository.getAll();
        assertEquals(1, all.size());
        assertEquals(task2, all.get(0));

        // Unknown ID should do nothing
        repository.delete(999L);
        assertEquals(1, repository.getAll().size());
    }

    @Test
    public void testBlankTitleRejected() {
        assertThrows(IllegalArgumentException.class, () -> repository.add(null));
        assertThrows(IllegalArgumentException.class, () -> repository.add(""));
        assertThrows(IllegalArgumentException.class, () -> repository.add("   "));
    }

    @Test
    public void testCopySafety() {
        repository.add("Task 1");
        List<Task> list = repository.getAll();
        assertEquals(1, list.size());

        list.clear();
        assertEquals(1, repository.getAll().size());
    }

    @Test
    public void testCountPending() {
        assertEquals(0, repository.countPending());
        Task t1 = repository.add("Task 1");
        Task t2 = repository.add("Task 2");
        assertEquals(2, repository.countPending());

        repository.setDone(t1.getId(), true);
        assertEquals(1, repository.countPending());

        repository.setDone(t2.getId(), true);
        assertEquals(0, repository.countPending());
    }

    @Test
    public void testRestoreKeepsIdDoneOrderAndNextId() {
        Task t1 = repository.add("First");
        Task t2 = repository.add("Second");
        Task t3 = repository.add("Third");
        repository.setDone(t2.getId(), true);
        Task doneT2 = t2.withDone(true);

        repository.delete(doneT2.getId());
        assertEquals(2, repository.getAll().size());

        Task restored = repository.restore(doneT2);
        assertEquals(doneT2, restored);

        List<Task> all = repository.getAll();
        assertEquals(3, all.size());
        assertEquals(t1, all.get(0));
        assertEquals(doneT2, all.get(1));
        assertTrue(all.get(1).isDone());
        assertEquals(t3, all.get(2));

        // Duplicate id is ignored
        assertNull(repository.restore(new Task(t2.getId(), "Duplicate", false)));
        assertEquals("Second", repository.getAll().get(1).getTitle());

        // Restoring higher id advances nextId
        Task high = repository.restore(new Task(15L, "High", true));
        assertNotNull(high);
        Task next = repository.add("Next");
        assertEquals(16L, next.getId());
    }

    @Test
    public void testDeleteCompleted() {
        Task t1 = repository.add("Todo 1");
        Task t2 = repository.add("Done 1");
        Task t3 = repository.add("Done 2");
        repository.setDone(t2.getId(), true);
        repository.setDone(t3.getId(), true);

        int removed = repository.deleteCompleted();
        assertEquals(2, removed);

        List<Task> remaining = repository.getAll();
        assertEquals(1, remaining.size());
        assertEquals(t1, remaining.get(0));
        assertEquals(0, repository.deleteCompleted());
    }
}
