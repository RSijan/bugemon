package ulb.network;

import ulb.network.messages.NetworkMessage;

public interface ClientNetworkListener {

    void onMessageReceived(NetworkMessage message);
    void onDisconnected();
}
