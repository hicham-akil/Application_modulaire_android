package com.example.projectstudy.data;

import com.example.projectstudy.core.Task;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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
}
