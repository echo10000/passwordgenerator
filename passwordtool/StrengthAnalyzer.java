package passwordtool;

import java.util.ArrayList;
import java.util.List;

/**
 * Analyzes the strength of a password and provides
 * a detailed breakdown with improvement suggestions.
 */
public class StrengthAnalyzer {

    public enum Strength { VERY_WEAK, WEAK, FAIR, STRONG, VERY_STRONG }

    public record AnalysisResult(
        Strength        strength,
        int             score,       // 0–100
        int             entropy,     // bits (approx)
        List<String>    passed,
        List<String>    failed,
        List<String>    suggestions
    ) {}

    // ── Common weak passwords (top breach list sample) ────────────────────
    private static final String[] COMMON_PASSWORDS = {
        "password", "123456", "password1", "qwerty", "abc123",
        "letmein", "monkey", "master", "dragon", "111111",
        "baseball", "iloveyou", "sunshine", "princess", "welcome",
        "shadow", "superman", "michael", "football", "charlie"
    };

    public AnalysisResult analyze(String password) {
        List<String> passed      = new ArrayList<>();
        List<String> failed      = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        int score = 0;

        if (password == null || password.isEmpty()) {
            return new AnalysisResult(Strength.VERY_WEAK, 0, 0, passed, failed,
                List.of("Password cannot be empty."));
        }

        // ── Checks ────────────────────────────────────────────────────────

        // 1. Length
        int len = password.length();
        if (len >= 16) {
            score += 25;
            passed.add("Length is excellent (" + len + " characters)");
        } else if (len >= 12) {
            score += 18;
            passed.add("Length is good (" + len + " characters)");
        } else if (len >= 8) {
            score += 10;
            passed.add("Meets minimum length (" + len + " characters)");
            suggestions.add("Increase length to 12+ characters for better security");
        } else {
            score += 3;
            failed.add("Too short (" + len + " characters — minimum 8 recommended)");
            suggestions.add("Use at least 12 characters");
        }

        // 2. Lowercase
        if (password.chars().anyMatch(Character::isLowerCase)) {
            score += 10;
            passed.add("Contains lowercase letters");
        } else {
            failed.add("No lowercase letters");
            suggestions.add("Add lowercase letters (a-z)");
        }

        // 3. Uppercase
        if (password.chars().anyMatch(Character::isUpperCase)) {
            score += 10;
            passed.add("Contains uppercase letters");
        } else {
            failed.add("No uppercase letters");
            suggestions.add("Add uppercase letters (A-Z)");
        }

        // 4. Digits
        if (password.chars().anyMatch(Character::isDigit)) {
            score += 10;
            passed.add("Contains digits");
        } else {
            failed.add("No digits");
            suggestions.add("Add numbers (0-9)");
        }

        // 5. Symbols
        String symbols = "!@#$%^&*()-_=+[]{}|;:,.<>?";
        boolean hasSymbol = false;
        for (char c : password.toCharArray()) {
            if (symbols.indexOf(c) != -1) { hasSymbol = true; break; }
        }
        if (hasSymbol) {
            score += 15;
            passed.add("Contains special symbols");
        } else {
            failed.add("No special symbols");
            suggestions.add("Add symbols like !@#$%^&*");
        }

        // 6. No repeated characters (3+ in a row)
        boolean hasRepeat = false;
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1)
             && password.charAt(i) == password.charAt(i + 2)) {
                hasRepeat = true; break;
            }
        }
        if (!hasRepeat) {
            score += 10;
            passed.add("No repeated character sequences");
        } else {
            score -= 5;
            failed.add("Contains repeated characters (e.g. 'aaa')");
            suggestions.add("Avoid repeating the same character 3+ times");
        }

        // 7. No common password
        boolean isCommon = false;
        String lower = password.toLowerCase();
        for (String common : COMMON_PASSWORDS) {
            if (lower.equals(common)) { isCommon = true; break; }
        }
        if (!isCommon) {
            score += 10;
            passed.add("Not a commonly used password");
        } else {
            score = Math.min(score, 15); // cap at 15 if common
            failed.add("This is a commonly used password — easily guessable!");
            suggestions.add("Never use common passwords like 'password' or '123456'");
        }

        // 8. Character variety bonus
        long uniqueChars = password.chars().distinct().count();
        if (uniqueChars >= (long) password.length() * 0.8) {
            score += 10;
            passed.add("High character variety (" + uniqueChars + " unique chars)");
        } else if (uniqueChars < 5) {
            score -= 5;
            failed.add("Low character variety (only " + uniqueChars + " unique chars)");
        }

        score = Math.max(0, Math.min(100, score));

        // ── Entropy estimate ──────────────────────────────────────────────
        int poolSize = 0;
        if (password.chars().anyMatch(Character::isLowerCase)) poolSize += 26;
        if (password.chars().anyMatch(Character::isUpperCase)) poolSize += 26;
        if (password.chars().anyMatch(Character::isDigit))     poolSize += 10;
        if (hasSymbol)                                          poolSize += 32;
        int entropy = poolSize > 0
            ? (int)(len * (Math.log(poolSize) / Math.log(2)))
            : 0;

        // ── Map score to Strength ─────────────────────────────────────────
        Strength strength;
        if      (score >= 85) strength = Strength.VERY_STRONG;
        else if (score >= 65) strength = Strength.STRONG;
        else if (score >= 45) strength = Strength.FAIR;
        else if (score >= 25) strength = Strength.WEAK;
        else                  strength = Strength.VERY_WEAK;

        return new AnalysisResult(strength, score, entropy, passed, failed, suggestions);
    }

    /** Returns a visual strength bar. */
    public static String strengthBar(int score) {
        int filled = score / 5; // scale to 20 chars
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        return bar.toString();
    }

    /** Returns a color label string for the strength level. */
    public static String strengthLabel(Strength s) {
        return switch (s) {
            case VERY_WEAK   -> "VERY WEAK   ⚠";
            case WEAK        -> "WEAK        ✗";
            case FAIR        -> "FAIR        ~";
            case STRONG      -> "STRONG      ✓";
            case VERY_STRONG -> "VERY STRONG ★";
        };
    }
}
