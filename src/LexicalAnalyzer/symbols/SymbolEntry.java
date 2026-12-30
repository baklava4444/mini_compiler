package LexicalAnalyzer.symbols;

public class SymbolEntry {

    private final int id;
    private final String name;
    private String type;
    private String value;

    public SymbolEntry(int id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.value = "-";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setValue(String value) {
        this.value = value;
    }
}