package com.rotsenacob.materialchordreader.test;

import static org.junit.Assert.assertEquals;

import com.rotsenacob.materialchordreader.chords.Chord;
import com.rotsenacob.materialchordreader.chords.ChordQuality;
import com.rotsenacob.materialchordreader.chords.ChordRoot;
import com.rotsenacob.materialchordreader.chords.NoteNaming;
import com.rotsenacob.materialchordreader.chords.regex.ChordParser;
import org.junit.Test;

public class NoteNamingsTest {

	@Test
	public void testEnglish() {

		testRegex("C", Chord.newChord(ChordRoot.C, ChordQuality.Major, null, null, null, null), NoteNaming.English);
		testRegex("D", Chord.newChord(ChordRoot.D, ChordQuality.Major, null, null, null, null), NoteNaming.English);
		testRegex("E", Chord.newChord(ChordRoot.E, ChordQuality.Major, null, null, null, null), NoteNaming.English);
		testRegex("F", Chord.newChord(ChordRoot.F, ChordQuality.Major, null, null, null, null), NoteNaming.English);
	}

	@Test
	public void testNorthernEuropean() {

		testRegex("B", Chord.newChord(ChordRoot.Bb, ChordQuality.Major, null, null, null, null), NoteNaming.NorthernEuropean);
		testRegex("C", Chord.newChord(ChordRoot.C, ChordQuality.Major, null, null, null, null), NoteNaming.NorthernEuropean);
		testRegex("H", Chord.newChord(ChordRoot.B, ChordQuality.Major, null, null, null, null), NoteNaming.NorthernEuropean);
		testRegex("F", Chord.newChord(ChordRoot.F, ChordQuality.Major, null, null, null, null), NoteNaming.NorthernEuropean);
	}

	@Test
	public void testSouthernEuropean() {

		testRegex("Do", Chord.newChord(ChordRoot.C, ChordQuality.Major, null, null, null, null), NoteNaming.SouthernEuropean);
		testRegex("Re", Chord.newChord(ChordRoot.D, ChordQuality.Major, null, null, null, null), NoteNaming.SouthernEuropean);
		testRegex("Mi", Chord.newChord(ChordRoot.E, ChordQuality.Major, null, null, null, null), NoteNaming.SouthernEuropean);
		testRegex("Fa", Chord.newChord(ChordRoot.F, ChordQuality.Major, null, null, null, null), NoteNaming.SouthernEuropean);
	}

	private void testRegex(String chordString, Chord expected, NoteNaming noteNaming) {

		Chord chord = ChordParser.parseChord(chordString, noteNaming);
		assertEquals(expected, chord);

	}
}
