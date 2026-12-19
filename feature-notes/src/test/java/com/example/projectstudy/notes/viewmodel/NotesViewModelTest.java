package com.example.projectstudy.notes.viewmodel;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import com.example.projectstudy.core.model.Note;
import com.example.projectstudy.core.model.NoteSort;
import com.example.projectstudy.notes.fake.FakeNoteRepository;
import com.example.projectstudy.notes.fake.FakeSettingsRepository;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class NotesViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeNoteRepository fakeNoteRepository;
    private FakeSettingsRepository fakeSettingsRepository;
    private NotesViewModel viewModel;

    @Before
    public void setUp() {
        fakeNoteRepository = new FakeNoteRepository();
        fakeSettingsRepository = new FakeSettingsRepository();
        fakeSettingsRepository.setNoteSort(NoteSort.OLDEST);
        viewModel = new NotesViewModel(fakeNoteRepository, fakeSettingsRepository, Runnable::run);
        // Attach a no-op observer so MediatorLiveData stays active
        Observer<List<Note>> observer = notes -> {};
        viewModel.getNotes().observeForever(observer);
    }

    @Test
    public void undoRestoresOriginalIdAndPosition() {
        assertTrue(viewModel.add("First"));
        assertTrue(viewModel.add("Second"));
        assertTrue(viewModel.add("Third"));

        List<Note> initial = viewModel.getNotes().getValue();
        Note second = initial.get(1);

        viewModel.delete(second.getId());
        assertEquals(2, viewModel.getNotes().getValue().size());

        viewModel.undo();
        List<Note> afterUndo = viewModel.getNotes().getValue();
        assertEquals(3, afterUndo.size());
        assertEquals(second, afterUndo.get(1));
    }

    @Test
    public void twoDeletesThenTwoUndosRestoreBoth() {
        viewModel.add("Note 1");
        viewModel.add("Note 2");
        viewModel.add("Note 3");

        List<Note> initial = viewModel.getNotes().getValue();
        Note first = initial.get(0);
        Note second = initial.get(1);

        viewModel.delete(first.getId());
        viewModel.delete(second.getId());
        assertEquals(1, viewModel.getNotes().getValue().size());

        viewModel.undo();
        viewModel.undo();

        List<Note> restored = viewModel.getNotes().getValue();
        assertEquals(3, restored.size());
        assertEquals(first, restored.get(0));
        assertEquals(second, restored.get(1));
    }

    @Test
    public void blankTitleReturnsFalseAndNeverCallsRepository() {
        viewModel.add("Existing");
        long existingId = viewModel.getNotes().getValue().get(0).getId();

        fakeNoteRepository.resetCallCount();

        assertFalse(viewModel.add(null));
        assertFalse(viewModel.add(""));
        assertFalse(viewModel.add("   "));
        assertFalse(viewModel.update(existingId, null));
        assertFalse(viewModel.update(existingId, ""));
        assertFalse(viewModel.update(existingId, "   "));

        assertEquals(0, fakeNoteRepository.getCallCount());
    }

    @Test
    public void buildShareTextUsesCachedSortedListWithoutRepoAccess() {
        assertNull(viewModel.buildShareText("Header"));

        fakeSettingsRepository.setNoteSort(NoteSort.ALPHABETICAL);
        viewModel.add("Gamma");
        viewModel.add("Alpha");
        viewModel.add("Beta");

        // Filter query should not affect share text (uses full sorted list)
        viewModel.setQuery("Alpha");

        fakeNoteRepository.resetCallCount();
        String shareText = viewModel.buildShareText("My Notes");

        assertEquals(0, fakeNoteRepository.getCallCount());
        assertEquals("My Notes\n- Alpha\n- Beta\n- Gamma", shareText);
    }

    @Test
    public void setQueryFiltersCaseInsensitivelyWithLocaleAndResetsOnBlank() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.FRANCE);
            viewModel.add("Mathématiques");
            viewModel.add("Histoire");
            viewModel.add("Physique");

            viewModel.setQuery("MATH");
            List<Note> filtered = viewModel.getNotes().getValue();
            assertEquals(1, filtered.size());
            assertEquals("Mathématiques", filtered.get(0).getTitle());

            viewModel.setQuery("   ");
            assertEquals(3, viewModel.getNotes().getValue().size());
        } finally {
            Locale.setDefault(previous);
        }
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
    public void updateWithMissingIdOrInvalidTitleReturnsFalse() {
        viewModel.add("Valid");
        assertFalse(viewModel.update(-1L, "Valid"));
        assertFalse(viewModel.update(0L, "Valid"));
    }

    @Test
    public void repositoryExceptionPostsErrorEventWithoutCrashing() {
        fakeNoteRepository.setShouldThrow(true);
        viewModel.add("New Note");
        assertEquals(Integer.valueOf(com.example.projectstudy.notes.R.string.error_generic), viewModel.getErrorEvent().getValue());
    }
}
