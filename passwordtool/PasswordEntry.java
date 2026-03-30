package passwordtool;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a stored password entry in the vault.
 */
public class PasswordEntry {

    private static int idCounter = 1;

    private final int           id;
    private final String        label;
    private final String        username;
    private       String        password;
    private final LocalDateTime createdAt;

    public PasswordEntry(String label, String username, String password) {
        this.id        = idCounter++;
        this.label     = label;
        this.username  = username;
        this.password  = password;
        this.createdAt = LocalDateTime.now();
    }

    public int    getId()       { return id; }
    public String getLabel()    { return label; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public String getMasked() {
        return "*".repeat(password.length());
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        return String.format("  [%3d] %-20s | %-20s | %s | %s",
            id,
            label.length() > 19   ? label.substring(0, 17)    + ".." : label,
            username.length() > 19 ? username.substring(0, 17) + ".." : username,
            getMasked().length() > 16
                ? "*".repeat(16)
                : String.format("%-16s", getMasked()),
            createdAt.format(fmt)
        );
    }
}
