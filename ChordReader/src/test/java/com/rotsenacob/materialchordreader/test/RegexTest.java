package com.rotsenacob.materialchordreader.test;

import static com.rotsenacob.materialchordreader.chords.ChordAdded.*;
import static com.rotsenacob.materialchordreader.chords.ChordExtended.*;
import static com.rotsenacob.materialchordreader.chords.ChordQuality.*;
import static com.rotsenacob.materialchordreader.chords.ChordRoot.*;
import static com.rotsenacob.materialchordreader.chords.ChordSuspended.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.rotsenacob.materialchordreader.chords.Chord;
import com.rotsenacob.materialchordreader.chords.NoteNaming;
import com.rotsenacob.materialchordreader.chords.regex.ChordParser;
import org.junit.Test;

public class RegexTest {

	@Test
	public void test1() {
		testRegex("Cmaj7", Chord.newChord(C, Major, Major7, null, null, null));
		testRegex("C#maj7", Chord.newChord(Db, Major, Major7, null, null, null));
		testRegex("Amaj7", Chord.newChord(A, Major, Major7, null, null, null));
		testRegex("A#maj7", Chord.newChord(Bb, Major, Major7, null, null, null));
		testRegex("Dmaj7", Chord.newChord(D, Major, Major7, null, null, null));
		testRegex("Gmaj7", Chord.newChord(G, Major, Major7, null, null, null));

	}

	@Test
	public void test2() {
		testRegex("Gadd9", Chord.newChord(G, Major, null, Add9, null, null));
		testRegex("Gadd11", Chord.newChord(G, Major, null, Add11, null, null));
		testRegex("Abadd9", Chord.newChord(Ab, Major, null, Add9, null, null));
		testRegex("Abminadd9", Chord.newChord(Ab, Minor, null, Add9, null, null));



	}

	@Test
	public void test3() {
		testRegex("Gsus4", Chord.newChord(G, Major, null, null, Sus4, null));
		testRegex("G#sus", Chord.newChord(Ab, Major, null, null, Sus4, null));
		testRegex("Absus2", Chord.newChord(Ab, Major, null, null, Sus2, null));
		testRegex("Asus4", Chord.newChord(A, Major, null, null, Sus4, null));

	}

	@Test
	public void test4() {
		testRegex("G/F", Chord.newChord(G, Major, null, null, null, F));
		testRegex("G#/Bb", Chord.newChord(Ab, Major, null, null, null, Bb));
		testRegex("C/D", Chord.newChord(C, Major, null, null, null, D));
	}

	@Test
	public void test5() {
		testRegex("C7", Chord.newChord(C, Major, Dominant7, null, null, null));
		testRegex("D#7", Chord.newChord(Eb, Major, Dominant7, null, null, null));
		testRegex("D#maj7", Chord.newChord(Eb, Major, Major7, null, null, null));
		testRegex("D#m7", Chord.newChord(Eb, Minor, Minor7, null, null, null));
		testRegex("D#min7", Chord.newChord(Eb, Minor, Minor7, null, null, null));
		testRegex("D#M7", Chord.newChord(Eb, Major, Major7, null, null, null));
	}

	@Test
	public void test6() {
		testRegex("C", Chord.newChord(C, Major, null, null, null, null));
		testRegex("CM", Chord.newChord(C, Major, null, null, null, null));
		testRegex("Cm", Chord.newChord(C, Minor, null, null, null, null));

	}

	@Test
	public void test7() {
		testRegex("C2", Chord.newChord(C, Major, null, Add9, null, null));
		testRegex("C4", Chord.newChord(C, Major, null, Add11, null, null));
	}

	@Test
	public void test8() {
		testRegex("C9", Chord.newChord(C, Major, Major9, null, null, null));
		testRegex("C11", Chord.newChord(C, Major, Major11, null, null, null));
		testRegex("C13", Chord.newChord(C, Major, Major13, null, null, null));
	}

	@Test
	public void test9() {
		testRegex("Foobar", null);
	}

	@Test
	public void test10() {
		testRegex("Am9", Chord.newChord(A, Minor, Minor9, null, null, null));
		testRegex("C6", Chord.newChord(C, Major, null, Major6, null, null));
	}

	@Test
	public void testPowerChords() {
		testRegex("C5", Chord.newChord(C, Major, null, PowerChord, null, null));
		testRegex("D5", Chord.newChord(D, Major, null, PowerChord, null, null));
		testRegex("Eb5", Chord.newChord(Eb, Major, null, PowerChord, null, null));
	}

	@Test
	public void testMajor7() {
		testRegex("GMaj7", Chord.newChord(G, Major, Major7, null, null, null));
		testRegex("GM7", Chord.newChord(G, Major, Major7, null, null, null));
		testRegex("Gmaj7", Chord.newChord(G, Major, Major7, null, null, null));
	}

	@Test
	public void testContainsLineWithChords() {
		assertFalse(ChordParser.containsLineWithChords("", NoteNaming.English));
		assertFalse(ChordParser.containsLineWithChords("Hello world", NoteNaming.English));
		assertFalse(ChordParser.containsLineWithChords(
				"Hello my Coney Island baby\nHello my Coney Island gal", NoteNaming.English));

		assertTrue(ChordParser.containsLineWithChords("C", NoteNaming.English));
		assertTrue(ChordParser.containsLineWithChords("Hello world (C)", NoteNaming.English));
		assertTrue(ChordParser.containsLineWithChords("Hello World\nC  F  G  Am", NoteNaming.English));
		assertTrue(ChordParser.containsLineWithChords("C F G Am\nHello World", NoteNaming.English));
		assertTrue(ChordParser.containsLineWithChords("(F#m) Hello world", NoteNaming.English));
		assertTrue(ChordParser.containsLineWithChords("Another Century of Fakers\nIntro: D\nD       A    " +
				"\nThere are people going hungry every day", NoteNaming.English));

	}

	private void testRegex(String chordString, Chord expected) {

		Chord chord = ChordParser.parseChord(chordString, NoteNaming.English);

		assertEquals(expected, chord);

	}
}
