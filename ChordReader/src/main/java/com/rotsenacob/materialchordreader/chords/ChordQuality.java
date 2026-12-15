package com.rotsenacob.materialchordreader.chords;

import java.util.*;

/**
 * Class represeting the quality of a chord, e.g. maj/min/aug/dim.
 * @author nolan
 *
 */
public enum ChordQuality {

	Major (Arrays.asList("", "major", "maj", "M")),
	Minor (Arrays.asList("m", "minor", "min")),
	Augmented (Arrays.asList("aug","augmented","+")),
	Diminished (Arrays.asList("dim","diminished"));
	
	private List<String> aliases;
	
	ChordQuality (List<String> aliases) {
		this.aliases = aliases;
	}
	
	public List<String> getAliases() {
		return aliases;
	}
	
	public static List<String> getAllAliases() {
		List<String> result = new ArrayList<String>();
		
		for (com.rotsenacob.materialchordreader.chords.ChordQuality chordQuality : values()) {
			result.addAll(chordQuality.aliases);
		}
		
		return result;
	}	
	
	
	private static Map<String, com.rotsenacob.materialchordreader.chords.ChordQuality> lookupMap = new HashMap<String, com.rotsenacob.materialchordreader.chords.ChordQuality>();
	
	static {
		for (com.rotsenacob.materialchordreader.chords.ChordQuality value : values()) {
			for (String alias : value.aliases) {
				lookupMap.put(alias.toLowerCase(), value);
			}
		}
	}
	
	public static com.rotsenacob.materialchordreader.chords.ChordQuality findByAlias(String alias) {
		
		// special case for 'm'
		if (alias.equals("m")) {
			return Minor;
		} else if (alias.equals("M")) {
			return Major;
		}
		
		return lookupMap.get(alias.toLowerCase());
	}	
}
