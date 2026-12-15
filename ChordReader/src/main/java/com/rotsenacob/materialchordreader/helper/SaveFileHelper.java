package com.rotsenacob.materialchordreader.helper;

import android.content.Context;

import com.rotsenacob.materialchordreader.util.UtilLogger;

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
	private static final String BASE_DIR_NAME = "chord_reader";

	public static boolean checkStorageExists(Context context) {
		return getBaseDirectory(context).isDirectory();
	}

	public static boolean fileExists(Context context, String filename) {
		File file = resolveFile(context, filename);
		return file != null && file.exists();
	}

	public static void deleteFile(Context context, String filename) {
		File file = resolveFile(context, filename);
		if (file != null && file.exists() && !file.delete()) {
			log.e("couldn't delete file: %s", filename);
		}
	}

	public static Date getLastModifiedDate(Context context, String filename) {
		File file = resolveFile(context, filename);
		if (file != null && file.exists()) {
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
		File file = resolveFile(context, filename);
		if (file == null) {
			return "";
		}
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

	/**
	 * Read a chart without normalizing line endings. Returns {@code null} if the
	 * file is missing or cannot be read.
	 */
	public static String readFileContents(Context context, String filename) {
		File file = resolveFile(context, filename);
		if (file == null || !file.isFile()) {
			return null;
		}
		StringBuilder result = new StringBuilder();
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
			char[] buffer = new char[4096];
			int charsRead;
			while ((charsRead = reader.read(buffer)) != -1) {
				result.append(buffer, 0, charsRead);
			}
			return result.toString();
		} catch (IOException ex) {
			log.e(ex, "couldn't read file");
			return null;
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (IOException e) {
					log.e(e, "couldn't close buffered reader");
				}
			}
		}
	}

	public static boolean saveFile(Context context, String filetext, String filename) {
		File newFile = resolveFile(context, filename);
		if (newFile == null) {
			return false;
		}
		PrintStream out = null;
		try {
			// specifying 8192 gets rid of an annoying warning message
			out = new PrintStream(new BufferedOutputStream(new FileOutputStream(newFile, false), 8192));
			out.print(filetext);
			if (out.checkError()) {
				log.e("couldn't write file: %s", filename);
				return false;
			}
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

	/**
	 * Resolve a filename inside the private storage directory, rejecting any path
	 * that escapes it (traversal, absolute paths, or symlinks).
	 */
	private static File resolveFile(Context context, String filename) {
		if (filename == null || filename.isEmpty()) {
			return null;
		}
		File baseDir = getBaseDirectory(context);
		File file = new File(baseDir, filename);
		try {
			String basePath = baseDir.getCanonicalPath();
			String filePath = file.getCanonicalPath();
			if (filePath.startsWith(basePath + File.separator)) {
				return file;
			}
			log.e("file path escapes storage directory: %s", filename);
		} catch (IOException e) {
			log.e(e, "couldn't resolve canonical file path");
		}
		return null;
	}

	private static synchronized File getBaseDirectory(Context context) {
		File baseDir = new File(context.getFilesDir(), BASE_DIR_NAME);
		if (!baseDir.exists()) {
			baseDir.mkdirs();
			migrateLegacyFiles(context, baseDir);
		}
		return baseDir;
	}

	/**
	 * Move charts saved by older versions out of the app's external files directory,
	 * which is readable by other apps on older Android releases.
	 */
	private static void migrateLegacyFiles(Context context, File baseDir) {
		File legacyRoot = context.getExternalFilesDir(null);
		if (legacyRoot == null) {
			return;
		}
		File[] files = new File(legacyRoot, BASE_DIR_NAME).listFiles();
		if (files == null) {
			return;
		}
		for (File source : files) {
			if (!source.isFile()) {
				continue;
			}
			File destination = new File(baseDir, source.getName());
			if (destination.exists()) {
				continue;
			}
			if (copyFile(source, destination) && !source.delete()) {
				log.e("couldn't delete legacy file: %s", source.getName());
			}
		}
	}

	private static boolean copyFile(File source, File destination) {
		FileInputStream in = null;
		FileOutputStream out = null;
		try {
			in = new FileInputStream(source);
			out = new FileOutputStream(destination, false);
			byte[] buffer = new byte[8192];
			int read;
			while ((read = in.read(buffer)) != -1) {
				out.write(buffer, 0, read);
			}
			out.flush();
			destination.setLastModified(source.lastModified());
			return true;
		} catch (IOException ex) {
			log.e(ex, "couldn't migrate file: %s", source.getName());
			destination.delete();
			return false;
		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException e) {
					log.e(e, "couldn't close output stream");
				}
			}
			if (in != null) {
				try {
					in.close();
				} catch (IOException e) {
					log.e(e, "couldn't close input stream");
				}
			}
		}
	}
}
