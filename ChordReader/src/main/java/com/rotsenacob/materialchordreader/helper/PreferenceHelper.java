package com.rotsenacob.materialchordreader.helper;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.preference.PreferenceManager;
import com.rotsenacob.materialchordreader.R;
import com.rotsenacob.materialchordreader.chords.NoteNaming;
import com.rotsenacob.materialchordreader.data.ColorScheme;
import com.rotsenacob.materialchordreader.data.SearchEngine;
import com.rotsenacob.materialchordreader.util.UtilLogger;

public class PreferenceHelper {
	
	private static float textSize = -1;
	private static ColorScheme colorScheme = null;
	private static NoteNaming noteNaming = null;
	private static SearchEngine searchEngine = null;
	
	private static UtilLogger log = new UtilLogger(com.rotsenacob.materialchordreader.helper.PreferenceHelper.class);
		
	public static float getTextSizePreference(Context context) {
		
		if (textSize == -1) {
		
			SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
			
			String textSizePref = sharedPrefs.getString(
					context.getText(R.string.pref_text_size).toString(), 
					context.getText(R.string.text_size_medium_value).toString());

			if (textSizePref.equals(context.getText(R.string.text_size_xsmall_value))) {
				cacheTextsize(context, R.dimen.text_size_xsmall);
			} else if (textSizePref.equals(context.getText(R.string.text_size_small_value))) {
				cacheTextsize(context, R.dimen.text_size_small);
			} else if (textSizePref.equals(context.getText(R.string.text_size_medium_value))) {
				cacheTextsize(context, R.dimen.text_size_medium);
			} else if (textSizePref.equals(context.getText(R.string.text_size_large_value))) {
				cacheTextsize(context, R.dimen.text_size_large);
			} else { // xlarge
				cacheTextsize(context, R.dimen.text_size_xlarge);
			}
		}
		
		return textSize;
		
	}

	public static void setTextSizePreference(Context context, int index) {

		int[] dimenIds = {
				R.dimen.text_size_xsmall,
				R.dimen.text_size_small,
				R.dimen.text_size_medium,
				R.dimen.text_size_large,
				R.dimen.text_size_xlarge
		};
		int[] valueIds = {
				R.string.text_size_xsmall_value,
				R.string.text_size_small_value,
				R.string.text_size_medium_value,
				R.string.text_size_large_value,
				R.string.text_size_xlarge_value
		};
		int clamped = Math.max(0, Math.min(index, dimenIds.length - 1));

		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPrefs.edit();
		editor.putString(
				context.getText(R.string.pref_text_size).toString(),
				context.getText(valueIds[clamped]).toString());
		editor.apply();

		cacheTextsize(context, dimenIds[clamped]);
	}
	
	public static int getTextSizeIndex(Context context) {

		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);

		String textSizePref = sharedPrefs.getString(
				context.getText(R.string.pref_text_size).toString(),
				context.getText(R.string.text_size_medium_value).toString());

		if (textSizePref.equals(context.getText(R.string.text_size_xsmall_value))) {
			return 0;
		} else if (textSizePref.equals(context.getText(R.string.text_size_small_value))) {
			return 1;
		} else if (textSizePref.equals(context.getText(R.string.text_size_large_value))) {
			return 3;
		} else if (textSizePref.equals(context.getText(R.string.text_size_xlarge_value))) {
			return 4;
		} else {
			return 2;
		}
	}

	public static void clearCache() {
		textSize = -1;
		colorScheme = null;
		noteNaming = null;
		searchEngine = null;
	}
	
	private static void cacheTextsize(Context context, int dimenId) {
		
		float scaledSize = context.getResources().getDimension(dimenId);
		
		// the dimension is declared in sp, so convert the scaled pixels back to sp
		textSize = scaledSize / context.getResources().getDisplayMetrics().scaledDensity;
		
		log.d("textSize is %g", textSize);
	}
	
	public static void setFirstRunPreference(Context context, boolean bool) {

		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPrefs.edit();
		
		editor.putBoolean(context.getString(R.string.pref_first_run), bool);
		
		editor.commit();

	}
	public static boolean getFirstRunPreference(Context context) {

		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
		return sharedPrefs.getBoolean(context.getString(R.string.pref_first_run), true);

	}
	
	public static ColorScheme getColorScheme(Context context) {
		
		if (colorScheme == null) {
		
			SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
			String colorSchemeName = sharedPrefs.getString(
					context.getText(R.string.pref_scheme).toString(), 
					context.getText(ColorScheme.Android.getNameResource()).toString());
			
			colorScheme = ColorScheme.findByPreferenceName(colorSchemeName, context);
		}
		
		return colorScheme;
		
	}
		
	public static void setColorScheme(Context context, ColorScheme colorScheme) {
		
		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPrefs.edit();
		
		editor.putString(context.getString(R.string.pref_scheme).toString(), 
				context.getText(colorScheme.getNameResource()).toString());
		
		editor.commit();
		
	}

	public static SearchEngine getSearchEngine(Context context) {

		if (searchEngine == null) {

			SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
			String name = sharedPrefs.getString(
					context.getString(R.string.pref_search_engine), SearchEngine.Google.name());

			searchEngine = SearchEngine.fromName(name);
		}

		return searchEngine;
	}

	public static void setSearchEngine(Context context, SearchEngine engine) {

		searchEngine = engine;

		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
		sharedPrefs.edit()
				.putString(context.getString(R.string.pref_search_engine), engine.name())
				.apply();
	}

	public static NoteNaming getNoteNaming(Context context) {
		
		if (noteNaming == null) {
		
			SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
			String pref = sharedPrefs.getString(context.getString(R.string.pref_note_naming), 
					context.getString(R.string.pref_note_naming_default));
			noteNaming = NoteNaming.valueOf(pref);
		}
		
		return noteNaming;
	}

	public static void setNoteNaming(Context context, String noteNameValue) {
		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPrefs.edit();
		editor.putString(context.getString(R.string.pref_note_naming), noteNameValue);
		editor.commit();
		
	}

	
}
