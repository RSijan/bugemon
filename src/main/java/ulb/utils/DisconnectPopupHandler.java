package ulb.utils;

import com.google.inject.Inject;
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
        if(metaController.isShuttingDown()) return;
        PopupUtils.showErrorAndThen(
                "Serveur déconnecté",
                "La connexion au serveur a été perdue",
                metaController::playOnline
        );
    }
}
