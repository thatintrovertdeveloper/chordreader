package org.handmadeideas.chordreader.helper;

import android.content.Context;

import org.handmadeideas.chordreader.util.UtilLogger;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class SaveFileHelper {

	private static final UtilLogger log = new UtilLogger(SaveFileHelper.class);

	public static boolean checkStorageExists(Context context) {
		return getBaseDirectory(context).isDirectory();
	}

	public static boolean fileExists(Context context, String filename) {
		return new File(getBaseDirectory(context), filename).exists();
	}

	public static void deleteFile(Context context, String filename) {
		File file = new File(getBaseDirectory(context), filename);
		if (file.exists() && !file.delete()) {
			log.e("couldn't delete file: %s", filename);
		}
	}

	public static Date getLastModifiedDate(Context context, String filename) {
		File file = new File(getBaseDirectory(context), filename);
		if (file.exists()) {
			return new Date(file.lastModified());
		}
		log.e("file last modified date not found: %s", filename);
		return new Date();
	}

	/**
	 * Get all the saved chart filenames, ordered by last modified descending.
	 */
	public static List<String> getSavedFilenames(Context context) {
		File[] filesArray = getBaseDirectory(context).listFiles();
		if (filesArray == null) {
			return Collections.emptyList();
		}

		List<File> files = new ArrayList<File>(Arrays.asList(filesArray));
		Collections.sort(files, new Comparator<File>() {
			@Override
			public int compare(File first, File second) {
				return Long.compare(second.lastModified(), first.lastModified());
			}
		});

		List<String> result = new ArrayList<String>();
		for (File file : files) {
			if (file.isFile()) {
				result.add(file.getName());
			}
		}
		return result;
	}

	public static String openFile(Context context, String filename) {
		File file = new File(getBaseDirectory(context), filename);
		StringBuilder result = new StringBuilder();
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
			String line;
			while ((line = reader.readLine()) != null) {
				result.append(line).append('\n');
			}
		} catch (IOException ex) {
			log.e(ex, "couldn't read file");
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (IOException e) {
					log.e(e, "couldn't close buffered reader");
				}
			}
		}
		return result.toString();
	}

	public static boolean saveFile(Context context, String filetext, String filename) {
		File newFile = new File(getBaseDirectory(context), filename);
		PrintStream out = null;
		try {
			// specifying 8192 gets rid of an annoying warning message
			out = new PrintStream(new BufferedOutputStream(new FileOutputStream(newFile, false), 8192));
			out.print(filetext);
		} catch (FileNotFoundException ex) {
			log.e(ex, "unexpected exception");
			return false;
		} finally {
			if (out != null) {
				out.close();
			}
		}
		return true;
	}

	private static File getBaseDirectory(Context context) {
		File root = context.getExternalFilesDir(null);
		if (root == null) {
			root = context.getFilesDir();
		}
		File baseDir = new File(root, "chord_reader");
		if (!baseDir.exists()) {
			baseDir.mkdirs();
		}
		return baseDir;
	}
}
