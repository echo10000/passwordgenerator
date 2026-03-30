package passwordtool;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generates cryptographically secure passwords with
 * configurable character sets and length.
 */
public class PasswordGenerator {

    private static final String LOWERCASE  = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE  = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS     = "0123456789";
    private static final String SYMBOLS    = "!@#$%^&*()-_=+[]{}|;:,.<>?";
    private static final String AMBIGUOUS  = "0O1lI"; // characters to optionally exclude

    private final SecureRandom random = new SecureRandom();

    public enum Preset {
        PIN,        // digits only, 6 chars
        SIMPLE,     // lowercase + digits, 10 chars
        STANDARD,   // upper + lower + digits, 14 chars
        STRONG,     // upper + lower + digits + symbols, 18 chars
        PARANOID    // all chars, 32 chars
    }

    // ── Preset generation ─────────────────────────────────────────────────

    public String generate(Preset preset) {
        return switch (preset) {
            case PIN      -> generate(6,  false, false, true,  false, false);
            case SIMPLE   -> generate(10, true,  false, true,  false, true);
            case STANDARD -> generate(14, true,  true,  true,  false, true);
            case STRONG   -> generate(18, true,  true,  true,  true,  true);
            case PARANOID -> generate(32, true,  true,  true,  true,  false);
        };
    }

    // ── Custom generation ─────────────────────────────────────────────────

    /**
     * Generates a password with full control over character sets.
     *
     * @param length          desired password length
     * @param useLower        include lowercase letters
     * @param useUpper        include uppercase letters
     * @param useDigits       include digits
     * @param useSymbols      include symbols
     * @param excludeAmbiguous exclude visually similar characters (0/O, 1/l/I)
     */
    public String generate(int length, boolean useLower, boolean useUpper,
                           boolean useDigits, boolean useSymbols,
                           boolean excludeAmbiguous) {

        if (length < 4)  length = 4;
        if (length > 128) length = 128;

        StringBuilder pool = new StringBuilder();
        List<Character> guaranteed = new ArrayList<>();

        if (useLower) {
            String src = excludeAmbiguous ? removechars(LOWERCASE, AMBIGUOUS) : LOWERCASE;
            pool.append(src);
            guaranteed.add(src.charAt(random.nextInt(src.length())));
        }
        if (useUpper) {
            String src = excludeAmbiguous ? removechars(UPPERCASE, AMBIGUOUS) : UPPERCASE;
            pool.append(src);
            guaranteed.add(src.charAt(random.nextInt(src.length())));
        }
        if (useDigits) {
            String src = excludeAmbiguous ? removechars(DIGITS, AMBIGUOUS) : DIGITS;
            pool.append(src);
            guaranteed.add(src.charAt(random.nextInt(src.length())));
        }
        if (useSymbols) {
            pool.append(SYMBOLS);
            guaranteed.add(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));
        }

        if (pool.isEmpty()) pool.append(LOWERCASE); // fallback

        String poolStr = pool.toString();
        List<Character> chars = new ArrayList<>(guaranteed);

        for (int i = chars.size(); i < length; i++) {
            chars.add(poolStr.charAt(random.nextInt(poolStr.length())));
        }

        Collections.shuffle(chars, random);

        StringBuilder sb = new StringBuilder();
        for (char c : chars) sb.append(c);
        return sb.toString();
    }

    /** Generate multiple unique passwords at once. */
    public List<String> generateBatch(Preset preset, int count) {
        List<String> batch = new ArrayList<>();
        for (int i = 0; i < count; i++) batch.add(generate(preset));
        return batch;
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private String removechars(String source, String toRemove) {
        StringBuilder sb = new StringBuilder();
        for (char c : source.toCharArray()) {
            if (toRemove.indexOf(c) == -1) sb.append(c);
        }
        return sb.toString();
    }
}
