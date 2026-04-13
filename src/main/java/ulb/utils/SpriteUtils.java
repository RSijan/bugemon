package ulb.utils;

import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.config.Config;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

/**
 * Utility class responsible for discovering and loading visual assets from the application resources.
 * <p>
 * This class provides methods to scan the file system or the internal JAR structure for
 * Bugémon sprites. It specifically handles the technical complexities of URI resolution
 * when the application is packaged as an executable JAR, ensuring that asset discovery
 * remains consistent across different environments. Additionally, it offers utility
 * functions for selecting randomized subsets of sprites, which is useful for populating
 * dynamic menus or generating diverse enemy appearances.
 * </p>
 */
public class SpriteUtils {

    private SpriteUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Loads all Bugemon sprites from the default resource path defined in the configuration.
     *
     * @return a {@code List} of strings representing the URI of each found sprite.
     * @throws URISyntaxException if the resource path is invalid
     * @throws IOException if directory cannot be read.
     */
    public static List<String> loadBugemonsSprites() throws URISyntaxException, IOException {
        return loadBugemonsSprites(SpriteUtils.class.getResource(Config.BUGEMON_SPRITES_PATH));
    }

    /**
     * Loads all Bugemon sprites from a specified resource URL.
     * <p>
     * This method handles URI resolution for both IDE/filesystem environments and
     * packaged JAR environments by initializing a {@link FileSystem} if necessary.
     * It filters for files ending with the {@code .png} extension.
     * </p>
     *
     * @param resourcePath the URL pointing to the directory containing sprites.
     * @return a {@code List} of strings representing the URI of each found {@code .png} file.
     * @throws URISyntaxException if the path cannot be converted to a URI
     * @throws IOException if the directory stream fails.
     */
    public static List<String> loadBugemonsSprites(URL resourcePath) throws URISyntaxException, IOException {
        Objects.requireNonNull(resourcePath);
        URI resourcePathURI = resourcePath.toURI();
        Path spritesDirectory = resolveSpritesDirectory(resourcePathURI);
        return loadSpritesFromDirectory(spritesDirectory);
    }

    /**
     * Resolves the sprites directory path, handling both JAR and filesystem environments.
     *
     * @param resourcePathURI the URI of the resource path
     * @return the resolved Path to the sprites directory
     * @throws IOException if the file system cannot be initialized
     */
    private static Path resolveSpritesDirectory(URI resourcePathURI) throws IOException {
        if (resourcePathURI.getScheme().equals("jar")) {
            return resolveJarPath(resourcePathURI);
        } else {
            return Paths.get(resourcePathURI);
        }
    }

    /**
     * Resolves a path within a JAR file by initializing a FileSystem if necessary.
     *
     * @param resourcePathURI the JAR URI
     * @return the resolved Path within the JAR
     * @throws IOException if the file system cannot be initialized
     */
    private static Path resolveJarPath(URI resourcePathURI) throws IOException {
        FileSystem fileSystem = getOrCreateFileSystem(resourcePathURI);
        String[] uriSegments = resourcePathURI.toString().split("!");
        return fileSystem.getPath(uriSegments[1]);
    }

    /**
     * Gets an existing FileSystem or creates a new one for the given URI.
     *
     * @param resourcePathURI the JAR URI
     * @return the FileSystem for the URI
     * @throws IOException if the file system cannot be initialized
     */
    private static FileSystem getOrCreateFileSystem(URI resourcePathURI) throws IOException {
        try {
            return FileSystems.getFileSystem(resourcePathURI);
        } catch (FileSystemNotFoundException e) {
            return FileSystems.newFileSystem(resourcePathURI, Collections.emptyMap());
        }
    }

    /**
     * Loads all PNG sprite files from the specified directory.
     *
     * @param spritesDirectory the directory to scan for sprites
     * @return a list of sprite URIs
     * @throws IOException if the directory stream fails
     */
    private static List<String> loadSpritesFromDirectory(Path spritesDirectory) throws IOException {
        List<String> bugemons = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(spritesDirectory)) {
            for (Path path : stream) {
                if (path.toString().toLowerCase().endsWith(".png")) {
                    bugemons.add(path.toUri().toString());
                }
            }
        }
        return bugemons;
    }

    /**
     * Retrieves a specified number of unique Bugemon sprites chosen at random
     * from the default sprite directory.
     *
     * @param count the number of random sprites to retrieve.
     * @return a {@code List} of sprite URIs.
     * @throws URISyntaxException if the URI could not be parsed
     * @throws IOException if the sprites could not be loaded
     */
    public static List<String> getRandomBugemonsSprites(int count) throws URISyntaxException, IOException {
        return getRandomBugemonsSprites(SpriteUtils.class.getResource(Config.BUGEMON_SPRITES_PATH), count);
    }

    /**
     * Retrieves a specified number of unique Bugemon sprites chosen at random
     * from a specific resource path.
     *
     * @param resourcePath the URL pointing to the directory containing sprites.
     * @param count        the number of random sprites to retrieve.
     * @return a {@code List} of sprite URIs.
     * @throws URISyntaxException if the URI could not be parsed
     * @throws IOException if the sprites could not be loaded
     */
    public static List<String> getRandomBugemonsSprites(URL resourcePath, int count) throws URISyntaxException, IOException, IllegalArgumentException {
        List<String> allBugemons = loadBugemonsSprites(resourcePath);
        if (allBugemons.size() < count) {
            throw new IllegalArgumentException("Not enough sprites found. Required: " + count + ", Found: " + allBugemons.size());
        }
        Collections.shuffle(allBugemons);
        return allBugemons.subList(0, count);
    }

    public static Image generatePlaceholderSprite() {
        WritableImage writableImage = new WritableImage(1, 1);
        PixelWriter pixelWriter = writableImage.getPixelWriter();
        Color color = Color.color(254.0 / 255, 0.0 / 255, 220.0 / 255, 100.0 / 255);
        pixelWriter.setColor(0, 0, color);
        return writableImage;
    }

    public static @NonNull Image orPlaceholder(@Nullable Image image) {
        return Objects.requireNonNullElseGet(image, SpriteUtils::generatePlaceholderSprite);
    }
}
