package com.rotsenacob.materialchordreader.test;

import static org.junit.Assert.assertEquals;

import com.rotsenacob.materialchordreader.chords.NoteNaming;
import com.rotsenacob.materialchordreader.chords.regex.ChordParser;
import org.junit.Test;

public class FilteringTest {

	@Test
	public void testBasicFiltering() {
		// "Am I"
		testNumChords("Am I a fool?", 0);
		testNumChords("[Am] Oh, I'm such a fool", 1);

		// "A dog/cat/rat/foo"
		testNumChords("It's-A me, Mario!", 0);
		testNumChords("A G Em C", 4);
		testNumChords("A lady stepping from the songs we loved until this day", 0);
		testNumChords("[D] I see a[A] bad [G]moon [D]rising", 4);

		// letter plus period
		testNumChords("This is a song by R. E. M., aka R.E.M.", 0);


	}

	private void testNumChords(String text, int expected) {
		assertEquals(expected, ChordParser.findChordsInText(text, NoteNaming.English).size());
	}

}
