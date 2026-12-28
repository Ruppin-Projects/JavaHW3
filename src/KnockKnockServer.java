import java.net.*;
import java.io.*;

public class KnockKnockServer {
    public static void main(String[] args) {
        ClientManager clientManager = new ClientManager();
        startListener(KnockKnockProtocol.PORT, clientManager);
        startListener(RuppinRegistrationProtocol.PORT, clientManager);
    }

    private static void startListener(int port, ClientManager clientManager) {
        ServerSocket serverSocket;
        try {
            serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            System.err.println("Could not listen on port: " + port + ".");
            System.exit(1);
            return;
        }

        System.out.println("Server listening on port: " + port);
        new Thread(() -> {
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler.NewClientHandler(clientSocket, clientManager).start();
                } catch (IOException e) {
                    System.err.println("Accept failed on port " + port + ".");
                    break;
                }
            }
        }).start();
    }
}
