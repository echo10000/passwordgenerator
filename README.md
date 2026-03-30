# 🔐 Password Tool — Generator, Analyzer & Vault (Java)

A feature-rich console-based **password utility** built in Java. Generate cryptographically secure passwords, analyze the strength of any password with detailed feedback, and store credentials in a session vault.

---

## ✨ Features

### 🔑 Password Generator
- **5 Presets** — PIN, Simple, Standard, Strong, Paranoid (32 chars)
- **Custom mode** — choose exact length, character sets, and whether to exclude ambiguous characters (`0`, `O`, `1`, `l`)
- **Batch mode** — generate up to 20 passwords at once
- Uses **`SecureRandom`** for cryptographic security

### 🧠 Strength Analyzer
- Scores passwords from **0–100**
- Checks for: length, uppercase, lowercase, digits, symbols, repeated chars, and common passwords
- Calculates **entropy in bits**
- Provides a visual **strength bar** and a list of **improvement suggestions**

### 🗄️ Password Vault
- Save generated or manually entered passwords
- View all entries (masked by default)
- **Search** by label or username
- **Reveal** any password by ID
- Remove entries

---

## 🚀 Getting Started

### Prerequisites
- **Java 17+** (uses records and switch expressions)

### Compile & Run

```bash
# From the project root
javac -d out src/passwordtool/*.java
java -cp out passwordtool.Main
```

---

## 📂 Project Structure

```
PasswordTool/
└── src/
    └── passwordtool/
        ├── Main.java              # Entry point & menu system
        ├── PasswordGenerator.java # Secure password generation logic
        ├── StrengthAnalyzer.java  # Strength scoring & entropy calculation
        ├── PasswordEntry.java     # Data model for vault entries
        └── Vault.java             # In-memory vault (storage & search)
```

---

## 📊 Example Output

```
  Password  : gT8#mXqL2$vNpR5@
  Strength  : VERY STRONG ★
  Score     : [████████████████████] 91/100
  Entropy   : ~102 bits

  ✓ Passed:
      + Length is excellent (16 characters)
      + Contains lowercase letters
      + Contains uppercase letters
      + Contains digits
      + Contains special symbols
      + No repeated character sequences
      + Not a commonly used password
      + High character variety
```

---

## 🛠️ Built With

- **Java 17** — Core language (records, switch expressions)
- Standard Library only — **no external dependencies**
- `java.security.SecureRandom` for cryptographic password generation

---

## 🔒 Security Notes

> The vault is **in-memory only** — data is lost when the program exits. For a production version, you'd want to persist data encrypted to disk using AES-256 (e.g., via the `javax.crypto` API).

---

## 📄 License

This project is open-source under the [MIT License](LICENSE).
