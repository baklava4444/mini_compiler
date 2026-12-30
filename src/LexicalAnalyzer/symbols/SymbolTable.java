package LexicalAnalyzer.symbols;

import java.util.*;

public class SymbolTable {

    private final Map<String, SymbolEntry> table =
            new LinkedHashMap<>();

    public SymbolEntry add(String identifier, String type) {

        // Check if identifier already exists
        if (table.containsKey(identifier)) {

            SymbolEntry existing = table.get(identifier);

            if (!type.equals("Unknown")) {
                existing.setType(type);
            }

            return existing;
        }

        // Create a new symbol entry
        int id = table.size() + 1;

        SymbolEntry entry =
                new SymbolEntry(id, identifier, type);

        table.put(identifier, entry);

        return entry;
    }

    public Map<String, SymbolEntry> getEntries() {
        return table;
    }
}
