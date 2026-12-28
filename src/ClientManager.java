import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ClientManager {
    private static final DateTimeFormatter BACKUP_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private final ArrayList<Client> clientState;
    private final String[] clientStatus = {"student", "teacher", "other"};

    public ClientManager() {
        clientState = new ArrayList<Client>();
    }

    public synchronized boolean isUsernameAvailable(String username) {
        for (Client c : clientState) {
            if (c.getUserName().equals(username))
                return false;
        }
        return true;
    }

    public boolean isStrongPassword(String password) {
        if (password == null || password.length() < 9) return false;
        boolean hasLowerCase = false;
        boolean hasUpperCase = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            hasLowerCase = hasLowerCase || Character.isLowerCase(c);
            hasUpperCase = hasUpperCase || Character.isUpperCase(c);
            hasDigit = hasDigit || Character.isDigit(c);
            if (hasLowerCase && hasUpperCase && hasDigit) return true;
        }
        return false;
    }

    public boolean isValidAcademicStatus(String status) {
        for (String s : clientStatus) {
            if (s.equals(status)) return true;
        }
        return false;
    }

    public boolean isValidYears(int years) {
        return years >= 0;
    }

    public synchronized boolean registerClient(Client client) {
        if (isUsernameAvailable(client.getUserName())) {
            clientState.add(client);
            if (clientState.size() % 3 == 0) {
                backupToCsv();
            }
            return true;
        }
        return false;
    }

    public synchronized Client authenticate(String username, String password) {
        Client target = new Client(username, password, "", 0);
        int index = clientState.indexOf(target);
        return index >= 0 ? clientState.get(index) : null;
    }

    public synchronized boolean updateUsername(Client client, String newUsername) {
        if (!isUsernameAvailable(newUsername)) {
            return false;
        }
        client.setUserName(newUsername);
        return true;
    }

    public synchronized boolean updatePassword(Client client, String newPassword) {
        if (!isStrongPassword(newPassword)) {
            return false;
        }
        client.setUserPass(newPassword);
        return true;
    }

    public synchronized boolean updateYears(Client client, int newYears) {
        if (!isValidYears(newYears)) {
            return false;
        }
        client.setYears(newYears);
        return true;
    }

    private void backupToCsv() {
        String timestamp = LocalDateTime.now().format(BACKUP_DATE_FORMAT);
        Path path = Path.of("backup_" + timestamp + ".csv");
        int suffix = 1;
        while (Files.exists(path)) {
            path = Path.of("backup_" + timestamp + "_" + suffix + ".csv");
            suffix++;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE_NEW)) {
            writer.write("username,password,academicStatus,years");
            writer.newLine();
            for (Client c : clientState) {
                writer.write(c.getUserName() + "," + c.getUserPass() + "," + c.getAcademicStatus() + "," + c.getYears());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to write backup file: " + e.getMessage());
        }
    }
}
