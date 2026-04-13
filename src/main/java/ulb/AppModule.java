package ulb;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.util.Providers;
import javafx.stage.Stage;
import ulb.annotations.TeamFileName;
import ulb.config.Config;
import ulb.controllers.MetaController;

/**
 * Guice module responsible for configuring application-wide dependency bindings.
 * <p>
 * This module notably handles the injection of the primary JavaFX {@link Stage},
 * allowing the application to distinguish between a graphical environment and
 * a headless environment (such as during unit testing). It also includes methods
 * relevant for providing certain values.
 * </p>
 */
public class AppModule extends AbstractModule {

    private final Stage stage;

    /**
     * Constructs a new AppModule with the provided JavaFX Stage.
     *
     * @param stage the primary window stage of the application, or {@code null} if running headless.
     */
    public AppModule(Stage stage) {
        this.stage = stage;
    }

    @Provides
    @TeamFileName
    public String getTeamFileName() { return Config.TEAM_FILE_NAME; }

    @Provides
    @Singleton
    public MetaController provideMetaController(MetaController.Builder builder) {
        return builder.build();
    }

    /**
     * Configures dependency bindings for the application.
     * <p>
     * This logic separates two cases:
     * <ul>
     * <li>If stage is not null, we are running as a normal application with a stage to draw to.</li>
     * <li>If stage is null, we are running headless (for tests) and will provide null.</li>
     * </ul>
     * </p>
     */
    @Override
    protected void configure() {
        if (stage != null) {
            bind(Stage.class).toInstance(stage);
        } else {
            bind(Stage.class).toProvider(Providers.of(null));
        }
    }
}
