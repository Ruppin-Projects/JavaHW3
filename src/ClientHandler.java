import java.io.*;
import java.net.*;

public class ClientHandler extends Thread {
    private KnockKnockProtocol kkp;
    private RuppinRegistrationProtocol rrp;
    private Socket client;
    private String inputLine, outputLine;

    public ClientHandler(Socket client) throws IOException {
        this.client = client;
    }

    @Override
    public void run() {
        try (
                PrintWriter out = new PrintWriter(this.client.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(this.client.getInputStream()));
        ) {
            if (client.getLocalPort() == KnockKnockProtocol.PORT) {
                handleKKP(out, in);
            } else if(client.getLocalPort() == RuppinRegistrationProtocol.PORT);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                client.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleKKP(PrintWriter out, BufferedReader in) throws IOException {
        this.kkp = new KnockKnockProtocol();
        outputLine = kkp.processInput(null);
        out.println(outputLine);

        /* THREAD LOOP */
        while ((inputLine = in.readLine()) != null) {
            if (inputLine.equals("q")) break;
            outputLine = kkp.processInput(inputLine);
            out.println(outputLine);
        }


    }

    private void handleRRP(PrintWriter out, BufferedReader in) throws IOException {

    }

    public static ClientHandler NewClientHandler(Socket client) throws IOException {
        return new ClientHandler(client);
    }

}
