package ulb;

import com.google.inject.AbstractModule;
import javafx.stage.Stage;

public class AppModule extends AbstractModule {
    private final Stage stage;

    public AppModule(Stage stage) {
        this.stage = stage;
    }

    @Override
    protected void configure() {
        bind(Stage.class).toInstance(stage);
    }
}
