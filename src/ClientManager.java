import java.util.ArrayList;
import java.util.List;

public class ClientManager {
    private final List<Client> clientState;

    public ClientManager() {
        clientState = new ArrayList<>();
    }

    /* ================= VALIDATION ================= */

    public synchronized boolean isUsernameAvailable(String username) {
        // TODO: check that no existing Client in clientState already has this username (case-sensitive)
        throw new UnsupportedOperationException("TODO: implement isUsernameAvailable");
    }

    public boolean isStrongPassword(String password) {
        // TODO: validate >= 9 chars, >= 1 uppercase, >= 1 lowercase, >= 1 digit
        throw new UnsupportedOperationException("TODO: implement isStrongPassword");
    }

    public boolean isValidAcademicStatus(String status) {
        // TODO: validate status is "student", "teacher", or "other"
        throw new UnsupportedOperationException("TODO: implement isValidAcademicStatus");
    }

    public boolean isValidYears(int years) {
        // TODO: validate years >= 0
        throw new UnsupportedOperationException("TODO: implement isValidYears");
    }

    /* ================= STATE & MUTATIONS ================= */

    public synchronized boolean registerClient(Client client) {
        // TODO: atomically verify username is still available, add client to clientState,
        //       and trigger backupToCsv() when clientState.size() % 3 == 0
        throw new UnsupportedOperationException("TODO: implement registerClient");
    }

    public synchronized Client authenticate(String username, String password) {
        // TODO: return matching Client from clientState if credentials match, or null otherwise
        throw new UnsupportedOperationException("TODO: implement authenticate");
    }

    public synchronized boolean updateUsername(Client client, String newUsername) {
        // TODO: atomically check isUsernameAvailable(newUsername) and update client's username
        throw new UnsupportedOperationException("TODO: implement updateUsername");
    }

    public synchronized boolean updatePassword(Client client, String newPassword) {
        // TODO: validate isStrongPassword(newPassword) and update client's password
        throw new UnsupportedOperationException("TODO: implement updatePassword");
    }

    public synchronized boolean updateYears(Client client, int newYears) {
        // TODO: validate isValidYears(newYears) and update client's years
        throw new UnsupportedOperationException("TODO: implement updateYears");
    }

    /* ================= BACKUP ================= */

    private void backupToCsv() {
        // TODO: write clientState to backup_DATE.csv without overwriting previous backups
        throw new UnsupportedOperationException("TODO: implement backupToCsv");
    }
}
