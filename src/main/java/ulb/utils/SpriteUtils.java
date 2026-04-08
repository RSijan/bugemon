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

public class SpriteUtils {

    public static List<String> loadBugemonsSprites() throws URISyntaxException, IOException {
        return loadBugemonsSprites(SpriteUtils.class.getResource(Config.BUGEMON_SPRITES_PATH));
    }

    public static List<String> loadBugemonsSprites(URL resourcePath) throws URISyntaxException, IOException {
        Objects.requireNonNull(resourcePath);

        // needed in order to work when packaged as a jar file
        // https://stackoverflow.com/a/37730853/28911258
        URI resourcePathURI = resourcePath.toURI();
        List<String> bugemons = new ArrayList<>();
        Path spritesDirectory;

        if (resourcePathURI.getScheme().equals("jar")) {
            FileSystem fileSystem;
            try {
                fileSystem = FileSystems.getFileSystem(resourcePathURI);
            } catch (FileSystemNotFoundException e) {
                fileSystem = FileSystems.newFileSystem(resourcePathURI, Collections.emptyMap());
            }
            String[] uriSegments = resourcePathURI.toString().split("!");
            spritesDirectory = fileSystem.getPath(uriSegments[1]);
        } else {
            spritesDirectory = Paths.get(resourcePathURI);
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(spritesDirectory)) {
            for (Path path : stream) {
                String fileName = path.toString().toLowerCase();
                if (fileName.endsWith(".png")) {
                    bugemons.add(path.toUri().toString());
                }
            }
        }

        return bugemons;
    }

    public static List<String> getRandomBugemonsSprites(int count) throws URISyntaxException, IOException {
        return getRandomBugemonsSprites(SpriteUtils.class.getResource(Config.BUGEMON_SPRITES_PATH), count);
    }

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

        Color color = Color.color(254, 0, 220, 100);
        pixelWriter.setColor(0, 0, color);
        return writableImage;
    }

    public static @NonNull Image orPlaceholder(@Nullable Image image) {
        return Objects.requireNonNullElseGet(image, SpriteUtils::generatePlaceholderSprite);
    }
}
