package com.example.projectstudy.data.repository;

import com.example.projectstudy.data.local.db.AppDatabase;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.model.Task;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class RoomRepositoriesTest {

    private AppDatabase database;
    private RoomNoteRepository noteRepository;
    private RoomTaskRepository taskRepository;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        noteRepository = new RoomNoteRepository(database);
        taskRepository = new RoomTaskRepository(database);
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void noteRestoreKeepsIdAndOrderAndCounts() {
        assertEquals(0, noteRepository.count());

        Note n1 = noteRepository.add("Note 1");
        Note n2 = noteRepository.add("Note 2");
        Note n3 = noteRepository.add("Note 3");
        assertEquals(3, noteRepository.count());

        noteRepository.delete(n2.getId());
        assertEquals(2, noteRepository.count());

        Note restored = noteRepository.restore(n2);
        assertEquals(n2, restored);
        assertEquals(3, noteRepository.count());

        List<Note> all = noteRepository.getAll();
        assertEquals(n1, all.get(0));
        assertEquals(n2, all.get(1));
        assertEquals(n3, all.get(2));

        // Conflict is ignored
        assertNull(noteRepository.restore(new Note(n2.getId(), "Conflicting")));
        assertEquals("Note 2", noteRepository.getAll().get(1).getTitle());
    }

    @Test
    public void taskRestoreKeepsIdDoneAndOrder() {
        assertEquals(0, taskRepository.countPending());

        Task t1 = taskRepository.add("Task 1");
        Task t2 = taskRepository.add("Task 2");
        Task t3 = taskRepository.add("Task 3");
        taskRepository.setDone(t2.getId(), true);
        Task doneT2 = t2.withDone(true);

        assertEquals(2, taskRepository.countPending());

        taskRepository.delete(t2.getId());
        assertEquals(2, taskRepository.countPending());

        Task restored = taskRepository.restore(doneT2);
        assertEquals(doneT2, restored);

        List<Task> all = taskRepository.getAll();
        assertEquals(3, all.size());
        assertEquals(t1, all.get(0));
        assertEquals(doneT2, all.get(1));
        assertTrue(all.get(1).isDone());
        assertEquals(t3, all.get(2));
        assertEquals(2, taskRepository.countPending());

        // Conflict is ignored
        assertNull(taskRepository.restore(new Task(t2.getId(), "Conflicting", false)));
        assertEquals("Task 2", taskRepository.getAll().get(1).getTitle());
    }

    @Test
    public void taskDeleteCompletedReturnsDeletedCount() {
        Task t1 = taskRepository.add("Pending");
        Task t2 = taskRepository.add("Done 1");
        Task t3 = taskRepository.add("Done 2");
        taskRepository.setDone(t2.getId(), true);
        taskRepository.setDone(t3.getId(), true);

        assertEquals(1, taskRepository.countPending());
        int deleted = taskRepository.deleteCompleted();
        assertEquals(2, deleted);

        List<Task> remaining = taskRepository.getAll();
        assertEquals(1, remaining.size());
        assertEquals(t1, remaining.get(0));
        assertEquals(1, taskRepository.countPending());
        assertEquals(0, taskRepository.deleteCompleted());
    }

    @Test
    public void taskUpdateChangesTitleAndReturnsTrue() {
        Task t1 = taskRepository.add("Original Task");
        assertTrue(taskRepository.update(t1.getId(), "Updated Task"));

        List<Task> all = taskRepository.getAll();
        assertEquals(1, all.size());
        assertEquals("Updated Task", all.get(0).getTitle());
    }
}
