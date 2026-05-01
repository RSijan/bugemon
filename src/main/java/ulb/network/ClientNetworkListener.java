package ulb.network;
import java.net.*;
import java.io.*;



public class ClientNetworkListener {

    //Constructeur
    // TODO : bsn socket pour se connecter
    public ClientNetworkListener(){
        ListenerThread listenerThread = new ListenerThread();
        SenderThread senderThread = new SenderThread();
        listenerThread.start();
        senderThread.start();

    }

    






}
