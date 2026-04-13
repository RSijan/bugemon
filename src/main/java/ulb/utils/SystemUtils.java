package ulb.utils;

import javafx.application.Platform;
import ulb.config.Config;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

/**
 * This is a utility class that includes common code to get some system variables,
 * such as the save file storage directory.
 */
public class SystemUtils {
    private SystemUtils() {
        /* This utility class should not be instantiated */
    }

    /**
     * Determines the path to the save directory. On Unix, this is the user home directory.
     * On Windows, this is in {@code %APPDATA%}.
     *
     * @see Config#SAVE_DIR_NAME
     * @see #ensureSaveDir()
     * @see #getSaveFile(String) 
     * @return The {@link Path} to the save directory.
     */
    public static Path getSaveDir() {
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Store in roaming app data
            return Path.of(System.getenv("APPDATA")).resolve(Config.SAVE_DIR_NAME);
        } else {
            return Path.of(System.getProperty("user.home")).resolve(Config.SAVE_DIR_NAME);
        }
    }

    /**
     * Determines the path to the save directory and ensures that the directory exists.
     * @see #getSaveDir()
     * @return The {@link Path} to the save directory
     * @throws NotDirectoryException If a file already exists where the save directory should be
     * @throws IOException If directory creation fails
     */
    public static Path ensureSaveDir() throws IOException {
        Path dir = getSaveDir();
        if (Files.exists(dir) && Files.isDirectory(dir)) {
            return dir;
        } else if (!Files.exists(dir)) {
            Files.createDirectory(dir);
            return dir;
        } else {
            throw new NotDirectoryException(dir.toString());
        }
    }

    /**
     * Determines the path to a file in the save file directory identified by the file name.
     * @see #getSaveDir() 
     * @see #ensureSaveFile(String) 
     * @param file Name of the file of interest
     * @return The {@link Path} to the file
     */
    public static Path getSaveFile(String file) {
        return getSaveDir().resolve(file);
    }

    /**
     * Determines the path to a file in the save file directory and ensures that the file exists.
     * Useful for writing.
     * @param file Name of the file of interest
     * @return {@link File} identified by the {@code file}
     * @throws FileAlreadyExistsException If a directory already exists at that location
     * @throws IOException If the file could not be created
     */
    public static File ensureSaveFile(String file) throws IOException {
        Path path = getSaveFile(file);
        ensureSaveDir();
        if (Files.exists(path) && Files.isRegularFile(path)) {
            return path.toFile();
        } else if (!Files.exists(path)) {
            Files.createFile(path);
            return path.toFile();
        } else {
            throw new FileAlreadyExistsException(path.toString());
        }
    }
}
