package com.rotsenacob.materialchordreader.test;

import com.rotsenacob.materialchordreader.chords.NoteNaming;
import com.rotsenacob.materialchordreader.ui.main.ChordDiagramKt;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class FingeringNoteNamesTest {

    @Test
    public void testCFingering() {
        // x32010 low to high: muted, C (A string fret 3), E (D string fret 2),
        // open G, C (B string fret 1), open E.
        String result = ChordDiagramKt.fingeringNoteNames(
                Arrays.asList(null, 3, 2, 0, 1, 0), NoteNaming.English, "muted", "open");
        assertEquals("muted, C, E, open G, C, open E", result);
    }

    @Test
    public void testEmptyReturnsNull() {
        assertNull(ChordDiagramKt.fingeringNoteNames(
                Collections.<Integer>emptyList(), NoteNaming.English, "muted", "open"));
    }
}
