package com.example.projectstudy.data;

import com.example.projectstudy.core.Note;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

public class InMemoryNoteRepositoryTest {

    private InMemoryNoteRepository repository;

    @Before
    public void setUp() {
        repository = new InMemoryNoteRepository();
    }

    @Test
    public void testAddNote() {
        Note note1 = repository.add("  First Note  ");
        assertNotNull(note1);
        assertEquals(1L, note1.getId());
        assertEquals("First Note", note1.getTitle());

        Note note2 = repository.add("Second Note");
        assertEquals(2L, note2.getId());
        assertEquals("Second Note", note2.getTitle());

        List<Note> allNotes = repository.getAll();
        assertEquals(2, allNotes.size());
        assertEquals(note1, allNotes.get(0));
        assertEquals(note2, allNotes.get(1));
    }

    @Test
    public void testUpdateNote() {
        Note note1 = repository.add("Note 1");
        Note note2 = repository.add("Note 2");

        repository.update(note1.getId(), "  Updated Note 1  ");
        List<Note> allNotes = repository.getAll();
        assertEquals(2, allNotes.size());
        assertEquals(note1.getId(), allNotes.get(0).getId());
        assertEquals("Updated Note 1", allNotes.get(0).getTitle());
        assertEquals(note2, allNotes.get(1));

        // Unknown ID does nothing
        repository.update(999L, "Valid Title");
        assertEquals(2, repository.getAll().size());
    }

    @Test
    public void testUpdateBlankTitleRejected() {
        Note note = repository.add("Note 1");
        assertThrows(IllegalArgumentException.class, () -> repository.update(note.getId(), null));
        assertThrows(IllegalArgumentException.class, () -> repository.update(note.getId(), ""));
        assertThrows(IllegalArgumentException.class, () -> repository.update(note.getId(), "   "));
    }

    @Test
    public void testDeleteNote() {
        Note note1 = repository.add("Note 1");
        Note note2 = repository.add("Note 2");

        repository.delete(note1.getId());

        List<Note> allNotes = repository.getAll();
        assertEquals(1, allNotes.size());
        assertEquals(note2, allNotes.get(0));

        // Deleting an unknown id does nothing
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
        repository.add("Note 1");

        List<Note> list1 = repository.getAll();
        assertEquals(1, list1.size());

        list1.clear();

        List<Note> list2 = repository.getAll();
        assertEquals(1, list2.size());
    }
}
