package ulb.views;

import javafx.fxml.Initializable;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ulb.config.Config.ADD_BUGEMON_FXML_PATH;


public class AddBugemonScreenView extends View implements Initializable {

    public AddBugemonScreenView() throws IOException {
        super(ADD_BUGEMON_FXML_PATH);
    }

    @Override
    protected String getTitle() {
        return "Ajouter un Bugemon";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
