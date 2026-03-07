package ulb.utils;

import ulb.config.Config;
import ulb.models.Bugemon;
import ulb.models.Type;

import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class SpriteUtils {

    public static List<Bugemon> loadBugemonsSprites() throws Exception {
        return loadBugemonsSprites(SpriteUtils.class.getResource(Config.BUGEMON_SPRITES_PATH));
    }
    public static List<Bugemon> loadBugemonsSprites(URL resourcePath) throws Exception {
        Objects.requireNonNull(resourcePath);

        // needed in order to work when packaged as a jar file
        // https://stackoverflow.com/a/37730853/28911258
        URI resourcePathURI = resourcePath.toURI();
        List<Bugemon> bugemons = new ArrayList<>();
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
            fileSystem.close();
        } else {
            spritesDirectory = Paths.get(resourcePathURI);
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(spritesDirectory)) {
            for (Path path : stream) {
                String fileName = path.toString().toLowerCase();
                if (fileName.endsWith(".png")) {
                    bugemons.add(new Bugemon(path.toUri().toString(), Type.FLORA, 0, 0, 0, 10)); {
                    };
                }
            }
        }

        return bugemons;
    }

    public static List<Bugemon> getRandomBugemons(int count) throws Exception {
        return getRandomBugemons(SpriteUtils.class.getResource(Config.BUGEMON_SPRITES_PATH), count);
    }
    public static List<Bugemon> getRandomBugemons(URL resourcePath, int count) throws Exception {
        List<Bugemon> allBugemons = loadBugemonsSprites(resourcePath);

        if (allBugemons.size() < count) {
            throw new Exception("Not enough sprites found. Required: " + count + ", Found: " + allBugemons.size());
        }

        Collections.shuffle(allBugemons);
        return allBugemons.subList(0, count);
    }
}
