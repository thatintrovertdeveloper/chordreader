package com.rotsenacob.materialchordreader.helper;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.preference.PreferenceManager;
import com.rotsenacob.materialchordreader.R;

/**
 * Applies the user's color scheme preference to the activity configuration so
 * that the day/night resources match the chosen scheme. The "Green" scheme
 * (formerly "Android") follows the system setting.
 */
public class ThemeHelper {

	private ThemeHelper() {
	}

	public static Context wrap(Context context) {
		SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);

		String scheme = sharedPrefs.getString(
				context.getString(R.string.pref_scheme),
				context.getString(R.string.pref_scheme_android));

		int nightMode;
		if (scheme.equals(context.getString(R.string.pref_scheme_light))) {
			nightMode = Configuration.UI_MODE_NIGHT_NO;
		} else if (scheme.equals(context.getString(R.string.pref_scheme_dark))) {
			nightMode = Configuration.UI_MODE_NIGHT_YES;
		} else {
			// "Green": follow the system setting
			return context;
		}

		Configuration configuration = new Configuration(context.getResources().getConfiguration());
		configuration.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | nightMode;

		return context.createConfigurationContext(configuration);
	}
}
