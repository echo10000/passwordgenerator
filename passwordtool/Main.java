package passwordtool;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * =========================================================
 *   PASSWORD TOOL — Generator, Analyzer & Vault (Java)
 * =========================================================
 *   A console utility for generating secure passwords,
 *   analyzing password strength, and managing a simple
 *   in-session password vault.
 * =========================================================
 */
public class Main {

    private static final Scanner          sc        = new Scanner(System.in);
    private static final PasswordGenerator generator = new PasswordGenerator();
    private static final StrengthAnalyzer  analyzer  = new StrengthAnalyzer();
    private static final Vault             vault     = new Vault();

    // ── UI Helpers ────────────────────────────────────────────────────────

    private static void clear() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void line(char ch, int len) {
        System.out.print("  ");
        System.out.println(String.valueOf(ch).repeat(len));
    }

    private static void pause() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }

    private static int readInt(int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= min && v <= max) return v;
                System.out.printf("  Please enter a number between %d and %d: ", min, max);
            } catch (NumberFormatException e) {
                System.out.print("  Invalid — enter a number: ");
            }
        }
    }

    private static void banner() {
        clear();
        System.out.println();
        line('=', 58);
        System.out.println("    🔐  PASSWORD TOOL  —  Generator · Analyzer · Vault");
        line('=', 58);
        System.out.println("       Secure password utilities for everyday use.");
        line('=', 58);
        System.out.println();
    }

    // ── 1. Generate Password ─────────────────────────────────────────────

    private static void generateMenu() {
        while (true) {
            clear();
            line('=', 58);
            System.out.println("    GENERATE PASSWORD");
            line('=', 58);
            System.out.println("    [1]  PIN          (6 digits)");
            System.out.println("    [2]  Simple       (10 chars, lowercase + digits)");
            System.out.println("    [3]  Standard     (14 chars, upper+lower+digits)");
            System.out.println("    [4]  Strong       (18 chars, all character types)");
            System.out.println("    [5]  Paranoid     (32 chars, all character types)");
            System.out.println("    [6]  Custom       (you choose length & options)");
            System.out.println("    [7]  Batch        (generate multiple at once)");
            System.out.println("    [0]  Back");
            line('-', 58);
            System.out.print("  Choice: ");

            int choice = readInt(0, 7);
            if (choice == 0) return;

            if (choice >= 1 && choice <= 5) {
                PasswordGenerator.Preset preset = switch (choice) {
                    case 1 -> PasswordGenerator.Preset.PIN;
                    case 2 -> PasswordGenerator.Preset.SIMPLE;
                    case 3 -> PasswordGenerator.Preset.STANDARD;
                    case 4 -> PasswordGenerator.Preset.STRONG;
                    default -> PasswordGenerator.Preset.PARANOID;
                };
                String pwd = generator.generate(preset);
                showGeneratedPassword(pwd);

            } else if (choice == 6) {
                customGenerate();
            } else {
                batchGenerate();
            }
        }
    }

    private static void showGeneratedPassword(String pwd) {
        clear();
        line('=', 58);
        System.out.println("    GENERATED PASSWORD");
        line('=', 58);
        System.out.println();
        System.out.println("  ┌─────────────────────────────────────────────┐");
        System.out.printf( "  │  %-44s │%n", pwd);
        System.out.println("  └─────────────────────────────────────────────┘");
        System.out.println();

        // Auto-analyze
        var result = analyzer.analyze(pwd);
        System.out.printf("  Strength  : %s%n", StrengthAnalyzer.strengthLabel(result.strength()));
        System.out.printf("  Score     : %s %d/100%n", StrengthAnalyzer.strengthBar(result.score()), result.score());
        System.out.printf("  Entropy   : ~%d bits%n", result.entropy());
        System.out.println();

        System.out.print("  Save to vault? (y/n): ");
        String yn = sc.nextLine().trim().toLowerCase();
        if (yn.equals("y") || yn.equals("yes")) {
            saveToVault(pwd);
        }
        pause();
    }

    private static void customGenerate() {
        clear();
        line('=', 58);
        System.out.println("    CUSTOM PASSWORD GENERATOR");
        line('-', 58);

        System.out.print("  Length (4–128): ");
        int len = readInt(4, 128);

        System.out.print("  Include lowercase? (y/n): ");
        boolean lower   = sc.nextLine().trim().equalsIgnoreCase("y");
        System.out.print("  Include uppercase? (y/n): ");
        boolean upper   = sc.nextLine().trim().equalsIgnoreCase("y");
        System.out.print("  Include digits?    (y/n): ");
        boolean digits  = sc.nextLine().trim().equalsIgnoreCase("y");
        System.out.print("  Include symbols?   (y/n): ");
        boolean symbols = sc.nextLine().trim().equalsIgnoreCase("y");
        System.out.print("  Exclude ambiguous chars? (y/n): ");
        boolean excl    = sc.nextLine().trim().equalsIgnoreCase("y");

        if (!lower && !upper && !digits && !symbols) {
            System.out.println("  Nothing selected — using lowercase as fallback.");
            lower = true;
        }

        String pwd = generator.generate(len, lower, upper, digits, symbols, excl);
        showGeneratedPassword(pwd);
    }

    private static void batchGenerate() {
        clear();
        line('=', 58);
        System.out.println("    BATCH GENERATION");
        line('-', 58);
        System.out.println("    Preset: [1] Simple [2] Standard [3] Strong [4] Paranoid");
        System.out.print("  Preset choice: ");
        int p = readInt(1, 4);
        PasswordGenerator.Preset preset = switch (p) {
            case 1 -> PasswordGenerator.Preset.SIMPLE;
            case 2 -> PasswordGenerator.Preset.STANDARD;
            case 3 -> PasswordGenerator.Preset.STRONG;
            default -> PasswordGenerator.Preset.PARANOID;
        };

        System.out.print("  How many? (1–20): ");
        int count = readInt(1, 20);

        List<String> batch = generator.generateBatch(preset, count);
        clear();
        line('=', 58);
        System.out.printf("    %d GENERATED PASSWORDS%n", count);
        line('=', 58);
        for (int i = 0; i < batch.size(); i++) {
            System.out.printf("  %2d.  %s%n", i + 1, batch.get(i));
        }
        line('=', 58);
        pause();
    }

    private static void saveToVault(String pwd) {
        System.out.print("  Label (e.g. GitHub, Gmail): ");
        String label = sc.nextLine().trim();
        if (label.isEmpty()) label = "Unnamed";
        System.out.print("  Username / Email: ");
        String user = sc.nextLine().trim();
        if (user.isEmpty()) user = "-";

        vault.add(new PasswordEntry(label, user, pwd));
        System.out.println("  ✓ Saved to vault!");
    }

    // ── 2. Analyze Password ───────────────────────────────────────────────

    private static void analyzePassword() {
        clear();
        line('=', 58);
        System.out.println("    PASSWORD STRENGTH ANALYZER");
        line('=', 58);
        System.out.print("  Enter password to analyze: ");
        String pwd = sc.nextLine();

        if (pwd.isEmpty()) {
            System.out.println("  No password entered.");
            pause();
            return;
        }

        var r = analyzer.analyze(pwd);

        clear();
        line('=', 58);
        System.out.println("    ANALYSIS RESULTS");
        line('=', 58);
        System.out.printf("  Password  : %s%n", pwd);
        System.out.printf("  Length    : %d characters%n", pwd.length());
        System.out.printf("  Strength  : %s%n", StrengthAnalyzer.strengthLabel(r.strength()));
        System.out.printf("  Score     : %s %d/100%n", StrengthAnalyzer.strengthBar(r.score()), r.score());
        System.out.printf("  Entropy   : ~%d bits%n", r.entropy());

        if (!r.passed().isEmpty()) {
            System.out.println();
            System.out.println("  ✓ Passed:");
            r.passed().forEach(p -> System.out.println("      + " + p));
        }
        if (!r.failed().isEmpty()) {
            System.out.println();
            System.out.println("  ✗ Failed:");
            r.failed().forEach(f -> System.out.println("      - " + f));
        }
        if (!r.suggestions().isEmpty()) {
            System.out.println();
            System.out.println("  💡 Suggestions:");
            r.suggestions().forEach(s -> System.out.println("      → " + s));
        }

        line('=', 58);
        pause();
    }

    // ── 3. Vault ──────────────────────────────────────────────────────────

    private static void vaultMenu() {
        while (true) {
            clear();
            line('=', 58);
            System.out.printf("    VAULT  (%d entries)%n", vault.size());
            line('=', 58);
            System.out.println("    [1]  View all entries");
            System.out.println("    [2]  Search entries");
            System.out.println("    [3]  Reveal password by ID");
            System.out.println("    [4]  Add manual entry");
            System.out.println("    [5]  Remove entry");
            System.out.println("    [0]  Back");
            line('-', 58);
            System.out.print("  Choice: ");

            switch (readInt(0, 5)) {
                case 1 -> viewVault();
                case 2 -> searchVault();
                case 3 -> revealPassword();
                case 4 -> addManualEntry();
                case 5 -> removeEntry();
                case 0 -> { return; }
            }
        }
    }

    private static void viewVault() {
        clear();
        line('=', 58);
        System.out.println("    ALL VAULT ENTRIES");
        line('=', 58);
        if (vault.isEmpty()) {
            System.out.println("  Vault is empty. Generate or add a password first.");
        } else {
            System.out.println("   ID   Label                Username             Password         Added");
            line('-', 78);
            vault.getAll().forEach(System.out::println);
        }
        line('=', 58);
        pause();
    }

    private static void searchVault() {
        clear();
        System.out.print("  Search (label or username): ");
        String kw = sc.nextLine().trim();
        List<PasswordEntry> results = vault.search(kw);
        clear();
        line('=', 58);
        System.out.printf("    SEARCH RESULTS for \"%s\"%n", kw);
        line('=', 58);
        if (results.isEmpty()) {
            System.out.println("  No matching entries found.");
        } else {
            results.forEach(System.out::println);
        }
        line('=', 58);
        pause();
    }

    private static void revealPassword() {
        if (vault.isEmpty()) {
            System.out.println("  Vault is empty.");
            pause();
            return;
        }
        viewVault();
        System.out.print("  Enter ID to reveal: ");
        int id = readInt(1, Integer.MAX_VALUE);
        Optional<PasswordEntry> entry = vault.findById(id);
        if (entry.isPresent()) {
            System.out.printf("%n  Label    : %s%n", entry.get().getLabel());
            System.out.printf("  Username : %s%n", entry.get().getUsername());
            System.out.printf("  Password : %s%n", entry.get().getPassword());
        } else {
            System.out.println("  Entry not found.");
        }
        pause();
    }

    private static void addManualEntry() {
        clear();
        line('=', 58);
        System.out.println("    ADD MANUAL ENTRY");
        line('-', 58);
        System.out.print("  Label: ");
        String label = sc.nextLine().trim();
        System.out.print("  Username: ");
        String user = sc.nextLine().trim();
        System.out.print("  Password: ");
        String pwd = sc.nextLine();

        if (label.isEmpty() || pwd.isEmpty()) {
            System.out.println("  Label and password are required.");
        } else {
            vault.add(new PasswordEntry(label, user, pwd));
            System.out.println("  ✓ Entry saved to vault.");
        }
        pause();
    }

    private static void removeEntry() {
        if (vault.isEmpty()) {
            System.out.println("  Vault is empty.");
            pause();
            return;
        }
        viewVault();
        System.out.print("  Enter ID to remove (0 to cancel): ");
        int id = readInt(0, Integer.MAX_VALUE);
        if (id == 0) return;
        boolean removed = vault.remove(id);
        System.out.println(removed ? "  ✓ Entry removed." : "  Entry not found.");
        pause();
    }

    // ── Main Menu ─────────────────────────────────────────────────────────

    public static void main(String[] args) {
        while (true) {
            banner();
            System.out.println("  MAIN MENU\n");
            System.out.println("    [1]  Generate Password");
            System.out.println("    [2]  Analyze Password Strength");
            System.out.println("    [3]  Password Vault  (" + vault.size() + " saved)");
            System.out.println("    [0]  Exit");
            System.out.print("\n  Choice: ");

            switch (readInt(0, 3)) {
                case 1 -> generateMenu();
                case 2 -> analyzePassword();
                case 3 -> vaultMenu();
                case 0 -> {
                    clear();
                    System.out.println("\n  Stay secure. Goodbye!\n");
                    return;
                }
            }
        }
    }
}
