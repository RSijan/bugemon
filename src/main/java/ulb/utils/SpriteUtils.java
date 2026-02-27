package ulb.utils;

import ulb.models.Bugemon;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SpriteUtils {

    public static List<Bugemon> loadBugemonsSprites(URL resourcePath) throws Exception {
        if (resourcePath == null) {
            throw new Exception("Resource path not found");
        }

        File folder = new File(resourcePath.toURI());
        File[] files = folder.listFiles();

        if (files == null) {
            throw new Exception("No files found in directory");
        }

        List<Bugemon> bugemons = new ArrayList<>();
        for (File file : files) {
            if (file.getName().toLowerCase().endsWith(".png")) {
                bugemons.add(new Bugemon(file.toURI().toString()));
            }
        }

        return bugemons;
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
