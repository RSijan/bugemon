package ulb.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class ListenerThread extends Thread {
    public void run() {
        System.out.println("Thread lancé !");
    }

    // TODO: exception SAF
    public void listenFromSocket(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

    }




}
