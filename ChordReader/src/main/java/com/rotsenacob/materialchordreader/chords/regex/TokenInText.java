package com.rotsenacob.materialchordreader.chords.regex;

public class TokenInText {

	private String token;
	private int startIndex;
	private int endIndex;
	public String getToken() {
		return token;
	}
	public int getStartIndex() {
		return startIndex;
	}
	public int getEndIndex() {
		return endIndex;
	}

	public static com.rotsenacob.materialchordreader.chords.regex.TokenInText newTokenInText(String token, int startIndex, int endIndex) {
		
		com.rotsenacob.materialchordreader.chords.regex.TokenInText tokenInText = new com.rotsenacob.materialchordreader.chords.regex.TokenInText();
		
		tokenInText.token = token;
		tokenInText.startIndex = startIndex;
		tokenInText.endIndex = endIndex;
		
		return tokenInText;
	}
	
	
	
}
