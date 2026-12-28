import java.io.*;
import java.net.*;

public class ClientHandler extends Thread {
    private KnockKnockProtocol kkp;
    private RuppinRegistrationProtocol rrp;
    private final Socket client;
    private final ClientManager clientManager;
    private String inputLine, outputLine;

    public ClientHandler(Socket client, ClientManager clientManager) {
        this.client = client;
        this.clientManager = clientManager;
    }

    @Override
    public void run() {
        System.out.println("Client connected on port " + client.getLocalPort() + " (" + client.getRemoteSocketAddress() + ")");
        try (
                PrintWriter out = new PrintWriter(this.client.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(this.client.getInputStream()));
        ) {
            if (client.getLocalPort() == KnockKnockProtocol.PORT) {
                handleKKP(out, in);
            } else if (client.getLocalPort() == RuppinRegistrationProtocol.PORT) {
                handleRRP(out, in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                client.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println("Client disconnected (" + client.getRemoteSocketAddress() + ")");
        }
    }

    private void sendMessage(PrintWriter out, String message, boolean expectReply) {
        for (String line : message.split("\n")) {
            System.out.println("[" + client.getRemoteSocketAddress() + "] Server: " + line);
            out.println(line);
        }
        if (expectReply) {
            out.println();
        }
    }

    private void handleKKP(PrintWriter out, BufferedReader in) throws IOException {
        this.kkp = new KnockKnockProtocol();
        outputLine = kkp.processInput(null);
        sendMessage(out, outputLine, true);

        while ((inputLine = in.readLine()) != null) {
            System.out.println("[" + client.getRemoteSocketAddress() + "] Client: " + inputLine);
            if (inputLine.equals("q")) break;
            outputLine = kkp.processInput(inputLine);
            boolean done = outputLine.equals("Bye.");
            sendMessage(out, outputLine, !done);
            if (done) break;
        }
    }

    private void handleRRP(PrintWriter out, BufferedReader in) throws IOException {
        this.rrp = new RuppinRegistrationProtocol(clientManager);
        outputLine = rrp.processInput(null);
        sendMessage(out, outputLine, !rrp.isDone());

        while (!rrp.isDone() && (inputLine = in.readLine()) != null) {
            System.out.println("[" + client.getRemoteSocketAddress() + "] Client: " + inputLine);
            outputLine = rrp.processInput(inputLine);
            sendMessage(out, outputLine, !rrp.isDone());
        }
    }

    public static ClientHandler NewClientHandler(Socket client, ClientManager clientManager) {
        return new ClientHandler(client, clientManager);
    }
}
