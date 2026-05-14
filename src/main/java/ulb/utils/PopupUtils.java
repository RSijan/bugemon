package ulb.utils;

import javafx.application.Platform;
import javafx.scene.control.Alert;

public final class PopupUtils {

    private PopupUtils() {}

    /**
     * Displays an error popup.
     *
     * @param title popup title
     * @param header popup header
     */
    public static void showError(String title, String header) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.show();
        });
    }

    /**
     * Displays an error popup and executes an action
     *
     * @param title popup title
     * @param header popup header
     * @param action action executed after OK
     */
    public static void showErrorAndThen(String title, String header, Runnable action) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.showAndWait();
            action.run();
        });
    }

    /**
     * Displays an informational popup.
     *
     * @param title popup title
     * @param header popup header
     * @param content popup content
     */
    public static void showInfo(String title, String header, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.show();
        });
    }
}
