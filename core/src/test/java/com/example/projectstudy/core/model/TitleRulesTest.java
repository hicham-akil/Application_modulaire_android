package com.example.projectstudy.core.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TitleRulesTest {

    @Test
    public void normalizeReturnsTrimmedValidTitle() {
        assertEquals("Hello World", TitleRules.normalize("  Hello World  "));
    }

    @Test
    public void normalizeReturnsNullForNullOrBlank() {
        assertNull(TitleRules.normalize(null));
        assertNull(TitleRules.normalize(""));
        assertNull(TitleRules.normalize("   "));
    }

    @Test
    public void normalizeHandlesMaxLength() {
        StringBuilder sb200 = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            sb200.append("a");
        }
        String title200 = sb200.toString();
        assertEquals(title200, TitleRules.normalize(title200));

        String title201 = title200 + "a";
        assertNull(TitleRules.normalize(title201));
    }

    @Test
    public void isValidReflectsNormalize() {
        assertTrue(TitleRules.isValid("Valid Note"));
        assertFalse(TitleRules.isValid("  "));
        assertFalse(TitleRules.isValid(null));
    }
}
