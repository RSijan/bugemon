package ulb.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.models.bugedex.PlayerBugedex;
import ulb.utils.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;


@Singleton
public class PlayerBugedexRepository {
    private static final Log LOG = new Log(PlayerBugedexRepository.class);
    private static final String PLAYER_BUGEDEX_JSON_PATH = "src/main/resources/ulb/assets/json/player_bugedex.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Optional<PlayerBugedex> load() {
        final Path path = Path.of(PLAYER_BUGEDEX_JSON_PATH);
        if (!Files.exists(path)) {
            return Optional.empty();
        }

        try {
            return Optional.of(objectMapper.readValue(path.toFile(), PlayerBugedex.class));
        } catch (IOException e) {
            LOG.error("Failed to load player Bugedex file: " + path, e);
            throw new IllegalStateException("Failed to load player Bugedex file: " + path, e);
        }
    }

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
