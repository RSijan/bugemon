package ulb.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

public class TitleScreen implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    @FXML
    void testAction() {
        System.out.println("Hello, world!");
    }

    @FXML
    void quit() {
        Platform.exit();
        System.exit(0);
    }
}
