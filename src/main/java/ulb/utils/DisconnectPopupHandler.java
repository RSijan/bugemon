package ulb.utils;

import com.google.inject.Inject;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import ulb.controllers.IMetaController;
import ulb.network.ClientNetworkListener;
import ulb.network.messages.NetworkMessage;

public class DisconnectPopupHandler implements ClientNetworkListener {
    private final IMetaController metaController;

    @Inject
    public DisconnectPopupHandler(IMetaController metaController) {
        this.metaController = metaController;
    }

    @Override
    public void onMessageReceived(NetworkMessage message) {
        // No behavior associated with received messages in this class
    }

    @Override
    public void onDisconnected() {
        Platform.runLater(() -> {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Serveur déconnecté");
            alert.setHeaderText("La connection au serveur a été perdue");
            alert.showAndWait();
            metaController.returnTitleScreen();
        });
    }
}
