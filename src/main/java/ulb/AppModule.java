package ulb;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.util.Providers;
import javafx.stage.Stage;
import ulb.annotations.TeamFileName;
import ulb.config.Config;

public class AppModule extends AbstractModule {
    private final Stage stage;

    public AppModule(Stage stage) {
        this.stage = stage;
    }

    @Provides
    @TeamFileName
    public String getTeamFileName() { return Config.TEAM_FILE_NAME; }

    @Override
    protected void configure() {
        // We use this logic to separate two cases:
        // - If stage is not null, we are running in a normal graphical application
        //   and therefore we have a stage to draw to.
        // - If stage is null, we are running headless (for tests, supposedly)
        //   and therefore we have nowhere to draw. We will simply provide null
        //   in that case.
        if (stage != null) {
            bind(Stage.class).toInstance(stage);
        } else {
            bind(Stage.class).toProvider(Providers.of(null));
        }
    }
}
