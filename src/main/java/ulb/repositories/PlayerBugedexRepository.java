package ulb.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.models.bugedex.PlayerBugedex;
import ulb.utils.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;


/**
 * Repository for loading and saving the player's Bugedex unlock progress.
 */
@Singleton
public class PlayerBugedexRepository {
    private static final Log LOG = new Log(PlayerBugedexRepository.class);
    private static final String PLAYER_BUGEDEX_JSON_PATH = "src/main/resources/ulb/assets/json/player_bugedex.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Loads player Bugedex progress from disk.
     *
     * @return loaded progress, or empty if the save file does not exist
     */
    public Optional<PlayerBugedex> load() {
        final Path path = Path.of(PLAYER_BUGEDEX_JSON_PATH);
        if (!Files.exists(path)) {
            return Optional.empty();
        }

        try {
            final String content = Files.readString(path).trim();
            if (content.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(objectMapper.readValue(content, PlayerBugedex.class));
        } catch (IOException e) {
            LOG.error("Failed to load player Bugedex file: " + path, e);
            throw new IllegalStateException("Failed to load player Bugedex file: " + path, e);
        }
    }

    /**
     * Saves player Bugedex progress to disk.
     *
     * @param playerBugedex state to persist
     */
    public void save(PlayerBugedex playerBugedex) {
        final Path path = Path.of(PLAYER_BUGEDEX_JSON_PATH);

        try {
            Files.createDirectories(path.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), playerBugedex);
        } catch (IOException e) {
            LOG.error("Failed to save player Bugedex file: " + path, e);
            throw new IllegalStateException("Failed to save player Bugedex file: " + path, e);
        }
    }


}
