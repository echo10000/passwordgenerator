package passwordtool;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * In-memory vault for storing and managing password entries.
 * (In a real app you'd persist & encrypt this to disk.)
 */
public class Vault {

    private final List<PasswordEntry> entries = new ArrayList<>();

    public void add(PasswordEntry entry) {
        entries.add(entry);
    }

    public boolean remove(int id) {
        return entries.removeIf(e -> e.getId() == id);
    }

    public Optional<PasswordEntry> findById(int id) {
        return entries.stream().filter(e -> e.getId() == id).findFirst();
    }

    public List<PasswordEntry> search(String keyword) {
        String kw = keyword.toLowerCase();
        return entries.stream()
            .filter(e -> e.getLabel().toLowerCase().contains(kw)
                      || e.getUsername().toLowerCase().contains(kw))
            .toList();
    }

    public List<PasswordEntry> getAll() {
        return Collections.unmodifiableList(entries);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public int size() {
        return entries.size();
    }
}
