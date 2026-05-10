package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import ulb.config.Config;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ResourceBundle;

public class PlayOnlineScreenView extends View implements Initializable {

    private PlayOnlineScreenView.Listener listener;

    @FXML
    private Button hostGameButton;

    @FXML
    private TextField ipField;

    @FXML
    private TextField portField;

    @FXML
    private TextField usernameField;

    @FXML
    private Button joinGameButton;

    @FXML
    private Button backButton;

    public PlayOnlineScreenView() throws IOException {

        super(Config.PLAY_ONLINE_FXML_PATH);

        this.listener = null;

        this.hostGameButton.setOnAction(e -> {
            if (listener != null) {
                listener.showLobbyScreen();
            }
        });

        this.joinGameButton.setOnAction(e -> {

            if (listener != null) {

                String enteredIp = ipField.getText();
                int enteredPort = Integer.parseInt(portField.getText());

                listener.joinGame(enteredIp, enteredPort);
            }
        });

        this.backButton.setOnAction(e -> {
            if (listener != null) {
                listener.showTitleScreen();
            }
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        hostGameButton.setDisable(true);
        joinGameButton.setDisable(true);

        Runnable updateButtonsState = () -> {
            boolean validUsername =
                    usernameField.getText() != null
                            && !usernameField.getText().isBlank();
            boolean validIp = isValidIPAddress(ipField.getText());
            boolean validPort = isValidPort(portField.getText());

            hostGameButton.setDisable(!validUsername);
            joinGameButton.setDisable(!(validUsername && validIp && validPort));
        };
        usernameField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateButtonsState.run()
        );
        ipField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateButtonsState.run()
        );
        portField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateButtonsState.run()
        );
    }


    /**
     * Checks whether the given string is a valid IPv4 address.
     *
     * @param ip the IP address to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidIPAddress(String ip) {

        if (ip == null || ip.isBlank()) {
            return false;
        }

        try {

            InetAddress address = InetAddress.getByName(ip);

            return address.getHostAddress().equals(ip);

        } catch (UnknownHostException e) {

            return false;
        }
    }

    /**
     * Checks whether the given string is a valid TCP port.
     *
     * @param portText the port text
     * @return true if valid, false otherwise
     */
    private boolean isValidPort(String portText) {

        if (portText == null || portText.isBlank()) {
            return false;
        }

        try {

            int port = Integer.parseInt(portText);

            return port >= 1 && port <= 65535;

        } catch (NumberFormatException e) {

            return false;
        }
    }

    @Override
    protected String getTitle() {
        return "";
    }

    /**
     * Sets the controller associated with this view.
     *
     * @param listener the controller listener
     */
    public void setListener(PlayOnlineScreenView.Listener listener) {

        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }

        this.listener = listener;
    }

    /**
     * Returns the entered username.
     *
     * @return the username entered by the user
     */
    public String getUsername() {

        return usernameField.getText().trim();
    }

    public interface Listener {

        void showTitleScreen();

        void showLobbyScreen();

        void joinGame(String ip, int port);
    }
}
